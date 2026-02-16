package com.app.miguel.prestamodesuelo.Prestamo;


import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.DialogFragment;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.app.miguel.prestamodesuelo.BaseActivity;
import com.app.miguel.prestamodesuelo.MessageDialogFragment;
import com.app.miguel.prestamodesuelo.Persistencia.Database.DBHelper;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ViajesContract;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ViajesContract.ViajeEntry;
import com.app.miguel.prestamodesuelo.Persistencia.Equipo;
import com.app.miguel.prestamodesuelo.Persistencia.Viajes;
import com.app.miguel.prestamodesuelo.R;
import com.app.miguel.prestamodesuelo.UserSettings.SessionManager;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

/**
 * A simple {@link Fragment} subclass.
 */
public class PrestamoSummaryFragment extends Fragment implements MessageDialogFragment.MessageDialogListener {

    private BaseActivity homeActivity;
    private TextView tvIdentificador;
    private TextView tvProveedor;
    private TextView tvChofer;
    private TextView tvCapacidad;
    private TextView tvChapa;
    private TextView tvZona;

    private LinearLayout llCargaBascula;
    private TextView tvArticulo;
    private TextView tvCantidad;
    private TextView tvIDPesaje;
    private TextView tvNroTicket;

    private TextView tvUser;
    private TextView tvDate;
    private ImageView imageView;
    private Button buttonSave;
    private TextView buttonBack;
    private DBHelper dbHelper;
    private SQLiteDatabase database;
    private Viajes viaje;


    public PrestamoSummaryFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        homeActivity = (BaseActivity) getContext();
        return inflater.inflate(R.layout.fragment_prestamo_summary, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DBHelper(homeActivity);
        initViews();
        setData();
    }

