package com.app.miguel.prestamodesuelo.Persistencia.Reportes.SelectEquipment;


import android.content.Context;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import com.app.miguel.prestamodesuelo.Persistencia.Database.EquipoContract.EquipoEntry;
import com.app.miguel.prestamodesuelo.Persistencia.Equipo;
import com.app.miguel.prestamodesuelo.Persistencia.Reportes.ReportsActivity;
import com.app.miguel.prestamodesuelo.R;
import com.app.miguel.prestamodesuelo.Utils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * A simple {@link Fragment} subclass.
 */
public class SelectEquipmentFragment extends Fragment {

    private EditText etSearch;
    private RecyclerView recyclerView;
    private ReportsActivity homeActivity;
    private ArrayList<Equipo> mEquiposList;
    private ArrayList<Equipo> mSearchList;
    private EquipmentRecyclerAdapter recyclerAdapter;
    private Equipo equipoSelected;
    private View rootView;
    private TextWatcher searchTextWatcher;

    private Button buttonContinue;
    private TextView buttonBack;



    public SelectEquipmentFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        rootView = inflater.inflate(R.layout.fragment_select_equipment, container, false);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews();
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        homeActivity = (ReportsActivity) context;
    }

    private void initViews(){
        recyclerView = getView().findViewById(R.id.recyclerView);
        buttonContinue = getView().findViewById(R.id.btn_continue);
        buttonBack = getView().findViewById(R.id.back_button);
        etSearch = getView().findViewById(R.id.et_search);
        ArrayList<Equipo> equipoList = getEquipmentList();
        configureRecyclerView(equipoList);

        buttonContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homeActivity.getSupportFragmentManager().popBackStackImmediate();
            }
        });

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homeActivity.setSelectedEquipo(null);
                homeActivity.getSupportFragmentManager().popBackStackImmediate();
            }
        });

        searchTextWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                searchEquipment();
            }

            @Override
            public void afterTextChanged(Editable editable) {
                searchEquipment();
            }
        };
        etSearch.addTextChangedListener(searchTextWatcher);
    }

    private void configureRecyclerView(ArrayList<Equipo> equiposList){
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        mEquiposList = equiposList;
        recyclerAdapter = new EquipmentRecyclerAdapter(getContext(), mEquiposList, this);
        recyclerView.setAdapter(recyclerAdapter);
    }

    public void setEquipmentSelected(Equipo equipo) {
        this.equipoSelected = equipo;
        homeActivity.setSelectedEquipo(equipo);
        if (equipo != null) {
            buttonContinue.setEnabled(true);
            buttonContinue.setTextColor(homeActivity.getResources().getColor(R.color.white));
        } else {
            buttonContinue.setEnabled(false);
            buttonContinue.setTextColor(homeActivity.getResources().getColor(R.color.gray_disabled));
        }
    }

    private ArrayList<Equipo> getEquipmentList(){
        String query = "select * from " + EquipoEntry.TABLE_NAME;
        String[] whereArgs = null;
        JSONArray jsonArray = Utils.getRegistroTablas(homeActivity, query, whereArgs);
        ArrayList<Equipo> equiposList = new ArrayList<>();
        try {
            if (jsonArray.length() > 0) {
                for (int index = 0; index < jsonArray.length(); index++) {
                    JSONObject obj = jsonArray.getJSONObject(index);
                    Equipo equipo = new Equipo(obj.getString(EquipoEntry.CODE),
                            obj.getString(EquipoEntry.PROVEEDOR),
                            obj.getString(EquipoEntry.CHOFER),
                            obj.getDouble(EquipoEntry.CAPACIDAD),
                            obj.getString(EquipoEntry.CHAPA),
                            obj.getString(EquipoEntry.NAME),
                            obj.getString(EquipoEntry.PROVEEDORNOMBRE));

                    equiposList.add(equipo);
                }
                if (equiposList.size() > 0){
                    return equiposList;
                } else return null;
            }
        } catch (Exception e){
            e.printStackTrace();
        }

        return null;
    }

    private void searchEquipment() {
        String terms = etSearch.getText().toString();
        if (terms.trim().length() >= 1) {
            mSearchList = new ArrayList<>();
            for (int index = 0; index < mEquiposList.size(); index++) {
                Equipo item = mEquiposList.get(index);
                if (item.getName().toLowerCase().contains(terms.toLowerCase())
                        || item.getId().toLowerCase().contains(terms.toLowerCase())
                        || item.getChofer().toLowerCase().contains(terms.toLowerCase())
                        || item.getChapa().toLowerCase().contains(terms.toLowerCase())) {
                    mSearchList.add(item);
                }
            }
            recyclerAdapter = new EquipmentRecyclerAdapter(getContext(), mSearchList, SelectEquipmentFragment.this);
            recyclerView.setAdapter(recyclerAdapter);
            recyclerAdapter.notifyDataSetChanged();
        } else {
            recyclerAdapter = new EquipmentRecyclerAdapter(getContext(), mEquiposList, SelectEquipmentFragment.this);
            recyclerView.setAdapter(recyclerAdapter);
            recyclerAdapter.notifyDataSetChanged();
        }
    }
}
