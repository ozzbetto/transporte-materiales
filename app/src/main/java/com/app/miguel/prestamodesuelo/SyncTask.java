package com.app.miguel.prestamodesuelo;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.util.Log;
import android.view.View;
import android.webkit.URLUtil;
import com.app.miguel.prestamodesuelo.Persistencia.*;
import com.app.miguel.prestamodesuelo.Persistencia.Database.*;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ViajesContract.ViajeEntry;
import com.app.miguel.prestamodesuelo.UserSettings.SyncDataDTO;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import okhttp3.OkHttpClient;
import org.apache.commons.lang3.StringEscapeUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.net.InetAddress;
import java.net.URL;
import java.net.URLEncoder;
import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class SyncTask extends AsyncTask {

    private Context context;
    private DBHelper dbHelper;
    private SQLiteDatabase database;
    private SyncroApi syncroApi;
    private Retrofit mRestAdapter;
    private final String TAG = "SyncAcarreo";
    private String caller;
    private int cantSync = 0;
    private String url;

    public SyncTask(Context context, String caller) {
        this.context = context;
        this.caller = caller;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        Log.i(TAG, "[Sync task PreExecute]");
    }

    @Override
    protected Object doInBackground(Object[] objects) {
        syncData();
        return null;
    }

    @Override
    protected void onPostExecute(Object o) {
        super.onPostExecute(o);
    }

    private void syncData() {
//        System.out.println("Ejecutando Sync Data");
        if (isInternetAvailable()) {
            url = getBaseURL();
            if (url != null) {

                UnSafeHttpClient unSafeHttpClient = new UnSafeHttpClient();
                OkHttpClient okHttpClient = unSafeHttpClient.getUnsafeOkHttpClient();
                try{
                    mRestAdapter = new Retrofit.Builder()
                            .baseUrl(url)
                            .addConverterFactory(GsonConverterFactory.create())
                            .client(okHttpClient)
                            .build();
                    syncroApi = mRestAdapter.create(SyncroApi.class);
                }catch(IllegalArgumentException i){
                    final String backMessage = "Host o Puerto Incorrecto, favor verificar";
                    return;
                }


                Log.i(TAG, "[Sync task executed]");
                dbHelper = new DBHelper(context);
                Gson gson = new Gson();
                SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.preference_file_key_config_data), Context.MODE_PRIVATE);
                String stringList = sharedPreferences.getString("syncPreferences", null);
                String centro = sharedPreferences.getString("centro", null);
                SyncDataDTO syncDataDTO = gson.fromJson(stringList, SyncDataDTO.class);
                JsonObject body = new JsonObject();
                body.addProperty("centro", centro);

                boolean syncUsuarios = false, syncZonas = false, syncEquipos = false, syncItemObra = false, syncViajes = false;
                for (int index = 0; index < syncDataDTO.getSyncDataList().size(); index++) {
                    if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(context.getResources().getString(R.string.sync_item_usuarios))) {
                        if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                            syncUsuarios = false;
                        }
                    } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(context.getResources().getString(R.string.sync_item_zonas))) {
                        if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                            syncZonas = true;
                        }
                    } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(context.getResources().getString(R.string.sync_item_equipos))) {
                        if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                            syncEquipos = true;
                        }
                    } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(context.getResources().getString(R.string.sync_item_item_obra))) {
                        if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                            syncItemObra = true;
                        }
                    } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(context.getResources().getString(R.string.sync_item_viajes))) {
                        if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
//                            System.out.println("SYNC DATA DTO");
                            syncViajes = true;
                        }
                    }
                }

                if (syncUsuarios) {
                    Log.i(TAG, "[Sync Usuarios]");
                    Call<JsonElement> usersRequest = syncroApi.getUsers( body );
                    usersRequest.enqueue(new Callback<JsonElement>() {
                        @Override
                        public void onResponse(Call<JsonElement> call, Response<JsonElement> response) {
                            Gson gson = new Gson();
                            try {
//                                JSONArray jsonArray = new JSONArray(gson.toJson(response.body()));
                                JsonArray jsonArray = response.body().getAsJsonObject().getAsJsonArray("resp");
                                database = dbHelper.getWritableDatabase();
                                if (jsonArray.size() > 0)
                                    Utils.vaciarTabla(context, UsuariosContract.UsuarioEntry.TABLE_NAME);
                                for (int j = 0; j < jsonArray.size(); j++) {
                                    JsonElement jsonObject = jsonArray.get(j);
                                    if (jsonObject != null && jsonObject.toString().length() > 0) {
                                        User user = gson.fromJson(jsonObject.toString(), User.class);
                                        ContentValues valuesUsu = new ContentValues();
                                        valuesUsu.put(UsuariosContract.UsuarioEntry.NOMBRE, user.getName());
                                        valuesUsu.put(UsuariosContract.UsuarioEntry.CARGA, user.getCargaInt());
                                        valuesUsu.put(UsuariosContract.UsuarioEntry.DESCARGA, user.getDescargaInt());
                                        valuesUsu.put(UsuariosContract.UsuarioEntry.USER, user.getUser());
                                        valuesUsu.put(UsuariosContract.UsuarioEntry.PASSWORD, user.getPassword());
                                        long rowID = database.insert(UsuariosContract.UsuarioEntry.TABLE_NAME, null, valuesUsu);
                                    }
                                }
                                //Cuenta admin
                                ContentValues valuesAdmin = new ContentValues();
                                valuesAdmin.put(UsuariosContract.UsuarioEntry.NOMBRE, "admin");
                                valuesAdmin.put(UsuariosContract.UsuarioEntry.CARGA, 1);
                                valuesAdmin.put(UsuariosContract.UsuarioEntry.DESCARGA, 1);
                                valuesAdmin.put(UsuariosContract.UsuarioEntry.USER, "admin");
                                valuesAdmin.put(UsuariosContract.UsuarioEntry.PASSWORD, Utils.md5Hash("admin"));
                                long rowID = database.insert(UsuariosContract.UsuarioEntry.TABLE_NAME, null, valuesAdmin);
                                Log.i(TAG, "[Usuarios: Sincronizacion terminada]");
                                database.close();
                                contSincronizacion();
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.e(TAG, "[Usuarios: Error] \n" + e.getMessage());
                                contSincronizacion();
                            }
                        }

                        @Override
                        public void onFailure(Call<JsonElement> call, Throwable t) {
                            t.getMessage();
                            Log.e(TAG, "[Usuarios: Failure] \n" + t.getMessage());
                            contSincronizacion();
                        }
                    });
                } else {
                    contSincronizacion();
                }
                if (syncZonas) {
                    Log.i(TAG, "[Sync Zonas]");
                    Call<JsonElement> zonasRequest = syncroApi.getZones( body );
                    zonasRequest.enqueue(new Callback<JsonElement>() {
                        @Override
                        public void onResponse(Call<JsonElement> call, Response<JsonElement> response) {
                            Gson gson = new Gson();
                            try {
//                                JSONArray jsonArray = new JSONArray(gson.toJson(response.body()));
                                JsonArray jsonArray = response.body().getAsJsonObject().getAsJsonArray("resp");
                                database = dbHelper.getWritableDatabase();
                                if (jsonArray.size() > 0)
                                    Utils.vaciarTabla(context, ZonasObraContract.ZonaObraEntry.TABLE_NAME);
                                for (int j = 0; j < jsonArray.size(); j++) {
                                    JsonElement jsonObject = jsonArray.get(j);
                                    ZonaObra zonaObra = gson.fromJson(jsonObject.toString(), ZonaObra.class);
                                    ContentValues values = new ContentValues();
                                    values.put(ZonasObraContract.ZonaObraEntry.OWNER, zonaObra.getOwner());
                                    values.put(ZonasObraContract.ZonaObraEntry.DISTANCE_TO_ROUTE, zonaObra.getDistanceToRoute());
                                    values.put(ZonasObraContract.ZonaObraEntry.CODE, zonaObra.getCode());
                                    values.put(ZonasObraContract.ZonaObraEntry.ROUTE_PROGRESIVE_EXIT, zonaObra.getRouteProgresiveExit());
                                    values.put(ZonasObraContract.ZonaObraEntry.NAME, zonaObra.getName());
                                    long rowID = database.insert(ZonasObraContract.ZonaObraEntry.TABLE_NAME, null, values);
                                }
                                Log.i(TAG, "[ZonaObra: Sincronizacion terminada]");
                                database.close();
                                contSincronizacion();
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.e(TAG, "[ZonaObra: Error] \n" + e.getMessage());
                                contSincronizacion();
                            }
                        }

                        @Override
                        public void onFailure(Call<JsonElement> call, Throwable t) {
                            t.getMessage();
                            Log.e(TAG, "[ZonaObra: Failure] \n" + t.getMessage());
                            contSincronizacion();
                        }
                    });
                } else {
                    contSincronizacion();
                }
                if (syncEquipos) {
                    Log.i(TAG, "[Sync Equipos]");
                    Call<JsonElement> equiposRequest = syncroApi.getEquipment(body);
                    equiposRequest.enqueue(new Callback<JsonElement>() {
                        @Override
                        public void onResponse(Call<JsonElement> call, Response<JsonElement> response) {
                            Gson gson = new Gson();
                            SQLiteDatabase database = null;

                            try {
                                if (response.body() != null) {
                                    JsonArray jsonArray = response.body().getAsJsonObject().getAsJsonArray("resp");
                                    database = dbHelper.getWritableDatabase();
                                    if (jsonArray.size() > 0) {
                                        Utils.vaciarTabla(context, EquipoContract.EquipoEntry.TABLE_NAME);
                                    }

                                    for (int j = 0; j < jsonArray.size(); j++) {
                                        JsonElement jsonObject = jsonArray.get(j);
                                        Equipo equipo = gson.fromJson(jsonObject.toString(), Equipo.class);
                                        ContentValues values = new ContentValues();
                                        values.put(EquipoContract.EquipoEntry.CODE, equipo.getId());
                                        values.put(EquipoContract.EquipoEntry.NAME, equipo.getName());
                                        values.put(EquipoContract.EquipoEntry.PROVEEDOR, equipo.getProveedor());
                                        values.put(EquipoContract.EquipoEntry.PROVEEDORNOMBRE, equipo.getProveedorNombre());
                                        values.put(EquipoContract.EquipoEntry.CHOFER, equipo.getChofer());
                                        values.put(EquipoContract.EquipoEntry.CAPACIDAD, equipo.getCapacidad());
                                        // Verificación del campo chapa y asignación de valor por defecto
                                        String chapa = equipo.getChapa();
                                        if (chapa == null || chapa.isEmpty()) {
                                            chapa = "SIN_CHAPA";  // Asigna aquí el valor por defecto
                                        }
                                        values.put(EquipoContract.EquipoEntry.CHAPA, chapa);
                                        // values.put(EquipoContract.EquipoEntry.CHAPA, equipo.getChapa());
                                        long rowID = database.insert(EquipoContract.EquipoEntry.TABLE_NAME, null, values);
                                    }
                                    Log.i(TAG, "[Equipos: Sincronizacion terminada]");
                                } else {
                                    Log.e(TAG, "[Equipos: Error] Response body is null");
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.e(TAG, "[Equipos: Error] " + e.getMessage());
                            } finally {
                                if (database != null && database.isOpen()) {
                                    database.close();
                                }
                                contSincronizacion();
                            }
                        }

                        @Override
                        public void onFailure(Call<JsonElement> call, Throwable t) {
                            Log.e(TAG, "[Equipos: Failure] " + t.getMessage());
                            contSincronizacion();
                        }
                    });
                } else {
                    contSincronizacion();
                }

                if (syncItemObra) {
                    Log.i(TAG, "[Sync ItemObra]");
                    Call<JsonElement> itemObraRequest = syncroApi.getItemObra(body);
                    itemObraRequest.enqueue(new Callback<JsonElement>() {
                        @Override
                        public void onResponse(Call<JsonElement> call, Response<JsonElement> response) {
                            Gson gson = new Gson();
                            SQLiteDatabase database = null;

                            try {
                                if (response.body() != null) {
                                    JsonArray jsonArray = response.body().getAsJsonObject().getAsJsonArray("resp");
                                    database = dbHelper.getWritableDatabase();
                                    if (jsonArray.size() > 0) {
                                        Utils.vaciarTabla(context, ItemObraContract.ItemObraEntry.TABLE_NAME);
                                    }

                                    for (int j = 0; j < jsonArray.size(); j++) {
                                        JsonElement jsonObject = jsonArray.get(j);
                                        ItemObra itemObra = gson.fromJson(jsonObject.toString(), ItemObra.class);
                                        ContentValues values = new ContentValues();
                                        values.put(ItemObraContract.ItemObraEntry.CODE, itemObra.getId());
                                        values.put(EquipoContract.EquipoEntry.NAME, itemObra.getNombreItem());
                                        database.insert(ItemObraContract.ItemObraEntry.TABLE_NAME, null, values);
                                    }
                                    Log.i(TAG, "[ItemObra: Sincronizacion terminada]");
                                } else {
                                    Log.e(TAG, "[ItemObra: Error] Response body is null");
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.e(TAG, "[ItemObra: Error] " + e.getMessage());
                            } finally {
                                if (database != null && database.isOpen()) {
                                    database.close();
                                }
                                contSincronizacion();
                            }
                        }

                        @Override
                        public void onFailure(Call<JsonElement> call, Throwable t) {
                            Log.e(TAG, "[ItemObra: Failure] " + t.getMessage());
                            contSincronizacion();
                        }
                    });
                } else {
                    contSincronizacion();
                }


                if (syncViajes) {
                    Log.i(TAG, "[Sync Viajes]");
                    System.out.println("Sync Viajes");
                    ArrayList<Viajes> viajes = getViajes();

                    if (viajes != null) {
                        try {
                            int chunkSize = 5; // Ajusta este tamaño según tus necesidades
                            for (int i = 0; i < viajes.size(); i += chunkSize) {
                                // Obtén un sublista de viajes para enviar en esta iteración
                                List<Viajes> subList = viajes.subList(i, Math.min(viajes.size(), i + chunkSize));

                                Gson gsonBuilder = new GsonBuilder().create();
                                JsonArray movimientosArray = gsonBuilder.toJsonTree(subList).getAsJsonArray();

                                body.add("movimientos", movimientosArray);
                                Call<JsonElement> viajesPost = syncroApi.sendEquipmentMovement(body);
                                System.out.println(viajesPost.request().url());
                                viajesPost.enqueue(new Callback<JsonElement>() {
                                    @Override
                                    public void onResponse(Call<JsonElement> call, Response<JsonElement> response) {
                                        System.out.println("[PRUEBA: on response]");
                                        System.out.println(response.body());
                                        Gson gson = new Gson();
                                        List<String> erroresList = new ArrayList<>();
                                        try {
                                            if (response.body() != null) {
                                                JsonArray jsonArray = response.body().getAsJsonObject().getAsJsonArray("resp");
                                                database = dbHelper.getWritableDatabase();
                                                if (jsonArray.size() > 0) {
                                                    long rowID;
                                                    for (int j = 0; j < jsonArray.size(); j++) {
                                                        JsonElement jsonObject = jsonArray.get(j);
                                                        System.out.println("[PRUEBA: el objecto" + jsonObject.toString());
                                                        EquipmentResponse equipmentResponse = gson.fromJson(jsonObject.toString(), EquipmentResponse.class);
                                                        ContentValues values = new ContentValues();
                                                        if (equipmentResponse.isResultado()) {
                                                            values.put(ViajeEntry.SYNC_ID, equipmentResponse.getMensaje());
                                                        } else {
                                                            erroresList.add(equipmentResponse.getMensaje() + "\nid: " + equipmentResponse.getId());
                                                            values.put(ViajeEntry.ERROR_MESSAGE, equipmentResponse.getMensaje());
                                                        }
                                                        String where = ViajeEntry.VIAJE_ID + " = ?";
                                                        rowID = database.update(ViajeEntry.TABLE_NAME, values, where, new String[]{equipmentResponse.getId()});
                                                    }
                                                    Log.i(TAG, "[Viajes: Sincronizacion terminada]");
                                                    System.out.println("Viajes: Sincronizacion terminada");
                                                    database.close();
                                                    if (!erroresList.isEmpty()) {
                                                        String errorMessage = String.join("\n", erroresList);
                                                        Log.e(TAG, "[Viajes: Error] \n" + errorMessage);
                                                        System.out.println("[Viajes: Error 1] \n" + errorMessage);
                                                    }
                                                    contSincronizacion();
                                                } else {
                                                    System.out.println("no hay nada");
                                                    contSincronizacion();
                                                }
                                            }
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                            Log.e(TAG, "[Viajes: Error] \n" + e.getMessage());
                                            System.out.println("[Viajes: Error 2] \n" + e.getMessage());
                                            contSincronizacion();
                                        }
                                    }

                                    @Override
                                    public void onFailure(Call<JsonElement> call, Throwable t) {
                                        Log.e(TAG, "[Viajes: Failure] \n" + t.getMessage());
                                        System.out.println("[Viajes: Failure] \n" + t.getMessage());
                                        contSincronizacion();
                                    }
                                });
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            System.out.println("[Viajes: printStackTrace] \n" + e.getMessage());
                        }
                    } else {
                        Log.i(TAG, "[Viajes: No existen viajes para sincronizar]");
                    }
                } else {
                    contSincronizacion();
                }
            } else {
                endSync();
                Log.e(TAG, "syncData: FAILED. ¡No existe un Host configurado!");
            }
        } else {
            endSync();
            Log.e(TAG, "syncData: FAILED. ¡No hay conexión a internet!");
        }
    }

    private ArrayList<Viajes> getViajes() {
        System.out.println("Recuperando");
        ArrayList<Viajes> viajesArrayList = new ArrayList<>();
        SQLiteDatabase database = null;
        Cursor cursor = null;

        try {
            String query = "SELECT * FROM " + ViajeEntry.TABLE_NAME + " WHERE " + ViajeEntry.SYNC_ID + " IS NULL OR " + ViajeEntry.SYNC_ID + " = ? LIMIT 200";
            String[] whereArgs = new String[]{""};

            database = dbHelper.getReadableDatabase();
            cursor = database.rawQuery(query, whereArgs);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String userID = cursor.getString(cursor.getColumnIndex(ViajeEntry.USER_ID));
                    if ("admin".equals(userID)) {
                        userID = "mferreira";
                    }

                    Viajes viaje = new Viajes(
                            cursor.getString(cursor.getColumnIndex(ViajeEntry.VIAJE_ID)),
                            cursor.getString(cursor.getColumnIndex(ViajeEntry.DEVICE_ID)),
                            cursor.getString(cursor.getColumnIndex(ViajeEntry.TRANS_DATE)),
                            cursor.getString(cursor.getColumnIndex(ViajeEntry.TRANS_TIME)),
                            "",
                            cursor.getInt(cursor.getColumnIndex(ViajeEntry.TIPO_VIAJE)),
                            userID,
                            cursor.getString(cursor.getColumnIndex(ViajeEntry.EQUIPMENT_ID)),
                            cursor.getString(cursor.getColumnIndex(ViajeEntry.EQUIPMENT_NAME)),
                            cursor.getString(cursor.getColumnIndex(ViajeEntry.ZONE_ID)),
                            cursor.getString(cursor.getColumnIndex(ViajeEntry.ZONE_NAME)),
                            cursor.getFloat(cursor.getColumnIndex(ViajeEntry.LATITUDE)),
                            cursor.getFloat(cursor.getColumnIndex(ViajeEntry.LONGITUDE)),
                            "",
                            0f,
                            cursor.getString(cursor.getColumnIndex(ViajeEntry.ITEM_OBRA_ID))
                    );

                    viaje.setArticulo(cursor.getString(cursor.getColumnIndex(ViajeEntry.ARTICULO)));
                    viaje.setCantidad(cursor.getFloat(cursor.getColumnIndex(ViajeEntry.CANTIDAD)));
                    viaje.setIdPesaje(cursor.getString(cursor.getColumnIndex(ViajeEntry.ID_PESAJE)));
                    viaje.setNroTicket(cursor.getString(cursor.getColumnIndex(ViajeEntry.NRO_TICKET)));

                    String photoPath = cursor.getString(cursor.getColumnIndex(ViajeEntry.PHOTO));
                    if (photoPath != null && !photoPath.isEmpty()) {
                        viaje.setPhoto(Utils.imageToBase64(photoPath));
                        viaje.setRotacion_foto(cursor.getInt(cursor.getColumnIndex(ViajeEntry.ROTACION_PHOTO)));
                    }

                    if (cursor.getInt(cursor.getColumnIndex(ViajeEntry.TIPO_VIAJE)) == 2) {
                        viaje.setProgresiva(cursor.getFloat(cursor.getColumnIndex(ViajeEntry.PROGRESIVA)));
                        viaje.setComentario(cursor.getString(cursor.getColumnIndex(ViajeEntry.COMMENT)));
                        viaje.setReceptionType(cursor.getInt(cursor.getColumnIndex(ViajeEntry.TIPO_RECEPCION)));
                        if (viaje.getReceptionType() == 2 && viaje.getReceptionType() != 1) {
                            viaje.setProgresivaCarga(cursor.getFloat(cursor.getColumnIndex(ViajeEntry.PROGRESIVA_CARGA)));
                        }
                    }

                    viajesArrayList.add(viaje);
                } while (cursor.moveToNext());
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (database != null) {
                database.close();
            }
        }

        return viajesArrayList;
    }


    private String getBaseURL() {
        SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.preference_file_key_config_data), Context.MODE_PRIVATE);
        String host = sharedPreferences.getString("host", null);
        String port = sharedPreferences.getString("port", null);
        if (host != null && port != null) {
            String url = host.concat(":").concat(port).concat("/api/web/mobile/");
            if (!URLUtil.isValidUrl(url)) {
                url = "http://".concat(url);
            }
            return url;
        }
        return null;
    }

    private void contSincronizacion() {
        this.cantSync++;
//        if (this.cantSync == 5) {
//            if (caller != null) {
//                if (caller.equals("home")) {
//                    HomeActivity homeActivity = (HomeActivity) context;
//                    homeActivity.setCourtainVisibility(View.GONE);
//                } else if (caller.equals("login")) {
//                    LoginActivity loginActivity = (LoginActivity) context;
//                    loginActivity.setCourtainVisibility(View.GONE);
//                }
//            }
//        }
    }

    private void endSync() {
//        if (caller != null) {
//            if (caller.equals("home")) {
//
//                final HomeActivity homeActivity = (HomeActivity) context;
//                homeActivity.runOnUiThread(new Runnable() {
//                    @Override
//                    public void run() {
//                        homeActivity.setCourtainVisibility(View.GONE);
//                    }
//                });
//            } else if (caller.equals("login")) {
//                LoginActivity loginActivity = (LoginActivity) context;
//                loginActivity.setCourtainVisibility(View.GONE);
//            }
//        }
    }

    public boolean isInternetAvailable() {
        try {
            InetAddress ipAddr = InetAddress.getByName("google.com");
            //You can replace it with your name
            return !ipAddr.equals("");

        } catch (Exception e) {
            return false;
        }
    }
}
