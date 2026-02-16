package com.app.miguel.prestamodesuelo.Prestamo;


import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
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
import com.app.miguel.prestamodesuelo.*;
import com.app.miguel.prestamodesuelo.Persistencia.Database.DBHelper;
import com.app.miguel.prestamodesuelo.Persistencia.Database.EquipoContract;
import com.app.miguel.prestamodesuelo.Persistencia.Database.EquipoContract.EquipoEntry;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ZonasObraContract;
import com.app.miguel.prestamodesuelo.Persistencia.Equipo;
import com.app.miguel.prestamodesuelo.Persistencia.ZonaObra;
import com.app.miguel.prestamodesuelo.UserSettings.SessionManager;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * A simple {@link Fragment} subclass.
 */
public class PrestamoScanQRFragment extends Fragment implements MessageDialogFragment.MessageDialogListener {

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

    private LinearLayout llCargaBascula;
    private TextView tvArticulo;
    private TextView tvCantidad;
    private TextView tvIDPesaje;
    private TextView tvNroTicket;
    private TextView mTvZonas;
    private ArrayList<ZonaObra> zonasList;
    private ArrayList<String> zonasListName;
    private int checkedItem = -1;
    private DBHelper dbHelper;

    private TextView tvTipoCarga;
    private ArrayList<String> tipoCargaList;
    private Map<String, Integer> tipoCargaMap;

    public PrestamoScanQRFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_prestamo_scan_qr, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        homeActivity = (BaseActivity) getContext();
        dbHelper = new DBHelper(homeActivity);
        SessionManager.getsInstance().setSessionAction("carga");
        initViews();
        setUpZonas();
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
//        String vehicleId = "10000005";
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
                llCargaBascula.setVisibility(View.GONE);
                buttonScan.setVisibility(View.VISIBLE);
                buttonNext.setVisibility(View.VISIBLE);