    private void initViews() {

        tvIdentificador = getView().findViewById(R.id.tv_identificador);
        llCargaBascula = getView().findViewById(R.id.ll_carga_bascula);
        tvProveedor = getView().findViewById(R.id.tv_proveedor);
        tvCapacidad = getView().findViewById(R.id.tv_capacidad);
        tvChofer = getView().findViewById(R.id.tv_chofer);
        tvChapa = getView().findViewById(R.id.tv_chapa);
        tvZona = getView().findViewById(R.id.tv_zona);
        imageView = getView().findViewById(R.id.cameraImage);
        tvArticulo = getView().findViewById(R.id.tv_articulo);
        tvCantidad = getView().findViewById(R.id.tv_cantidad);
        tvIDPesaje = getView().findViewById(R.id.tv_id_pesaje);
        tvNroTicket = getView().findViewById(R.id.tv_nro_ticket);

        tvUser = getView().findViewById(R.id.tv_logged_user);
        tvDate = getView().findViewById(R.id.tv_date);
        tvUser.setText(SessionManager.getsInstance().getLoggedUser().getUser());
        tvDate.setText(homeActivity.getDate());

        buttonBack = getView().findViewById(R.id.back_button);
        buttonSave = getView().findViewById(R.id.btn_save);

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homeActivity.getSupportFragmentManager().popBackStackImmediate();
            }
        });

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (saveData()) {
                    showMessageDialog("Atención", "¡Carga guardada con éxito!");
                    Handler handler = new Handler();
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            homeActivity.finish();
                        }
                    }, 2500);
                } else {
                    //TODO:Show error message
                }
            }
        });
    }

    private void setData() {
        Equipo equipo = homeActivity.getEquipo();
        tvIdentificador.setText(equipo.getId());
        tvProveedor.setText(equipo.getProveedor());
        tvCapacidad.setText(equipo.getCapacidad().toString());
        tvChofer.setText(equipo.getChofer());
        tvChapa.setText(equipo.getChapa());
        tvZona.setText(homeActivity.getZonaPrestamo().getName());

        if ( homeActivity.getTipoCarga() == 3 ) {
            llCargaBascula.setVisibility(View.VISIBLE);
            JSONObject qrData = SessionManager.getsInstance().getQrData();
            if (qrData != null) {
                tvArticulo.setText(qrData.optString("Item"));
                tvCantidad.setText(qrData.optString("Qty"));
                tvIDPesaje.setText(qrData.optString("Id_pesaje"));
                tvNroTicket.setText(qrData.optString("nro_tickect"));
            }
        }

        imageView.setRotation(homeActivity.getRotationAngle());
        Picasso.with(getContext()).load(SessionManager.getsInstance().getPhotoFile()).placeholder(R.drawable.ic_image).noFade().into(imageView);
    }

    public void showMessageDialog(String title, String message) {
        DialogFragment fragment = MessageDialogFragment.newInstance(title, message, this);

        fragment.show(homeActivity.getSupportFragmentManager(), title);
    }

    public void closeDialog(String dialogName) {
        FragmentManager fragmentManager = homeActivity.getSupportFragmentManager();
        DialogFragment fragment = (DialogFragment) fragmentManager.findFragmentByTag(dialogName);
        if(fragment != null) {
            fragment.dismiss();
        }
    }

    @Override
    public void onDialogPositiveClick(DialogFragment dialog) {
        homeActivity.clearSession();
        homeActivity.finish();
    }

    private boolean saveData(){
        database = dbHelper.getWritableDatabase();
        String androidId = Settings.Secure.getString(homeActivity.getContentResolver(),
                Settings.Secure.ANDROID_ID);
        Calendar calendar = Calendar.getInstance();
        int cDay = calendar.get(Calendar.DAY_OF_MONTH);
        int cMonth = calendar.get(Calendar.MONTH) + 1;
        int cYear = calendar.get(Calendar.YEAR);
        int cHour = calendar.get(Calendar.HOUR_OF_DAY);
        int cMinute = calendar.get(Calendar.MINUTE);
        int cSecond = calendar.get(Calendar.SECOND);

        String strDate;
        String strHora;
        JSONObject qrData = SessionManager.getsInstance().getQrData();
        if ( homeActivity.getTipoCarga() == 3 && qrData != null ) {
            strDate = qrData.optString("date");
            strHora = qrData.optString("time");
        } else {
            strDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            strHora = new SimpleDateFormat("HH:mm:ss").format(new Date());
        }

        final String separador = "/";
        String fec_alta = String.valueOf(cDay) + separador +
                String.valueOf(cMonth) + separador +
                String.valueOf(cYear) + " " +
                String.valueOf(cHour) + ":" +
                String.valueOf(cMinute) + ":" +
                String.valueOf(cSecond);
        String fec_alta_simple = String.valueOf(cDay) + separador +
                String.valueOf(cMonth) + separador +
                String.valueOf(cYear);
        String hora = String.valueOf(cHour) + ":" +
                String.valueOf(cMinute) + ":" +
                String.valueOf(cSecond);

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String fecha_hora = simpleDateFormat.format(new Date());

        SessionManager.getsInstance().setZonaObra(homeActivity.getZonaPrestamo());

        ContentValues values = new ContentValues();
        values.put(ViajeEntry.VIAJE_ID, UUID.randomUUID().toString().concat(fecha_hora));
        values.put(ViajeEntry.DEVICE_ID, androidId);
        values.put(ViajeEntry.TIPO_VIAJE, homeActivity.getTipoCarga());
        values.put(ViajeEntry.TIPO_RECEPCION, -1);
        values.put(ViajeEntry.TRANS_DATE, strDate);
        values.put(ViajeEntry.TRANS_TIME, strHora);
        values.put(ViajeEntry.USER_ID, SessionManager.getsInstance().getLoggedUser().getUser());
        values.put(ViajeEntry.EQUIPMENT_ID, homeActivity.getEquipo().getId());
        values.put(ViajeEntry.EQUIPMENT_NAME, homeActivity.getEquipo().getName());
        values.put(ViajeEntry.ZONE_ID, homeActivity.getZonaPrestamo().getCode());
        values.put(ViajeEntry.ZONE_NAME, homeActivity.getZonaPrestamo().getName());
        values.put(ViajeEntry.LATITUDE, homeActivity.getLatitude().floatValue());
        values.put(ViajeEntry.LONGITUDE, homeActivity.getLongitude().floatValue());
        values.put(ViajeEntry.ROTACION_PHOTO, homeActivity.getRotationAngle());
        values.put(ViajeEntry.PHOTO, homeActivity.getUriImagenEquipo());

        values.put(ViajeEntry.ARTICULO, qrData.optString("Item"));
        values.put(ViajeEntry.CANTIDAD, qrData.optString("Qty"));
        values.put(ViajeEntry.ID_PESAJE, qrData.optString("Id_pesaje"));
        values.put(ViajeEntry.NRO_TICKET, qrData.optString("nro_tickect"));

        long newRowId = database.insert(ViajeEntry.TABLE_NAME, null, values);
        database.close();
        if ( homeActivity.getTipoCarga() == 3 ) {
            SessionManager.getsInstance().setZonaObra(null);
            homeActivity.setZonaPrestamo(null);
        }
        if (newRowId > -1) {
            return true;
        }
        return false;
    }
}
