package com.app.miguel.prestamodesuelo.Persistencia.Reportes;


import android.app.DatePickerDialog;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.view.ViewTreeObserver;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.app.miguel.prestamodesuelo.HomeActivity;
import com.app.miguel.prestamodesuelo.Persistencia.Database.DBHelper;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ViajesContract.ViajeEntry;
import com.app.miguel.prestamodesuelo.Persistencia.Equipo;
import com.app.miguel.prestamodesuelo.Persistencia.Reportes.SelectEquipment.SelectEquipmentFragment;
import com.app.miguel.prestamodesuelo.Persistencia.Viajes;
import com.app.miguel.prestamodesuelo.R;
import com.app.miguel.prestamodesuelo.SyncTask;
import com.app.miguel.prestamodesuelo.Utils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;

/**
 * A simple {@link Fragment} subclass.
 */
public class ReportsFragment extends Fragment {

    private static final String equipos[] = {"Equipo 1", "Equipo 2", "Equipo 3", "Equipo 4", "Equipo 5"};

    private TextView tvFechaIni;
    private TextView tvFechaFin;
    private TextView tvEquipo;
    private TextView buttonFilter;
    private TextView buttonBack;
    private RadioButton radioButtonTodos;
    private RadioButton radioButtonSincronizados;
    private RadioButton radioButtonNoSincronizados;
    private TextView pendienteQty;
    private TextView enviadoQty;
    private Button btnSendViajes;
    private RecyclerView recyclerView;
    private ArrayList<Viajes> reportItemArrayList;
    private ReportRecyclerAdapter recyclerAdapter;
    private RelativeLayout rlCurtainReport;
    private ImageView imageView;
    private int checkedItem = -1;

    private static final String CERO = "0";
    private static final String BARRA = "-";
    public final Calendar c = Calendar.getInstance();
    //Variables para obtener la fecha
    final int mes = c.get(Calendar.MONTH);
    final int dia = c.get(Calendar.DAY_OF_MONTH);
    final int anio = c.get(Calendar.YEAR);
    private DBHelper dbHelper;
    private SQLiteDatabase database;
    private Equipo equipo;
    private ReportsActivity homeActivity;


