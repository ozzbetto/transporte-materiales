package com.app.miguel.prestamodesuelo.Recepcion;


import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.app.miguel.prestamodesuelo.BaseActivity;
import com.app.miguel.prestamodesuelo.Persistencia.ItemObra;
import com.app.miguel.prestamodesuelo.R;
import com.app.miguel.prestamodesuelo.Recepcion.SelectItemObra.SelectItemObraFragment;
import com.app.miguel.prestamodesuelo.TakePhotoFragment;
import com.app.miguel.prestamodesuelo.UserSettings.SessionManager;

/**
 * A simple {@link Fragment} subclass.
 */
public class RecepcionProgresivaFragment extends Fragment {

    private int checkedItem = -1;
    private TextView tvItemObra;
    private TextView buttonBack;
    private EditText editTextProgresiva;
    private EditText editTextProgresivaCarga;
    private EditText editTextComentario;
    private LinearLayout llProgresivaCarga;
    private Button buttonNext;
    private BaseActivity homeActivity;
    private TextView tvUser;
    private TextView tvDate;
    private TextView tvTipoRecepcion;

    private ItemObra itemObra;


    public RecepcionProgresivaFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_recepcion_progresiva, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        homeActivity = (BaseActivity) getContext();
        initViews();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (homeActivity.getItemObra() != null) {
            this.setItemObra(homeActivity.getItemObra());
            tvItemObra.setText(this.getItemObra().getNombreItem());
        } else {
            tvItemObra.setText("Seleccionar");
        }
    }

    private void initViews() {
//        System.out.println(homeActivity.getTipoRecepcion());
        tvItemObra = getView().findViewById(R.id.tv_item_obra);
        buttonNext = getView().findViewById(R.id.btn_next);
        buttonBack = getView().findViewById(R.id.back_button);
        tvUser = getView().findViewById(R.id.tv_logged_user);
        tvDate = getView().findViewById(R.id.tv_date);
        tvTipoRecepcion = getView().findViewById(R.id.tv_tipo_recepcion);
        llProgresivaCarga = getView().findViewById(R.id.ll_prog_carga);
        editTextComentario = getView().findViewById(R.id.et_comentario);
        editTextProgresivaCarga = getView().findViewById(R.id.et_progresiva_carga);
        editTextProgresiva = getView().findViewById(R.id.et_progresiva);
        editTextProgresivaCarga.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (homeActivity.getTipoRecepcion() == 2) {
                    if (s.length() > 0 && editTextProgresiva.getText().length() > 0 && editTextProgresivaCarga.length() > 0 && getItemObra() != null){
                        buttonNext.setVisibility(View.VISIBLE);
                    } else {
                        buttonNext.setVisibility(View.GONE);
                    }
                } else {
                    if (s.length() > 0 && editTextProgresiva.getText().length() > 0 && getItemObra() != null) {
                        buttonNext.setVisibility(View.VISIBLE);
                    } else {
                        buttonNext.setVisibility(View.GONE);
                    }
                }
            }
        });
        editTextProgresiva.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() > 0 && (homeActivity.getTipoRecepcion() == 2 && editTextProgresivaCarga.getText().length() > 0) && getItemObra() != null) {
                    buttonNext.setVisibility(View.VISIBLE);
                } else {
                    buttonNext.setVisibility(View.GONE);
                }
            }
        });
        editTextProgresivaCarga.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    EditText editText = (EditText) v;
                    if (editText.length() > 0 && editTextProgresiva.length() > 0 && getItemObra() != null) {
                        buttonNext.setVisibility(View.VISIBLE);
                    } else {
                        buttonNext.setVisibility(View.GONE);
                    }
                }
            }
        });
        editTextProgresiva.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                EditText editText = (EditText) v;
                if (!hasFocus) {
                    if (editText.length() > 0 && (homeActivity.getTipoRecepcion() == 2 && editTextProgresivaCarga.length() > 0) && getItemObra() != null) {
                        buttonNext.setVisibility(View.VISIBLE);
                    } else {
                        buttonNext.setVisibility(View.GONE);
                    }
                }
            }
        });

        if (homeActivity.getTipoRecepcion() == 3) {
            llProgresivaCarga.setVisibility(View.GONE);
            tvTipoRecepcion.setText("Bascula");
        } else if (homeActivity.getTipoRecepcion() != 2) {
            llProgresivaCarga.setVisibility(View.GONE);
            tvTipoRecepcion.setText("Pŕestamo");
        } else {
            llProgresivaCarga.setVisibility(View.VISIBLE);
            tvTipoRecepcion.setText("Pista");
        }

        tvUser.setText(SessionManager.getsInstance().getLoggedUser().getUser());
        tvDate.setText(homeActivity.getDate());

        tvItemObra.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Fragment fragment = new SelectItemObraFragment();
                String tag = fragment.getClass().getSimpleName();
                FragmentManager manager = homeActivity.getSupportFragmentManager();
                FragmentTransaction ft = manager.beginTransaction();
                ft.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.slide_in_left, R.anim.slide_out_right);
                ft.replace(R.id.container, fragment, tag);
                ft.addToBackStack(null);
                ft.commit();
            }
        });

        buttonNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveData();
                if (!editTextProgresiva.getText().toString().isEmpty() && !editTextProgresivaCarga.getText().toString().isEmpty()){
                    Fragment fragment = new TakePhotoFragment();
                    String tag = fragment.getClass().getSimpleName();
                    FragmentManager manager = homeActivity.getSupportFragmentManager();
                    FragmentTransaction ft = manager.beginTransaction();
                    ft.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.slide_in_left, R.anim.slide_out_right);
                    ft.replace(R.id.container, fragment, tag);
                    ft.addToBackStack(null);
                    ft.commit();
                } else {
                    Fragment fragment = new RecepcionSummaryFragment();
                    String tag = fragment.getClass().getSimpleName();
                    FragmentManager manager = homeActivity.getSupportFragmentManager();
                    FragmentTransaction ft = manager.beginTransaction();
                    ft.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.slide_in_left, R.anim.slide_out_right);
                    ft.replace(R.id.container, fragment, tag);
                    ft.addToBackStack(null);
                    ft.commit();
                }

            }
        });

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homeActivity.getSupportFragmentManager().popBackStackImmediate();
            }
        });

    }

    private void saveData() {
        homeActivity.setProgresiva(this.editTextProgresiva.getText().toString());
        homeActivity.setComentario(this.editTextComentario.getText().toString());
        if (homeActivity.getTipoRecepcion() == 2) {
            homeActivity.setProgresivaCarga(this.editTextProgresivaCarga.getText().toString());
        }
    }

    public ItemObra getItemObra() {
        return itemObra;
    }

    public void setItemObra(ItemObra itemObra) {
        this.itemObra = itemObra;
        homeActivity.setItemObra(itemObra);
        if (homeActivity.getTipoRecepcion() == 2){
            if (itemObra != null && editTextProgresiva.getText().length() > 0 && editTextProgresivaCarga.getText().length() > 0) {
                buttonNext.setVisibility(View.VISIBLE);
            } else {
                buttonNext.setVisibility(View.GONE);
            }
        } else {
            if (itemObra != null && editTextProgresiva.getText().length() > 0) {
                buttonNext.setVisibility(View.VISIBLE);
            } else {
                buttonNext.setVisibility(View.GONE);
            }
        }
    }
}
