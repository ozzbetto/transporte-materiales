package com.app.miguel.prestamodesuelo.Recepcion;


import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.DialogFragment;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.content.ContextCompat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.app.miguel.prestamodesuelo.BaseActivity;
import com.app.miguel.prestamodesuelo.MessageDialogFragment;
import com.app.miguel.prestamodesuelo.Persistencia.Database.DBHelper;
import com.app.miguel.prestamodesuelo.Persistencia.Database.EquipoContract;
import com.app.miguel.prestamodesuelo.Persistencia.Equipo;
import com.app.miguel.prestamodesuelo.QRScannerActivity;
import com.app.miguel.prestamodesuelo.R;
import com.app.miguel.prestamodesuelo.UserSettings.SessionManager;

import java.util.ArrayList;

/**
 * A simple {@link Fragment} subclass.
 */
public class RecepcionScanQRFragment extends Fragment implements MessageDialogFragment.MessageDialogListener {

    private Button buttonScan;
    private Button buttonNext;
    private TextView buttonBack;
    private BaseActivity homeActivity;
    private final int SCAN_QR_PERMISSION_REQUEST_CODE = 3;
    private LinearLayout llTrucInfo;
    private TextView tvIdentificador;
    private TextView tvProveedor;
    private TextView tvChofer;
    private TextView tvCapacidad;
    private TextView tvChapa;
    private TextView tvObservaciones;
    private TextView tvUser;
    private TextView tvDate;

    private TextView tvTipoRecepcion;
    private ArrayList<String> tipoRecepcionList;
    private int checkedItem = -1;

    private DBHelper dbHelper;


