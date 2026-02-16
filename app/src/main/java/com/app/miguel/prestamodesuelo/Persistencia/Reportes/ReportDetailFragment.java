package com.app.miguel.prestamodesuelo.Persistencia.Reportes;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.app.miguel.prestamodesuelo.Persistencia.Database.DBHelper;
import com.app.miguel.prestamodesuelo.Persistencia.Database.EquipoContract;
import com.app.miguel.prestamodesuelo.Persistencia.Equipo;
import com.app.miguel.prestamodesuelo.Persistencia.Viajes;
import com.app.miguel.prestamodesuelo.R;
import com.app.miguel.prestamodesuelo.UserSettings.SessionManager;
import com.squareup.picasso.Picasso;

import java.io.File;

public class ReportDetailFragment extends Fragment {

    private ReportsActivity homeActivity;
    private LinearLayout llAcarreo;
    private LinearLayout llRecepcion;
    private LinearLayout llError;
    private TextView tvIdentificador;
    private TextView tvProveedor;
    private TextView tvChofer;
    private TextView tvCapacidad;
    private TextView tvChapa;
    private TextView tvNombre;
    private TextView tvProgresiva;
    private TextView tvItemObra;
    private TextView tvProgresivaCarga;
    private TextView tvComentario;
    private LinearLayout llProgresivaCarga;
    private TextView tvError;
    private ImageView imageView;
    private TextView buttonBack;
    private Viajes mViaje;
    private Equipo mEquipo;

    public ReportDetailFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_report_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        homeActivity = (ReportsActivity) getContext();
        homeActivity.setDetailOpened(true);
    }

    @Override
    public void onResume() {
        super.onResume();

        initViews();
        setData();
    }

    @Override
    public void onDetach() {
        super.onDetach();
    }

    private void initViews() {
        llAcarreo = getView().findViewById(R.id.ll_acarreo);
        llRecepcion = getView().findViewById(R.id.ll_recepcion);
        llError = getView().findViewById(R.id.ll_error);
        tvIdentificador = getView().findViewById(R.id.tv_identificador);
        tvProveedor = getView().findViewById(R.id.tv_proveedor);
        tvCapacidad = getView().findViewById(R.id.tv_capacidad);
        tvChofer = getView().findViewById(R.id.tv_chofer);
        tvChapa = getView().findViewById(R.id.tv_chapa);
        tvNombre = getView().findViewById(R.id.tv_obs);
        imageView = getView().findViewById(R.id.cameraImage);
        tvComentario = getView().findViewById(R.id.tv_comment);
        tvProgresiva = getView().findViewById(R.id.tv_progresiva);
        tvItemObra = getView().findViewById(R.id.tv_item_obra);
        tvError = getView().findViewById(R.id.tv_error);
        tvProgresivaCarga = getView().findViewById(R.id.tv_progresiva_carga);
        llProgresivaCarga = getView().findViewById(R.id.ll_prog_carga);

        buttonBack = getView().findViewById(R.id.back_button);

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getActivity().getSupportFragmentManager().popBackStackImmediate();
            }
        });
    }

    private void setData() {
        mViaje = homeActivity.getViaje();
        mEquipo = findEquipment(mViaje.getEquipmentId());
        if (mEquipo != null) {
            if (mViaje.getTipoViaje().equals("acarreo")) {
                llAcarreo.setVisibility(View.VISIBLE);
                llRecepcion.setVisibility(View.VISIBLE);
            } else {
                llRecepcion.setVisibility(View.VISIBLE);
                llAcarreo.setVisibility(View.GONE);
            }

            tvIdentificador.setText(mViaje.getEquipmentId());
            tvProveedor.setText(mEquipo.getProveedorNombre());
            tvCapacidad.setText(mEquipo.getCapacidad().toString());
            tvChofer.setText(mEquipo.getChofer());
            tvChapa.setText(mEquipo.getChapa());
            tvNombre.setText(mEquipo.getName());

            if (mViaje.getTipoViaje().equals("acarreo")) {
                File file = new File(mViaje.getPhoto());
                imageView.setRotation(mViaje.getRotacion_foto());
                Picasso.with(getContext()).load(file).noPlaceholder().into(imageView);
            } else {
                tvProgresiva.setText(String.valueOf(mViaje.getProgresiva()));
                tvItemObra.setText(mViaje.getItemObraNombre());
                tvComentario.setText(mViaje.getComentario());
                if (mViaje.getReceptionType() == 2) {
                    tvProgresivaCarga.setText(String.valueOf(mViaje.getProgresivaCarga()));
                    llProgresivaCarga.setVisibility(View.VISIBLE);
                } else {
                    llProgresivaCarga.setVisibility(View.GONE);
                }
            }
        }
        if (mViaje.getError() != null && !mViaje.getError().isEmpty()) {
            tvError.setText(mViaje.getError());
            llError.setVisibility(View.VISIBLE);
        } else {
            if (mViaje.getSyncID() == null || mViaje.getSyncID().isEmpty()) {
                tvError.setText("Aún no ha sido enviado para sincronizar.");
                llError.setVisibility(View.VISIBLE);
            }
        }
    }

    private Equipo findEquipment(String vehicleId) {
        Equipo equipo = null;
        DBHelper dbHelper = new DBHelper(homeActivity);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = {EquipoContract.EquipoEntry._ID, EquipoContract.EquipoEntry.CODE, EquipoContract.EquipoEntry.NAME, EquipoContract.EquipoEntry.PROVEEDOR, EquipoContract.EquipoEntry.PROVEEDORNOMBRE, EquipoContract.EquipoEntry.CHOFER, EquipoContract.EquipoEntry.CAPACIDAD, EquipoContract.EquipoEntry.CHAPA};
        String where = EquipoContract.EquipoEntry.CODE + " = ?";
        String[] whereArgs = {vehicleId};

        Cursor cursorEquipo = db.query(EquipoContract.EquipoEntry.TABLE_NAME, projection, where, whereArgs, null, null, null);
        cursorEquipo.moveToFirst();
        if (cursorEquipo.getCount() > 0) {
            cursorEquipo.moveToFirst();
            String code = cursorEquipo.getString(cursorEquipo.getColumnIndex(EquipoContract.EquipoEntry.CODE));
            String nombreEquipo = cursorEquipo.getString(cursorEquipo.getColumnIndex(EquipoContract.EquipoEntry.NAME));
            String proveedor = cursorEquipo.getString(cursorEquipo.getColumnIndex(EquipoContract.EquipoEntry.PROVEEDORNOMBRE));
            String chofer = cursorEquipo.getString(cursorEquipo.getColumnIndex(EquipoContract.EquipoEntry.CHOFER));
            Double capacidad = cursorEquipo.getDouble(cursorEquipo.getColumnIndex(EquipoContract.EquipoEntry.CAPACIDAD));
            String chapa = cursorEquipo.getString(cursorEquipo.getColumnIndex(EquipoContract.EquipoEntry.CHAPA));
            equipo = new Equipo(code, proveedor, chofer, capacidad, chapa, nombreEquipo, proveedor);
            cursorEquipo.close();
            return equipo;
        } else {
            cursorEquipo.close();
            return null;
        }
    }
}
