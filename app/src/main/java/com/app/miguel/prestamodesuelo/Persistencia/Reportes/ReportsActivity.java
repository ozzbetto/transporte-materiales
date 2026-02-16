package com.app.miguel.prestamodesuelo.Persistencia.Reportes;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.View;
import android.widget.DatePicker;
import android.widget.FrameLayout;
import android.widget.TextView;
import com.app.miguel.prestamodesuelo.Persistencia.Database.DBHelper;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ViajesContract;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ViajesContract.ViajeEntry;
import com.app.miguel.prestamodesuelo.Persistencia.Equipo;
import com.app.miguel.prestamodesuelo.Persistencia.Reportes.SelectEquipment.SelectEquipmentFragment;
import com.app.miguel.prestamodesuelo.Persistencia.Viajes;
import com.app.miguel.prestamodesuelo.R;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;

public class ReportsActivity extends AppCompatActivity {

    private Equipo equipo;
    private Viajes viaje;
    private boolean detailOpened = false;
    private String fechaIni, fechaFin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        Fragment fragment = new ReportsFragment();
        String tag = fragment.getClass().getSimpleName();
        FragmentManager manager = getSupportFragmentManager();
        FragmentTransaction ft = manager.beginTransaction();
        ft.replace(R.id.container, fragment, tag);
        ft.commit();
    }

    public Equipo getSelectedEquipo() {
        return equipo;
    }

    public void setSelectedEquipo(Equipo equipo) {
        this.equipo = equipo;
    }

    public Viajes getViaje() {
        return viaje;
    }

    public void setViaje(Viajes viaje) {
        this.viaje = viaje;
    }

    public String getFechaIni() {
        return fechaIni;
    }

    public void setFechaIni(String fechaIni) {
        this.fechaIni = fechaIni;
    }

    public String getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(String fechaFin) {
        this.fechaFin = fechaFin;
    }

    public boolean isDetailOpened() {
        return detailOpened;
    }

    public void setDetailOpened(boolean detailOpened) {
        this.detailOpened = detailOpened;
    }
}