    public RecepcionScanQRFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_recepcion_scan_qr, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SessionManager.getsInstance().clearPhoto();
        homeActivity = (BaseActivity) getContext();
        dbHelper = new DBHelper(homeActivity);
        SessionManager.getsInstance().setSessionAction("recepcion");
        initViews();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        for (int index = 0; index < permissions.length; index++) {
            String value = permissions[index];
            if (value.equals(Manifest.permission.CAMERA) && grantResults[index] == PackageManager.PERMISSION_GRANTED) {
                openScanner();
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        String vehicleId = SessionManager.getsInstance().getVehicleId();
        if (homeActivity.getTipoRecepcion() != -1){
            if (homeActivity.getTipoRecepcion() == 3){
                checkedItem = 2;
                tvTipoRecepcion.setText("Bascula");
            } else if (homeActivity.getTipoRecepcion() == 2){
                checkedItem = 1;
                tvTipoRecepcion.setText("De Pista");
            } else {
                checkedItem = 0;
                tvTipoRecepcion.setText("De Préstamo");
            }
            tvTipoRecepcion.setTextColor(homeActivity.getResources().getColor(R.color.actionbar_opacity));
        } else {
            tvTipoRecepcion.setText("Seleccionar Tipo");
            tvTipoRecepcion.setTextColor(homeActivity.getResources().getColor(R.color.colorPrimaryDark));
        }
//        String vehicleId = "10000710";
        if (vehicleId != null) {
            Equipo equipo = findEquipment(vehicleId);
            if (equipo != null) {
                homeActivity.setEquipo(equipo);
                tvIdentificador.setText(equipo.getId());
                tvProveedor.setText(equipo.getProveedorNombre());
                tvCapacidad.setText(equipo.getCapacidad().toString());
                tvChofer.setText(equipo.getChofer());
                tvChapa.setText(equipo.getChapa());
                tvObservaciones.setText(equipo.getName());

                llTrucInfo.setVisibility(View.VISIBLE);
                if (checkedItem != -1){
                    buttonScan.setVisibility(View.VISIBLE);
                } else {
                    buttonScan.setVisibility(View.GONE);
                }

                buttonNext.setVisibility(View.VISIBLE);
            } else {
                llTrucInfo.setVisibility(View.GONE);
                buttonNext.setVisibility(View.GONE);

                showMessageDialog("Error", "¡No existe ningun vehiculo con esa identificación!");
                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        closeDialog("Error");
                    }
                }, 2000);
            }
        } else {
            llTrucInfo.setVisibility(View.GONE);

            buttonNext.setVisibility(View.GONE);
        }
    }

    private void initViews() {
        tipoRecepcionList = new ArrayList<>();
        tipoRecepcionList.add("De Préstamo");
        tipoRecepcionList.add("De Pista");
        tipoRecepcionList.add("Bascula");

        llTrucInfo = getView().findViewById(R.id.ll_truck_info);
        tvIdentificador = getView().findViewById(R.id.tv_identificador);
        tvProveedor = getView().findViewById(R.id.tv_proveedor);
        tvCapacidad = getView().findViewById(R.id.tv_capacidad);
        tvChofer = getView().findViewById(R.id.tv_chofer);
        tvChapa = getView().findViewById(R.id.tv_chapa);
        tvObservaciones = getView().findViewById(R.id.tv_obs);
        tvUser = getView().findViewById(R.id.tv_logged_user);
        tvDate = getView().findViewById(R.id.tv_date);

        tvUser.setText(SessionManager.getsInstance().getLoggedUser().getUser());
        tvDate.setText(homeActivity.getDate());

        tvTipoRecepcion = getView().findViewById(R.id.tv_tipo_recepcion);
        tvTipoRecepcion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (homeActivity.getEquipo() == null) {
                    ArrayAdapter arrayAdapter = new ArrayAdapter<String>(
                            getContext(),
                            android.R.layout.simple_list_item_single_choice,
                            tipoRecepcionList);
                    try {
                        AlertDialog.Builder alertBuilder = new AlertDialog.Builder(getContext());
                        alertBuilder.setSingleChoiceItems(arrayAdapter, checkedItem, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int item) {
                                tvTipoRecepcion.setText(tipoRecepcionList.get(item));
                                checkedItem = item;
                                dialogInterface.dismiss();
                            }
                        });
                        alertBuilder.setTitle("Tipo de Recepción");
                        alertBuilder.setOnDismissListener(new DialogInterface.OnDismissListener() {
                            @Override
                            public void onDismiss(DialogInterface dialog) {
                                if ((checkedItem != -1)) {
                                    buttonScan.setVisibility(View.VISIBLE);
                                    switch (checkedItem) {
                                        case 0:
                                            homeActivity.setTipoRecepcion(1);
                                            break;
                                        case 1:
                                            homeActivity.setTipoRecepcion(2);
                                            break;
                                        case 2:
                                            homeActivity.setTipoRecepcion(3);
                                            break;
                                    }
                                } else {
                                    buttonScan.setVisibility(View.GONE);
                                    homeActivity.setTipoRecepcion(-1);
                                }

                            }
                        });
                        AlertDialog alertDialog = alertBuilder.create();
                        alertDialog.show();
                    } catch (Exception e) {
                        Log.e("Alert Builder", e.getMessage());
                    }
                }
            }
        });

        buttonScan = getView().findViewById(R.id.btn_scan);
        buttonNext = getView().findViewById(R.id.btn_next);
        buttonBack = getView().findViewById(R.id.back_button);

        buttonScan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int permissionCheck = ContextCompat.checkSelfPermission(homeActivity, Manifest.permission.CAMERA);
                if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                    openScanner();
                } else {
                    requestPermissions(new String[]{Manifest.permission.CAMERA}, SCAN_QR_PERMISSION_REQUEST_CODE);
                }
            }
        });

        buttonNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Fragment fragment = new RecepcionProgresivaFragment();
                String tag = fragment.getClass().getSimpleName();
                FragmentManager manager = homeActivity.getSupportFragmentManager();
                FragmentTransaction ft = manager.beginTransaction();
                ft.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.slide_in_left, R.anim.slide_out_right);
                ft.replace(R.id.container, fragment, tag);
                ft.addToBackStack(null);
                ft.commit();
            }
        });

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homeActivity.finish();
            }
        });
    }

    private void openScanner() {
        Intent intent = new Intent(homeActivity, QRScannerActivity.class);
        startActivity(intent);
    }

    private Equipo findEquipment(String vehicleId) {
        Equipo equipo = null;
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

    public void showMessageDialog(String title, String message) {
        DialogFragment fragment = MessageDialogFragment.newInstance(title, message, this);
        fragment.show(homeActivity.getSupportFragmentManager(), title);
    }

    public void closeDialog(String dialogName) {
        FragmentManager fragmentManager = homeActivity.getSupportFragmentManager();
        DialogFragment fragment = (DialogFragment) fragmentManager.findFragmentByTag(dialogName);
        if (fragment != null) {
            fragment.dismiss();
        }
    }

    @Override
    public void onDialogPositiveClick(DialogFragment dialog) {
        dialog.dismiss();
    }
}
