package com.app.miguel.prestamodesuelo.Recepcion.SelectItemObra;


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
import com.app.miguel.prestamodesuelo.BaseActivity;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ItemObraContract;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ItemObraContract.ItemObraEntry;
import com.app.miguel.prestamodesuelo.Persistencia.ItemObra;
import com.app.miguel.prestamodesuelo.R;
import com.app.miguel.prestamodesuelo.Utils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * A simple {@link Fragment} subclass.
 */
public class SelectItemObraFragment extends Fragment {

    private EditText etSearch;
    private RecyclerView recyclerView;
    private BaseActivity homeActivity;
    private ArrayList<ItemObra> mItemObraList;
    private ArrayList<ItemObra> mSearchList;
    private ItemObraRecyclerAdapter recyclerAdapter;
    private ItemObra itemObraSelected;
    private View rootView;
    private TextWatcher searchTextWatcher;

    private Button buttonContinue;
    private TextView buttonBack;
    private ItemObra itemObra;


    public SelectItemObraFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        rootView = inflater.inflate(R.layout.fragment_select_item_obra, container, false);
        return rootView;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        homeActivity = (BaseActivity) context;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews();
    }

    private void initViews(){
        recyclerView = getView().findViewById(R.id.recyclerView);
        buttonContinue = getView().findViewById(R.id.btn_continue);
        buttonBack = getView().findViewById(R.id.back_button);
        etSearch = getView().findViewById(R.id.et_search);
        ArrayList<ItemObra> itemObraList = getItemObraList();
        configureRecyclerView(itemObraList);

        buttonContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homeActivity.getSupportFragmentManager().popBackStackImmediate();
            }
        });

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homeActivity.setEquipo(null);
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

    private void configureRecyclerView(ArrayList<ItemObra> itemObraArrayList){
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        mItemObraList = itemObraArrayList;
        recyclerAdapter = new ItemObraRecyclerAdapter(getContext(), mItemObraList, this);
        recyclerView.setAdapter(recyclerAdapter);
    }

    public void setItemObraSelected(ItemObra itemObra) {
        this.itemObraSelected = itemObra;
        homeActivity.setItemObra(itemObra);
        if (itemObra != null) {
            buttonContinue.setEnabled(true);
            buttonContinue.setTextColor(homeActivity.getResources().getColor(R.color.white));
        } else {
            buttonContinue.setEnabled(false);
            buttonContinue.setTextColor(homeActivity.getResources().getColor(R.color.gray_disabled));
        }
    }

    private ArrayList<ItemObra> getItemObraList(){
        String query = "select * from " + ItemObraEntry.TABLE_NAME;
        String[] whereArgs = null;
        JSONArray jsonArray = Utils.getRegistroTablas(homeActivity, query, null);
        ArrayList<ItemObra> itemObraList = new ArrayList<>();
        try {
            if (jsonArray.length() > 0) {
                for (int index = 0; index < jsonArray.length(); index++) {
                    JSONObject obj = jsonArray.getJSONObject(index);
                    ItemObra itemObra = new ItemObra(obj.getString(ItemObraEntry.CODE),
                            obj.getString(ItemObraEntry.NAME));

                    itemObraList.add(itemObra);
                }
                if (itemObraList.size() > 0){
                    return itemObraList;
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
            for (int index = 0; index < mItemObraList.size(); index++) {
                ItemObra item = mItemObraList.get(index);
                if (item.getNombreItem().toLowerCase().contains(terms.toLowerCase()) || item.getId().toLowerCase().contains(terms.toLowerCase())) {
                    mSearchList.add(item);
                }
            }
            recyclerAdapter = new ItemObraRecyclerAdapter(getContext(), mSearchList, SelectItemObraFragment.this);
            recyclerView.setAdapter(recyclerAdapter);
            recyclerAdapter.notifyDataSetChanged();
        } else {
            recyclerAdapter = new ItemObraRecyclerAdapter(getContext(), mItemObraList, SelectItemObraFragment.this);
            recyclerView.setAdapter(recyclerAdapter);
            recyclerAdapter.notifyDataSetChanged();
        }
    }

    public ItemObra getItemObra() {
        return itemObra;
    }

    public void setItemObra(ItemObra itemObra) {
        this.itemObra = itemObra;
        homeActivity.setItemObra(itemObra);
    }
}