    public ReportsFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        if (savedInstanceState != null){
            this.reportItemArrayList = (ArrayList<Viajes>) savedInstanceState.get("reportItemArrayList");
            this.recyclerAdapter = (ReportRecyclerAdapter) savedInstanceState.get("recyclerAdapter");
            this.recyclerView = (RecyclerView) savedInstanceState.get("recyclerView");
            this.checkedItem = savedInstanceState.getInt("checkedItem");
            this.equipo = (Equipo) savedInstanceState.get("equipo");
            this.tvFechaIni = (TextView) savedInstanceState.get("tvFechaIni");
            this.tvFechaFin = (TextView) savedInstanceState.get("tvFechaFin");
        }

        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_reports, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        homeActivity = (ReportsActivity) getContext();
        dbHelper = new DBHelper(homeActivity);
        initViews();
    }



    @Override
    public void onResume() {
        super.onResume();
        if (homeActivity.getFechaIni() != null){
            tvFechaIni.setText(homeActivity.getFechaIni());
        }
        if (homeActivity.getFechaFin() != null){
            tvFechaFin.setText(homeActivity.getFechaFin());
        }
        if (homeActivity.getSelectedEquipo() != null){
            this.setEquipo(homeActivity.getSelectedEquipo());
            tvEquipo.setText(this.getEquipo().getName());
            try {
                getData();
            } catch (JSONException e) {
                e.printStackTrace();
            }
        } else {
            if (homeActivity.isDetailOpened()){
                try {
                    getData();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void initViews() {

        tvFechaIni = getView().findViewById(R.id.tv_fecha_ini);
        tvFechaFin = getView().findViewById(R.id.tv_fecha_fin);

        String diaFormateado = (dia < 10) ? CERO + String.valueOf(dia) : String.valueOf(dia);
        //Formateo el mes obtenido: antepone el 0 si son menores de 10
        String mesFormateado = (mes < 10) ? CERO + String.valueOf(mes + 1) : String.valueOf(mes);

        tvFechaIni.setText(String.valueOf(anio) + BARRA + mesFormateado + BARRA + diaFormateado);
        tvFechaFin.setText(String.valueOf(anio) + BARRA + mesFormateado + BARRA + diaFormateado);

        tvEquipo = getView().findViewById(R.id.tv_equipo);
        buttonFilter = getView().findViewById(R.id.tv_filter);
        buttonBack = getView().findViewById(R.id.back_button);
        radioButtonTodos = getView().findViewById(R.id.checkbox_todos);
        radioButtonSincronizados = getView().findViewById(R.id.checkbox_sync);
        radioButtonNoSincronizados = getView().findViewById(R.id.checkbox_no_sync);

        rlCurtainReport = getView().findViewById(R.id.rl_curtain_report);
        imageView = getView().findViewById(R.id.image_rotate);
        rlCurtainReport.setTag(rlCurtainReport.getVisibility());
        rlCurtainReport.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                int newVis = rlCurtainReport.getVisibility();
                if ((int) rlCurtainReport.getTag() != newVis) {
                    if (newVis == View.VISIBLE) {
                        imageView.clearAnimation();
                        RotateAnimation rotate = new RotateAnimation(
                                0, 360,
                                Animation.RELATIVE_TO_SELF, 0.5f,
                                Animation.RELATIVE_TO_SELF, 0.5f
                        );
                        rotate.setDuration(1500);
                        rotate.setRepeatCount(Animation.INFINITE);
                        rotate.setInterpolator(new LinearInterpolator());
                        imageView.startAnimation(rotate);
                    } else {
                        imageView.clearAnimation();
                    }
                    //visibility has changed
                    rlCurtainReport.setTag(rlCurtainReport.getVisibility());
                }
            }
        });
        pendienteQty = getView().findViewById(R.id.pendiente_qty);
        enviadoQty = getView().findViewById(R.id.enviado_qty);
        pendienteQty.setText("Pendientes: 0");
        enviadoQty.setText("Enviados 0");
        btnSendViajes = getView().findViewById(R.id.btn_send_viajes);
        btnSendViajes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if ( pendienteQty.getText().equals("Pendientes: 0") ) return;
                sendViajes();
            }
        });

        buttonFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                mockData();
                try {
                    getData();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homeActivity.finish();
            }
        });

        tvFechaIni.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                obtenerFecha(tvFechaIni);
            }
        });

        tvFechaFin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                obtenerFecha(tvFechaFin);
            }
        });

        tvEquipo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Fragment fragment = new SelectEquipmentFragment();
                String tag = fragment.getClass().getSimpleName();
                FragmentManager manager = homeActivity.getSupportFragmentManager();
                FragmentTransaction ft = manager.beginTransaction();
                ft.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.slide_in_left, R.anim.slide_out_right);
                ft.replace(R.id.container, fragment, tag);
                ft.addToBackStack(null);
                ft.commit();
            }
        });

        recyclerView = getView().findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(homeActivity));
        reportItemArrayList = new ArrayList<>();
        recyclerAdapter = new ReportRecyclerAdapter(homeActivity, reportItemArrayList);
        recyclerView.setAdapter(recyclerAdapter);

    }

    private void getData() throws JSONException {
        String query = null, querySync;
        String[] whereArgs = new String[0];
        if (!tvEquipo.getText().toString().equalsIgnoreCase("Seleccionar")) {
            if (radioButtonTodos.isChecked()){
                query = "select * from " + ViajeEntry.TABLE_NAME + " where ( " + ViajeEntry.TRANS_DATE + " between ? and ? ) and ( " + ViajeEntry.EQUIPMENT_ID + " = ? )";
                whereArgs = new String[]{tvFechaIni.getText().toString(), tvFechaFin.getText().toString(), getEquipo().getId()};
            } else if (radioButtonSincronizados.isChecked()){
                query = "select * from " + ViajeEntry.TABLE_NAME + " where ( " + ViajeEntry.TRANS_DATE + " between ? and ? ) and ( " + ViajeEntry.EQUIPMENT_ID + " = ? )";
                querySync = " AND " + ViajeEntry.SYNC_ID + " IS NOT NULL OR " + ViajeEntry.SYNC_ID + " != ?";
                query = query.concat(querySync);
                whereArgs = new String[]{tvFechaIni.getText().toString(), tvFechaFin.getText().toString(), getEquipo().getId(), ""};
            } else if (radioButtonNoSincronizados.isChecked()){
                query = "select * from " + ViajeEntry.TABLE_NAME + " where ( " + ViajeEntry.TRANS_DATE + " between ? and ? ) and ( " + ViajeEntry.EQUIPMENT_ID + " = ? )";
                querySync = " AND " + ViajeEntry.SYNC_ID + " IS NULL OR " + ViajeEntry.SYNC_ID + " = ?";
                query = query.concat(querySync);
                whereArgs = new String[]{tvFechaIni.getText().toString(), tvFechaFin.getText().toString(), getEquipo().getId(), ""};
            }
        } else {
            if (radioButtonTodos.isChecked()){
                query = "select * from " + ViajeEntry.TABLE_NAME + " where ( " + ViajeEntry.TRANS_DATE + " between ? and ? )";
                whereArgs = new String[]{tvFechaIni.getText().toString(), tvFechaFin.getText().toString()};
            } else if (radioButtonSincronizados.isChecked()){
                query = "select * from " + ViajeEntry.TABLE_NAME + " where ( " + ViajeEntry.TRANS_DATE + " between ? and ? )";
                querySync = " AND (" + ViajeEntry.SYNC_ID + " IS NOT NULL OR " + ViajeEntry.SYNC_ID + " != ? )";
                query = query.concat(querySync);
                whereArgs = new String[]{tvFechaIni.getText().toString(), tvFechaFin.getText().toString(), ""};
            } else if (radioButtonNoSincronizados.isChecked()){
                query = "select * from " + ViajeEntry.TABLE_NAME + " where ( " + ViajeEntry.TRANS_DATE + " between ? and ? )";
                querySync = " AND " + ViajeEntry.SYNC_ID + " IS NULL OR " + ViajeEntry.SYNC_ID + " = ?";
                query = query.concat(querySync);
                whereArgs = new String[]{tvFechaIni.getText().toString(), tvFechaFin.getText().toString(), ""};
            }
        }
        reportItemArrayList.clear();
        recyclerAdapter.notifyDataSetChanged();
        JSONArray jsonArray = Utils.getRegistroTablas(homeActivity, query, whereArgs);
        pendienteQty.setText("Pendientes: 0");
        enviadoQty.setText("Enviados 0");
        int pendiente = 0;
        int enviado = 0;
        if (jsonArray != null) {
            if (jsonArray.length() > 0) {
                for (int index = 0; index < jsonArray.length(); index++) {
                    String tipoViaje;
                    float progresiva;
                    JSONObject obj = jsonArray.getJSONObject(index);

                    if (obj.getInt(ViajeEntry.TIPO_VIAJE) == 1) {
                        tipoViaje = "acarreo";
                        progresiva = 0;
                    } else {
                        tipoViaje = "recepcion";

                        //si el progresiva str es null, entonces le damos valor 0
                        String progresivaStr = obj.getString(ViajeEntry.PROGRESIVA);
                        if (progresivaStr != null && !progresivaStr.isEmpty() && !progresivaStr.equalsIgnoreCase("null")) {
                            progresiva = Float.valueOf(progresivaStr);

                        } else {
                            progresiva = 0;
                        }
                    }

                    Viajes viaje = new Viajes(obj.getString(ViajeEntry.VIAJE_ID),
                            obj.getString(ViajeEntry.DEVICE_ID),
                            obj.getString(ViajeEntry.TRANS_DATE),
                            obj.getString(ViajeEntry.TRANS_TIME),
                            tipoViaje,
                            obj.getInt(ViajeEntry.TIPO_VIAJE),
                            obj.getString(ViajeEntry.USER_ID),
                            obj.getString(ViajeEntry.EQUIPMENT_ID),
                            obj.getString(ViajeEntry.EQUIPMENT_NAME),
                            obj.getString(ViajeEntry.ZONE_ID),
                            obj.getString(ViajeEntry.ZONE_NAME),
                            (float) obj.getDouble(ViajeEntry.LATITUDE),
                            (float) obj.getDouble(ViajeEntry.LONGITUDE),
                            obj.getString(ViajeEntry.PHOTO),
                            progresiva,
                            obj.getString(ViajeEntry.ITEM_OBRA_ID));

                    if (tipoViaje.equals("acarreo")){
                        viaje.setRotacion_foto(obj.getInt(ViajeEntry.ROTACION_PHOTO));
                    } else {
                        viaje.setItemObraNombre(obj.getString(ViajeEntry.ITEM_OBRA_NAME));
                        viaje.setComentario(obj.getString(ViajeEntry.COMMENT));
                        if (obj.getInt(ViajeEntry.TIPO_RECEPCION) != -1){
                            viaje.setReceptionType(obj.getInt(ViajeEntry.TIPO_RECEPCION));
                            if (viaje.getReceptionType() != 1){
                                String progCarga = obj.getString(ViajeEntry.PROGRESIVA_CARGA);

                                //si la carga es 0 o null, se cargará 0
                                float progCargaValue = (progCarga != null && !progCarga.isEmpty() && !progCarga.equalsIgnoreCase("null"))
                                        ? Float.valueOf(progCarga)
                                        : 0.0f;
                                viaje.setProgresivaCarga(progCargaValue);
                            }
                        }
                    }
                    if (obj.getString(ViajeEntry.SYNC_ID) != null && !obj.getString(ViajeEntry.SYNC_ID).isEmpty()) {
                        viaje.setSyncID(obj.getString(ViajeEntry.SYNC_ID));
                        enviado += 1;
                    } else {
                        pendiente += 1;
                    }
                    if (obj.getString(ViajeEntry.ERROR_MESSAGE) != null && !obj.getString(ViajeEntry.ERROR_MESSAGE).isEmpty()) {
                        viaje.setError(obj.getString(ViajeEntry.ERROR_MESSAGE));
                    }
                    reportItemArrayList.add(viaje);
                }
                pendienteQty.setText("Pendientes: " + pendiente);
                enviadoQty.setText("Enviados: " + enviado);
                recyclerAdapter = new ReportRecyclerAdapter(homeActivity, reportItemArrayList);
                recyclerView.setAdapter(recyclerAdapter);
                recyclerAdapter.notifyDataSetChanged();
            }
        }
    }

    private void obtenerFecha(final TextView textView) {
        DatePickerDialog recogerFecha = new DatePickerDialog(homeActivity, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                //Esta variable lo que realiza es aumentar en uno el mes ya que comienza desde 0 = enero
                final int mesActual = month + 1;
                //Formateo el día obtenido: antepone el 0 si son menores de 10
                String diaFormateado = (dayOfMonth < 10) ? CERO + String.valueOf(dayOfMonth) : String.valueOf(dayOfMonth);
                //Formateo el mes obtenido: antepone el 0 si son menores de 10
                String mesFormateado = (mesActual < 10) ? CERO + String.valueOf(mesActual) : String.valueOf(mesActual);
                //Muestro la fecha con el formato deseado
                textView.setText(year + BARRA + mesFormateado + BARRA + diaFormateado);
                if (textView.getId() == R.id.tv_fecha_ini){
                    homeActivity.setFechaIni(year + BARRA + mesFormateado + BARRA + diaFormateado);
                } else {
                    homeActivity.setFechaFin(year + BARRA + mesFormateado + BARRA + diaFormateado);
                }


            }
            //Estos valores deben ir en ese orden, de lo contrario no mostrara la fecha actual
            /**
             *También puede cargar los valores que usted desee
             */
        }, anio, mes, dia);
        //Muestro el widget
        recogerFecha.show();

    }

    private void sendViajes() {
        rlCurtainReport.setVisibility(View.VISIBLE);
        timerSync();
        SyncTask syncTask = new SyncTask(homeActivity, "home");
        syncTask.execute();
    }

    private void timerSync(){
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (rlCurtainReport.getVisibility() == View.VISIBLE){
                    rlCurtainReport.setVisibility(View.GONE);
                    try {
                        getData();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }
        }, 15000);
    }


    public Equipo getEquipo() {
        return equipo;
    }

    public void setEquipo(Equipo equipo) {
        this.equipo = equipo;
    }
}