                // Agregar el tipo de carga guardado en homeActivity
                int tipoCarga = homeActivity.getTipoCarga();
                if (tipoCarga == 1) {
                    tvTipoCarga.setText("Carga");
                    mTvZonas.setText(homeActivity.getZonaPrestamo().getName());
                    mTvZonas.setTextColor(homeActivity.getResources().getColor(R.color.actionbar_opacity));
                } else if (tipoCarga == 3) {
                    tvTipoCarga.setText("Bascula");
                    mTvZonas.setVisibility(View.GONE);
                    llCargaBascula.setVisibility(View.VISIBLE);
                    JSONObject qrData = SessionManager.getsInstance().getQrData();
                    if (qrData != null) {
                        buscarZonaObra(qrData);
                        if ( mTvZonas.getText().length() > 0 ) {
                            mTvZonas.setVisibility(View.VISIBLE);
                        }
                        tvArticulo.setText(qrData.optString("Item"));
                        tvCantidad.setText(qrData.optString("Qty"));
                        tvIDPesaje.setText(qrData.optString("Id_pesaje"));
                        tvNroTicket.setText(qrData.optString("nro_tickect"));
                    }
                } else {
                    tvTipoCarga.setText("Carga"); // Valor por defecto
                }
            } else {
                llTrucInfo.setVisibility(View.GONE);
                buttonNext.setVisibility(View.GONE);
                llCargaBascula.setVisibility(View.GONE);
                mTvZonas.setTextColor(homeActivity.getResources().getColor(R.color.colorPrimaryDark));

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
            if (SessionManager.getsInstance().getZonaObra() != null) {
                mTvZonas.setTextColor(homeActivity.getResources().getColor(R.color.actionbar_opacity));
            }
            llTrucInfo.setVisibility(View.GONE);
            llCargaBascula.setVisibility(View.GONE);
            buttonNext.setVisibility(View.GONE);
        }
    }

    private void buscarZonaObra(JSONObject qrData) {
        String zonaObraId = qrData.optString("Zone");
        for (ZonaObra zona : zonasList) {
            if (zona.getCode().equals(zonaObraId)) {
                mTvZonas.setText(zona.getName());
                homeActivity.setZonaPrestamo(zona);
                break;
            }
        }
    }

    private void initViews() {
        tipoCargaMap = new HashMap<>();
        tipoCargaMap.put("Carga", 1);
        tipoCargaMap.put("Bascula", 3);

        tipoCargaList = new ArrayList<>();
        tipoCargaList.add("Carga");
        tipoCargaList.add("Bascula");

        llTrucInfo = getView().findViewById(R.id.ll_truck_info);
        llCargaBascula = getView().findViewById(R.id.ll_carga_bascula);
        tvIdentificador = getView().findViewById(R.id.tv_identificador);
        tvProveedor = getView().findViewById(R.id.tv_proveedor);
        tvCapacidad = getView().findViewById(R.id.tv_capacidad);
        tvChofer = getView().findViewById(R.id.tv_chofer);
        tvChapa = getView().findViewById(R.id.tv_chapa);
        tvObservaciones = getView().findViewById(R.id.tv_obs);
        tvUser = getView().findViewById(R.id.tv_logged_user);
        tvDate = getView().findViewById(R.id.tv_date);
        mTvZonas = getView().findViewById(R.id.tv_zona);
        tvArticulo = getView().findViewById(R.id.tv_articulo);
        tvCantidad = getView().findViewById(R.id.tv_cantidad);
        tvIDPesaje = getView().findViewById(R.id.tv_id_pesaje);
        tvNroTicket = getView().findViewById(R.id.tv_nro_ticket);

        buttonScan = getView().findViewById(R.id.btn_scan);
        buttonNext = getView().findViewById(R.id.btn_next);
        buttonBack = getView().findViewById(R.id.back_button);

        tvUser.setText(SessionManager.getsInstance().getLoggedUser().getUser());
        tvDate.setText(homeActivity.getDate());

        tvTipoCarga = getView().findViewById(R.id.tv_tipo_carga);
        tvTipoCarga.setText("Carga");
        tvTipoCarga.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (homeActivity.getEquipo() == null) {
                    // Mostrar el diálogo de selección
                    AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                    builder.setTitle("Seleccionar tipo de carga");
                    builder.setItems(tipoCargaList.toArray(new String[0]), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            // Obtener el valor seleccionado
                            String seleccionado = tipoCargaList.get(which);
                            // Actualizar el texto del TextView
                            tvTipoCarga.setText(seleccionado);
                            // Obtener el valor numérico correspondiente
                            int valor = tipoCargaMap.get(seleccionado);
                            homeActivity.setTipoCarga(valor);
                            if (valor == 3) {
                                buttonScan.setVisibility(View.VISIBLE);
                                mTvZonas.setVisibility(View.GONE);
                            } else {
                                buttonScan.setVisibility(View.GONE);
                                mTvZonas.setVisibility(View.VISIBLE);
                            }
                        }
                    });
                    builder.show();
                }
            }
        });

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
                Fragment fragment = new TakePhotoFragment();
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
        intent.putExtra("tipoCarga", homeActivity.getTipoCarga());
        startActivity(intent);
    }

    private Equipo findEquipment(String vehicleId) {
        Equipo equipo = null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = {EquipoEntry._ID, EquipoEntry.CODE, EquipoEntry.NAME, EquipoEntry.PROVEEDOR, EquipoEntry.PROVEEDORNOMBRE, EquipoEntry.CHOFER, EquipoEntry.CAPACIDAD, EquipoEntry.CHAPA};
        String where = EquipoEntry.CODE + " = ?";
        String[] whereArgs = {vehicleId};

        Cursor cursorEquipo = db.query(EquipoEntry.TABLE_NAME, projection, where, whereArgs, null, null, null);
        cursorEquipo.moveToFirst();
        if (cursorEquipo.getCount() > 0) {
            cursorEquipo.moveToFirst();
            String code = cursorEquipo.getString(cursorEquipo.getColumnIndex(EquipoEntry.CODE));
            String nombreEquipo = cursorEquipo.getString(cursorEquipo.getColumnIndex(EquipoEntry.NAME));
            String proveedor = cursorEquipo.getString(cursorEquipo.getColumnIndex(EquipoEntry.PROVEEDORNOMBRE));
            String chofer = cursorEquipo.getString(cursorEquipo.getColumnIndex(EquipoEntry.CHOFER));
            Double capacidad = cursorEquipo.getDouble(cursorEquipo.getColumnIndex(EquipoEntry.CAPACIDAD));
            String chapa = cursorEquipo.getString(cursorEquipo.getColumnIndex(EquipoEntry.CHAPA));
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

    private void setUpZonas() {
        try {
            String query = "select * from " + ZonasObraContract.ZonaObraEntry.TABLE_NAME;
            JSONArray jsonArray = Utils.getRegistroTablas(getContext(), query, null);
            zonasList = new ArrayList<>();
            zonasListName = new ArrayList<>();
            if (jsonArray != null) {
                if (jsonArray.length() > 0) {
                    for (int index = 0; index < jsonArray.length(); index++) {
                        JSONObject obj = jsonArray.getJSONObject(index);
                        ZonaObra zonaObra = new ZonaObra(obj.getString(ZonasObraContract.ZonaObraEntry.OWNER),
                                obj.getInt(ZonasObraContract.ZonaObraEntry.DISTANCE_TO_ROUTE),
                                obj.getString(ZonasObraContract.ZonaObraEntry.CODE),
                                obj.getInt(ZonasObraContract.ZonaObraEntry.ROUTE_PROGRESIVE_EXIT),
                                obj.getString(ZonasObraContract.ZonaObraEntry.NAME));
                        zonasList.add(zonaObra);
                        zonasListName.add(zonaObra.getName());
                    }
                }
            }
            mTvZonas.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (SessionManager.getsInstance().getZonaObra() == null && homeActivity.getEquipo() == null) {
                        ArrayAdapter arrayAdapter = new ArrayAdapter<String>(
                                getContext(),
                                android.R.layout.simple_list_item_single_choice,
                                zonasListName);
                        try {
                            AlertDialog.Builder alertBuilder = new AlertDialog.Builder(getContext());
                            alertBuilder.setSingleChoiceItems(arrayAdapter, checkedItem, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int item) {
                                    mTvZonas.setText(zonasList.get(item).getName());
                                    checkedItem = item;
                                    SharedPreferences sharedPreferences = getContext().getSharedPreferences(getString(R.string.preference_file_key_config_data), Context.MODE_PRIVATE);
                                    SharedPreferences.Editor editor = sharedPreferences.edit();
                                    editor.putString("selectedZone", zonasList.get(item).getCode());
                                    editor.commit();
                                    homeActivity.setZonaPrestamo(zonasList.get(item));
                                    dialogInterface.dismiss();
                                }
                            });
                            alertBuilder.setTitle("Zona de Acarreo");
                            alertBuilder.setOnDismissListener(new DialogInterface.OnDismissListener() {
                                @Override
                                public void onDismiss(DialogInterface dialog) {
                                    if (checkedItem != -1) {
                                        buttonScan.setVisibility(View.VISIBLE);
                                    } else {
                                        buttonScan.setVisibility(View.GONE);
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
        } catch (Exception e) {
            e.printStackTrace();
        }
        ZonaObra zonaObra = SessionManager.getsInstance().getZonaObra();
        if (zonaObra != null && homeActivity.getTipoCarga() == 3) {
            mTvZonas.setText(zonaObra.getName());
            buttonScan.setVisibility(View.VISIBLE);
            homeActivity.setZonaPrestamo(zonaObra);
        } else mTvZonas.setText("Seleccionar Zona");
    }
}
