package com.app.miguel.prestamodesuelo.Recepcion;


import android.content.ContentValues;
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
import com.app.miguel.prestamodesuelo.Persistencia.Equipo;
import com.app.miguel.prestamodesuelo.R;
import com.app.miguel.prestamodesuelo.UserSettings.SessionManager;
import com.squareup.picasso.Picasso;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

/**
 * A simple {@link Fragment} subclass.
 */
public class RecepcionSummaryFragment extends Fragment implements MessageDialogFragment.MessageDialogListener {

    private BaseActivity homeActivity;
    private TextView tvIdentificador;
    private TextView tvProveedor;
    private TextView tvChofer;
    private TextView tvCapacidad;
    private TextView tvChapa;
    private TextView tvProgresiva;
    private TextView tvItemObra;
    private TextView tvTipoRecepcion;
    private Button buttonSave;
    private TextView buttonBack;
    private LinearLayout llProgresivaCarga;
    private LinearLayout llRecepcionImage;
    private TextView tvProgresivaCarga;
    private TextView tvUser;
    private TextView tvDate;
    private ImageView imageView;
    private DBHelper dbHelper;
    private SQLiteDatabase database;


    public RecepcionSummaryFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        homeActivity = (BaseActivity) getContext();
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_recepcion_summary, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DBHelper(homeActivity);
        initViews();
        setData();
    }

    private void initViews(){

        tvIdentificador = getView().findViewById(R.id.tv_identificador);
        tvProveedor = getView().findViewById(R.id.tv_proveedor);
        tvCapacidad = getView().findViewById(R.id.tv_capacidad);
        tvChofer = getView().findViewById(R.id.tv_chofer);
        tvChapa = getView().findViewById(R.id.tv_chapa);
        tvProgresiva = getView().findViewById(R.id.tv_progresiva);
        tvItemObra = getView().findViewById(R.id.tv_item_obra);
        tvTipoRecepcion = getView().findViewById(R.id.tv_tipo_recepcion);
        tvProgresivaCarga = getView().findViewById(R.id.tv_progresiva_carga);
        tvUser = getView().findViewById(R.id.tv_logged_user);
        tvDate = getView().findViewById(R.id.tv_date);
        imageView = getView().findViewById(R.id.cameraImage);

        llProgresivaCarga = getView().findViewById(R.id.ll_prog_carga);
        llRecepcionImage = getView().findViewById(R.id.ll_recepcion_image);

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
                    showMessageDialog("Atención", "¡Recepción guardada con éxito!");
                    Handler handler = new Handler();
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            homeActivity.finish();
                        }
                    }, 3000);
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
        tvProgresiva.setText(homeActivity.getProgresiva());
        tvItemObra.setText(homeActivity.getItemObra().getNombreItem());
        if (homeActivity.getTipoRecepcion() == 2){
            tvTipoRecepcion.setText("De Pista");
            tvProgresivaCarga.setText(homeActivity.getProgresivaCarga());
            imageView.setRotation(homeActivity.getRotationAngle());
            Picasso.with(getContext()).load(SessionManager.getsInstance().getPhotoFile()).placeholder(R.drawable.ic_image).noFade().into(imageView);
            llProgresivaCarga.setVisibility(View.VISIBLE);
            llRecepcionImage.setVisibility(View.VISIBLE);
        } else {
            if (homeActivity.getTipoRecepcion() == 3){
                tvTipoRecepcion.setText("Bascula");
            }else{
                tvTipoRecepcion.setText("De Préstamo");
            }
            llProgresivaCarga.setVisibility(View.GONE);
            llRecepcionImage.setVisibility(View.GONE);

        }

        tvUser.setText(SessionManager.getsInstance().getLoggedUser().getUser());
        tvDate.setText(homeActivity.getDate());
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

        String strDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        String strHora = new SimpleDateFormat("HH:mm:ss").format(new Date());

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

        ContentValues values = new ContentValues();
        values.put(ViajesContract.ViajeEntry.VIAJE_ID, UUID.randomUUID().toString().concat(fecha_hora));
        values.put(ViajesContract.ViajeEntry.DEVICE_ID, androidId);
        values.put(ViajesContract.ViajeEntry.TIPO_VIAJE, 2);
        values.put(ViajesContract.ViajeEntry.TIPO_RECEPCION, homeActivity.getTipoRecepcion());
        values.put(ViajesContract.ViajeEntry.TRANS_DATE, strDate);
        values.put(ViajesContract.ViajeEntry.TRANS_TIME, strHora);
        values.put(ViajesContract.ViajeEntry.USER_ID, SessionManager.getsInstance().getLoggedUser().getUser());
        values.put(ViajesContract.ViajeEntry.EQUIPMENT_ID, homeActivity.getEquipo().getId());
        values.put(ViajesContract.ViajeEntry.EQUIPMENT_NAME, homeActivity.getEquipo().getName());
        values.put(ViajesContract.ViajeEntry.LATITUDE, homeActivity.getLatitude().floatValue());
        values.put(ViajesContract.ViajeEntry.LONGITUDE, homeActivity.getLongitude().floatValue());
        values.put(ViajesContract.ViajeEntry.PROGRESIVA, Float.valueOf(homeActivity.getProgresiva()));
        if (homeActivity.getTipoRecepcion() == 2) {
            values.put(ViajesContract.ViajeEntry.PROGRESIVA_CARGA, Float.valueOf(homeActivity.getProgresivaCarga()));
            values.put(ViajesContract.ViajeEntry.ROTACION_PHOTO, homeActivity.getRotationAngle());
            values.put(ViajesContract.ViajeEntry.PHOTO, homeActivity.getUriImagenEquipo());
        }
        values.put(ViajesContract.ViajeEntry.ITEM_OBRA_ID, homeActivity.getItemObra().getId());
        values.put(ViajesContract.ViajeEntry.ITEM_OBRA_NAME, homeActivity.getItemObra().getNombreItem());
        values.put(ViajesContract.ViajeEntry.COMMENT, homeActivity.getComentario());

        long newRowId = database.insert(ViajesContract.ViajeEntry.TABLE_NAME, null, values);
        database.close();
        if (newRowId > -1) {
            return true;
        }
        return false;
    }

    @Override
    public void onDialogPositiveClick(DialogFragment dialog) {
        SessionManager.getsInstance().clearSession();
        homeActivity.finish();
    }
}
