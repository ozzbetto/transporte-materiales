package com.app.miguel.prestamodesuelo;

import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Vibrator;
import android.support.annotation.Nullable;
import android.support.design.widget.Snackbar;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.StaggeredGridLayoutManager;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.webkit.URLUtil;
import android.widget.*;
import com.app.miguel.prestamodesuelo.Menu.MenuItem;
import com.app.miguel.prestamodesuelo.Menu.MenuRecyclerAdapter;
import com.app.miguel.prestamodesuelo.Persistencia.*;
import com.app.miguel.prestamodesuelo.Persistencia.Database.*;
import com.app.miguel.prestamodesuelo.Persistencia.Database.EquipoContract.EquipoEntry;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ItemObraContract.ItemObraEntry;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ViajesContract.ViajeEntry;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ZonasObraContract.ZonaObraEntry;
import com.app.miguel.prestamodesuelo.UserSettings.SessionManager;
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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ArrayList menuArrayList;
    private MenuRecyclerAdapter menuRecyclerAdapter;
    boolean doubleBackToExitPressedOnce = false;

    private final String syncPref = "syncPreferences";
    private final String TAG = "SyncAcarreoHome";
    private SyncDataDTO syncDataDTO;
    private TextView buttonSync;
    private Button buttonSaveSync;
    private View syncListView;
    private ImageView imageView;
    private CheckBox checkBoxUsuarios;
    private CheckBox checkBoxZonas;
    private CheckBox checkBoxEquipos;
    private CheckBox checkBoxItemObra;
    private CheckBox checkBoxViajes;
    private Resources mResources;
    private RelativeLayout rlCurtain;

    private DBHelper dbHelper;
    private SQLiteDatabase database;

    private Retrofit mRestAdapter;
    private SyncroApi syncroApi;
    private ProgressDialog mProgressDialog;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        dbHelper = new DBHelper(this);
        initViews();
        setupMenu();
        TextView tvUsuario = findViewById(R.id.tv_logged_user);
        tvUsuario.setText("Usuario: " + SessionManager.getsInstance().getLoggedUser().getName());
        checkSyncConfig();

        if (getBaseURL() != null) {
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(1, TimeUnit.MINUTES)
                    .readTimeout(40, TimeUnit.MINUTES)
                    .writeTimeout(40, TimeUnit.MINUTES)
                    .build();

            mRestAdapter = new Retrofit.Builder()
                    .baseUrl(getBaseURL())
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(okHttpClient)
                    .build();
            syncroApi = mRestAdapter.create(SyncroApi.class);
        } else {
            final String backMessage = "Para sincronizar debe configurar el host y el puerto";
            showSnackbar(backMessage, "warning");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupMenu();
        syncNewThread(false);
    }

    private String getBaseURL() {
        SharedPreferences sharedPreferences = getApplicationContext().getSharedPreferences(getString(R.string.preference_file_key_config_data), Context.MODE_PRIVATE);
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

    private void initViews() {

        mResources = getApplicationContext().getResources();

        rlCurtain = findViewById(R.id.rl_curtain);

        syncListView = findViewById(R.id.login_sync);
        buttonSync = findViewById(R.id.tv_sync);
        buttonSaveSync = findViewById(R.id.btn_save_sync);
        checkBoxUsuarios = findViewById(R.id.cbx_users);
        checkBoxZonas = findViewById(R.id.cbx_zonas);
        checkBoxEquipos = findViewById(R.id.cbx_equipos);
        checkBoxItemObra = findViewById(R.id.cbx_items_obra);
        checkBoxViajes = findViewById(R.id.cbx_viajes);
        imageView = findViewById(R.id.image_rotate);

        rlCurtain.setTag(rlCurtain.getVisibility());
        rlCurtain.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                int newVis = rlCurtain.getVisibility();
                if ((int) rlCurtain.getTag() != newVis) {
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
                    rlCurtain.setTag(rlCurtain.getVisibility());
                }
            }
        });

        final Vibrator vibe = (Vibrator) HomeActivity.this.getSystemService(Context.VIBRATOR_SERVICE);

        buttonSync.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (syncListView.getVisibility() != View.GONE) {
                    syncListView.setVisibility(View.GONE);
                } else {
                    syncListView.bringToFront();
                    syncListView.setVisibility(View.VISIBLE);
                }
            }
        });

        buttonSaveSync.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                for (int index = 0; index < syncDataDTO.getSyncDataList().size(); index++) {
                    if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_usuarios))) {
                        if (checkBoxUsuarios.isChecked()) {
                            syncDataDTO.getSyncDataList().get(index).setWillSync(true);
                        } else {
                            syncDataDTO.getSyncDataList().get(index).setWillSync(false);
                        }
                    } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_zonas))) {
                        if (checkBoxZonas.isChecked()) {
                            syncDataDTO.getSyncDataList().get(index).setWillSync(true);
                        } else {
                            syncDataDTO.getSyncDataList().get(index).setWillSync(false);
                        }
                    } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_equipos))) {
                        if (checkBoxEquipos.isChecked()) {
                            syncDataDTO.getSyncDataList().get(index).setWillSync(true);
                        } else {
                            syncDataDTO.getSyncDataList().get(index).setWillSync(false);
                        }
                    } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_item_obra))) {
                        if (checkBoxItemObra.isChecked()) {
                            syncDataDTO.getSyncDataList().get(index).setWillSync(true);
                        } else {
                            syncDataDTO.getSyncDataList().get(index).setWillSync(false);
                        }
                    } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_viajes))) {
                        if (checkBoxViajes.isChecked()) {
                            syncDataDTO.getSyncDataList().get(index).setWillSync(true);
                        } else {
                            syncDataDTO.getSyncDataList().get(index).setWillSync(false);
                        }
                    }
                }

                saveSyncConfig(syncDataDTO);
//                syncNow();
                syncNewThread(true);
//                progressSync.setVisibility(View.VISIBLE);
            }
        });

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        recyclerView.addItemDecoration(new GridSpacingItemDecoration(2, dpToPx(8), true));


        menuArrayList = new ArrayList<>();
        menuRecyclerAdapter = new MenuRecyclerAdapter(this, menuArrayList);
        recyclerView.setAdapter(menuRecyclerAdapter);


    }

    private void setupMenu() {
        menuArrayList.clear();
        if (SessionManager.getsInstance().getSessionAction() != null){
            if (SessionManager.getsInstance().getSessionAction().equals("carga")) {
                menuArrayList.add(new MenuItem("Carga", this.getResources().getDrawable(R.drawable.ic_truck_load)));
            } else {
                menuArrayList.add(new MenuItem("Recepción", this.getResources().getDrawable(R.drawable.ic_truck_unload)));
            }
        } else {
            menuArrayList.add(new MenuItem("Carga", this.getResources().getDrawable(R.drawable.ic_truck_load)));

            menuArrayList.add(new MenuItem("Recepción", this.getResources().getDrawable(R.drawable.ic_truck_unload)));
        }

        menuArrayList.add(new MenuItem("Reportes", this.getResources().getDrawable(R.drawable.ic_reports)));

        menuArrayList.add(new MenuItem("Salir", this.getResources().getDrawable(R.drawable.ic_exit)));

        menuRecyclerAdapter.notifyDataSetChanged();
    }

    private int dpToPx(int dp) {
        Resources r = getResources();
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, r.getDisplayMetrics()));
    }

    public class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {

        private int spanCount;
        private int spacing;
        private boolean includeEdge;

        public GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {
            this.spanCount = spanCount;
            this.spacing = spacing;
            this.includeEdge = includeEdge;
        }

        @Override
        public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
            int position = parent.getChildAdapterPosition(view); // item position
            int column = position % spanCount; // item column

            if (includeEdge) {
                outRect.left = spacing - column * spacing / spanCount; // spacing - column * ((1f / spanCount) * spacing)
                outRect.right = (column + 1) * spacing / spanCount; // (column + 1) * ((1f / spanCount) * spacing)

                if (position < spanCount) { // top edge
                    outRect.top = spacing;
                }
                outRect.bottom = spacing; // item bottom
            } else {
                outRect.left = column * spacing / spanCount; // column * ((1f / spanCount) * spacing)
                outRect.right = spacing - (column + 1) * spacing / spanCount; // spacing - (column + 1) * ((1f /    spanCount) * spacing)
                if (position >= spanCount) {
                    outRect.top = spacing; // item top
                }
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (doubleBackToExitPressedOnce) {
            super.onBackPressed();
            return;
        }

        this.doubleBackToExitPressedOnce = true;
        final String backMessage = "Presiona nuevamente hacia atras si quiere salir de la aplicación";
        showSnackbar(backMessage, "");

        new Handler().postDelayed(new Runnable() {

            @Override
            public void run() {
                doubleBackToExitPressedOnce = false;
            }
        }, 2000);
    }

    private void checkSyncConfig() {
        Gson gson = new Gson();
        SharedPreferences sharedPreferences = getApplicationContext().getSharedPreferences(getString(R.string.preference_file_key_config_data), Context.MODE_PRIVATE);
        String stringList = sharedPreferences.getString("syncPreferences", null);
        this.syncDataDTO = gson.fromJson(stringList, SyncDataDTO.class);
        setupSyncConfig(this.syncDataDTO);
    }

    private void saveSyncConfig(SyncDataDTO syncDataList) {
        Gson gson = new Gson();
        SharedPreferences sharedPreferences = getApplicationContext().getSharedPreferences(getString(R.string.preference_file_key_config_data), Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(syncPref, gson.toJson(syncDataList));
        editor.commit();
    }

    private void setupSyncConfig(SyncDataDTO syncDataDTO) {
        for (int index = 0; index < syncDataDTO.getSyncDataList().size(); index++) {
            if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_usuarios))) {
                if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                    checkBoxUsuarios.setChecked(true);
                } else {
                    checkBoxUsuarios.setChecked(false);
                }
            } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_zonas))) {
                if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                    checkBoxZonas.setChecked(true);
                } else {
                    checkBoxZonas.setChecked(false);
                }
            } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_equipos))) {
                if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                    checkBoxEquipos.setChecked(true);
                } else {
                    checkBoxEquipos.setChecked(false);
                }
            } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_item_obra))) {
                if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                    checkBoxItemObra.setChecked(true);
                } else {
                    checkBoxItemObra.setChecked(false);
                }
            } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_viajes))) {
                if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                    checkBoxViajes.setChecked(true);
                } else {
                    checkBoxViajes.setChecked(false);
                }
            }
        }
    }

    public void setCourtainVisibility(int visibility){
        rlCurtain.setVisibility(visibility);
    }


    private void syncNewThread(Boolean vi){
        syncListView.setVisibility(View.GONE);
//        if (isInternetAvailable()) {
        if (vi) {
            rlCurtain.setVisibility(View.VISIBLE);
        }
            timerSync();
            SyncTask syncTask = new SyncTask(HomeActivity.this, "home");
            syncTask.execute();
//        } else {
//            showSnackbar("El dispositivo no posee conexión a internet", "error");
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

    private void syncNow() {
        syncListView.setVisibility(View.GONE);
        rlCurtain.setVisibility(View.VISIBLE);

        SharedPreferences sharedPreferences = getApplicationContext().getSharedPreferences(getApplicationContext().getResources().getString(R.string.preference_file_key_config_data), Context.MODE_PRIVATE);
        String centro = sharedPreferences.getString("centro", null);
        JsonObject body = new JsonObject();
        body.addProperty("centro", centro);

        boolean syncUsuarios = false, syncZonas = false, syncEquipos = false, syncItemObra = false, syncViajes = false;
        for (int index = 0; index < syncDataDTO.getSyncDataList().size(); index++) {
            if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_usuarios))) {
                if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                    syncUsuarios = true;
                }
            } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_zonas))) {
                if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                    syncZonas = true;
                }
            } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_equipos))) {
                if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                    syncEquipos = true;
                }
            } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_item_obra))) {
                if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                    syncItemObra = true;
                }
            } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_viajes))) {
                if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                    syncViajes = true;
                }
            }
        }
        timerSync();
        if (syncUsuarios) {
            Log.i(TAG, "[Sync Usuarios]");
            rlCurtain.setVisibility(View.VISIBLE);
//            mProgressDialog.show();
            Call<JsonElement> usersRequest = syncroApi.getUsers(body);
            usersRequest.enqueue(new Callback<JsonElement>() {
                @Override
                public void onResponse(Call<JsonElement> call, Response<JsonElement> response) {
                    Gson gson = new Gson();
                    try {
//                        JSONArray jsonArray = new JSONArray(gson.toJson(response.body()));
                        JSONArray jsonArray = new JSONArray(response.body().getAsJsonObject().get("resp"));
                        database = dbHelper.getWritableDatabase();
                        if (jsonArray.length() > 0)
                            Utils.vaciarTabla(HomeActivity.this, UsuariosContract.UsuarioEntry.TABLE_NAME);
                        for (int j = 0; j < jsonArray.length(); j++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(j);
                            if (jsonObject != null && jsonObject.length() > 0) {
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
                        rlCurtain.setVisibility(View.GONE);
//                        mProgressDialog.dismiss();
                    } catch (JSONException e) {
                        rlCurtain.setVisibility(View.GONE);
                        e.printStackTrace();
                        Log.e(TAG, "[Usuarios: Error] \n" + e.getMessage());
//                        mProgressDialog.dismiss();
                    }
                }

                @Override
                public void onFailure(Call<JsonElement> call, Throwable t) {
                    rlCurtain.setVisibility(View.GONE);
//                    mProgressDialog.dismiss();
                    t.getMessage();
                    Log.e(TAG, "[Usuarios: Failure - Error desde el servicio] \n" + t.getMessage());
                    showSnackbar("Sync Usuarios: \n" + "Error desde el servicio " + t.getMessage(), "error");
                }
            });
        }
        if (syncZonas) {
            rlCurtain.setVisibility(View.VISIBLE);
            Log.i(TAG, "[Sync Zonas]");
//            mProgressDialog.show();
            Call<JsonElement> zonasRequest = syncroApi.getZones(body);
            zonasRequest.enqueue(new Callback<JsonElement>() {
                @Override
                public void onResponse(Call<JsonElement> call, Response<JsonElement> response) {
                    Gson gson = new Gson();
                    try {
//                        JSONArray jsonArray = new JSONArray(gson.toJson(response.body()));
                        JSONArray jsonArray = new JSONArray(response.body().getAsJsonObject().get("resp"));
                        database = dbHelper.getWritableDatabase();
                        if (jsonArray.length() > 0) Utils.vaciarTabla(HomeActivity.this, ZonaObraEntry.TABLE_NAME);
                        for (int j = 0; j < jsonArray.length(); j++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(j);
                            ZonaObra zonaObra = gson.fromJson(jsonObject.toString(), ZonaObra.class);
                            ContentValues values = new ContentValues();
                            values.put(ZonaObraEntry.OWNER, zonaObra.getOwner());
                            values.put(ZonaObraEntry.DISTANCE_TO_ROUTE, zonaObra.getDistanceToRoute());
                            values.put(ZonaObraEntry.CODE, zonaObra.getCode());
                            values.put(ZonaObraEntry.ROUTE_PROGRESIVE_EXIT, zonaObra.getRouteProgresiveExit());
                            values.put(ZonaObraEntry.NAME, zonaObra.getName());
                            long rowID = database.insert(ZonaObraEntry.TABLE_NAME, null, values);
                        }
                        Log.i(TAG, "[ZonaObra: Sincronizacion terminada]");
                        database.close();
                        rlCurtain.setVisibility(View.GONE);
                        clearSelectedZone();
//                        mProgressDialog.dismiss();
                    } catch (JSONException e) {
                        rlCurtain.setVisibility(View.GONE);
                        e.printStackTrace();
                        Log.e(TAG, "[ZonaObra: Error] \n" + e.getMessage());
//                        mProgressDialog.dismiss();
                    }
                }

                @Override
                public void onFailure(Call<JsonElement> call, Throwable t) {
                    rlCurtain.setVisibility(View.GONE);
//                    mProgressDialog.dismiss();
                    t.getMessage();
                    Log.e(TAG, "[ZonaObra: Failure - Error desde el servicio] \n" + t.getMessage());
                    showSnackbar("Sync Zonas: \n" + "Error desde el servicio " + t.getMessage(), "error");
                }
            });
        }
        if (syncEquipos) {
            rlCurtain.setVisibility(View.VISIBLE);
            Log.i(TAG, "[Sync Equipos]");
//            mProgressDialog.show();
            Call<JsonElement> equiposRequest = syncroApi.getEquipment(body);
            equiposRequest.enqueue(new Callback<JsonElement>() {
                @Override
                public void onResponse(Call<JsonElement> call, Response<JsonElement> response) {
                    Gson gson = new Gson();
                    try {
//                        JSONArray jsonArray = new JSONArray(gson.toJson(response.body()));
                        JSONArray jsonArray = new JSONArray(response.body().getAsJsonObject().get("resp"));
                        database = dbHelper.getWritableDatabase();
                        if (jsonArray.length() > 0) Utils.vaciarTabla(HomeActivity.this, EquipoEntry.TABLE_NAME);
                        for (int j = 0; j < jsonArray.length(); j++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(j);
                            Equipo equipo = gson.fromJson(jsonObject.toString(), Equipo.class);
                            ContentValues values = new ContentValues();
                            values.put(EquipoEntry.CODE, equipo.getId());
                            values.put(EquipoEntry.NAME, equipo.getName());
                            values.put(EquipoEntry.PROVEEDOR, equipo.getProveedor());
                            values.put(EquipoEntry.PROVEEDORNOMBRE, equipo.getProveedorNombre());
                            values.put(EquipoEntry.CHOFER, equipo.getChofer());
                            values.put(EquipoEntry.CAPACIDAD, equipo.getCapacidad());
                            values.put(EquipoEntry.CHAPA, equipo.getChapa());
                            long rowID = database.insert(EquipoEntry.TABLE_NAME, null, values);
                        }
                        Log.i(TAG, "[Equipos: Sincronizacion terminada]");
                        database.close();
                        rlCurtain.setVisibility(View.GONE);
//                        mProgressDialog.dismiss();
                    } catch (JSONException e) {
                        rlCurtain.setVisibility(View.GONE);
                        e.printStackTrace();
                        Log.e(TAG, "[Equipos: Error] \n" + e.getMessage());
//                        mProgressDialog.dismiss();
                    }
                }

                @Override
                public void onFailure(Call<JsonElement> call, Throwable t) {
                    rlCurtain.setVisibility(View.GONE);
//                    mProgressDialog.dismiss();
                    t.getMessage();
                    Log.e(TAG, "[Equipos: Failure - Error desde el servicio] \n" + t.getMessage());
                    showSnackbar("Sync Equipos: \n" + "Error desde el servicio " + t.getMessage(), "error");
                }
            });
        }
        if (syncItemObra) {
            rlCurtain.setVisibility(View.VISIBLE);
            Log.i(TAG, "[Sync ItemObra]");
//            mProgressDialog.show();
            Call<JsonElement> itemObraRequest = syncroApi.getItemObra(body);
            itemObraRequest.enqueue(new Callback<JsonElement>() {
                @Override
                public void onResponse(Call<JsonElement> call, Response<JsonElement> response) {
                    Gson gson = new Gson();
                    try {
//                        JSONArray jsonArray = new JSONArray(gson.toJson(response.body()));
                        JSONArray jsonArray = new JSONArray(response.body().getAsJsonObject().get("resp"));
                        database = dbHelper.getWritableDatabase();
                        long rowID;
                        if (jsonArray.length() > 0) Utils.vaciarTabla(HomeActivity.this, ItemObraEntry.TABLE_NAME);
                        for (int j = 0; j < jsonArray.length(); j++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(j);
                            ItemObra itemObra = gson.fromJson(jsonObject.toString(), ItemObra.class);
                            ContentValues values = new ContentValues();
                            values.put(ItemObraEntry.CODE, itemObra.getId());
                            values.put(EquipoEntry.NAME, itemObra.getNombreItem());
                            rowID = database.insert(ItemObraEntry.TABLE_NAME, null, values);
                        }
                        Log.i(TAG, "[ItemObra: Sincronizacion terminada]");
                        database.close();
                        rlCurtain.setVisibility(View.GONE);
//                        mProgressDialog.dismiss();
                    } catch (JSONException e) {
                        rlCurtain.setVisibility(View.GONE);
                        e.printStackTrace();
                        Log.e(TAG, "[ItemObra: Error] \n" + e.getMessage());
                        showSnackbar(e.getMessage(), "error");
//                        mProgressDialog.dismiss();
                    }
                }

                @Override
                public void onFailure(Call<JsonElement> call, Throwable t) {
                    rlCurtain.setVisibility(View.GONE);
//                    mProgressDialog.dismiss();
                    t.getMessage();
                    Log.e(TAG, "[ItemObra: Failure - Error desde el servicio] \n" + t.getMessage());
                    showSnackbar("Sync Item Obra: \n" + "Error desde el servicio " + t.getMessage(), "error");
                }
            });
        }

        if (syncViajes) {
            Log.i(TAG, "[Sync Viajes]");
            rlCurtain.setVisibility(View.VISIBLE);
            ArrayList<Viajes> viajes = getViajes();
            if (viajes != null) {
                try {
                    Gson gsonBuilder = new GsonBuilder().create();
                    JsonArray movimientosArray = gsonBuilder.toJsonTree(viajes).getAsJsonArray();

                    body.add("movimientos", movimientosArray);
                    Call<JsonElement> viajesPost = syncroApi.sendEquipmentMovement(body);
                    viajesPost.enqueue(new Callback<JsonElement>() {
                        @Override
                        public void onResponse(Call<JsonElement> call, Response<JsonElement> response) {
                            Gson gson = new Gson();
                            List<String> erroresList = new ArrayList<>();
                            try {
                                JSONArray jsonArray = new JSONArray(gson.toJson(response.body()));
                                database = dbHelper.getWritableDatabase();
                                if (jsonArray.length() > 0) {
                                    long rowID;
                                    for (int j = 0; j < jsonArray.length(); j++) {
                                        JSONObject jsonObject = jsonArray.getJSONObject(j);
                                        EquipmentResponse equipmentResponse = gson.fromJson(jsonObject.toString(), EquipmentResponse.class);
                                        if (equipmentResponse.isResultado()) {
                                            ContentValues values = new ContentValues();
                                            values.put(ViajeEntry.SYNC_ID, equipmentResponse.getMensaje());
                                            String where = ViajeEntry.VIAJE_ID + " = ?";
                                            rowID = database.update(ViajeEntry.TABLE_NAME, values, where, new String[]{equipmentResponse.getId()});
                                        } else {
                                            erroresList.add(equipmentResponse.getMensaje() + "\nid: " + equipmentResponse.getId());
                                            ContentValues values = new ContentValues();
                                            values.put(ViajeEntry.ERROR_MESSAGE, equipmentResponse.getMensaje());
                                            String where = ViajeEntry.VIAJE_ID + " = ?";
                                            rowID = database.update(ViajeEntry.TABLE_NAME, values, where, new String[]{equipmentResponse.getId()});
                                        }
                                    }
                                    Log.i(TAG, "[Viajes: Sincronizacion terminada]");
                                    database.close();
                                    rlCurtain.setVisibility(View.GONE);
//                                    mProgressDialog.dismiss();
                                    if (erroresList.size() > 0) {
                                        String errorMessage = "";
                                        for (int j = 0; j < erroresList.size(); j++) {
                                            errorMessage = errorMessage + erroresList.get(j) + "\n";
                                        }
                                        Log.e(TAG, "[Viajes: Error] \n" + errorMessage);
                                        showSnackbar("¡Ocurrieron errores en la Sincronización de viajes!\nVea los informes para mas detalles.", "error");
                                    }
                                }
                            } catch (Exception e) {
                                rlCurtain.setVisibility(View.GONE);
                                e.printStackTrace();
                                Log.e(TAG, "[Viajes: Error] \n" + e.getMessage());
                                showSnackbar(e.getMessage(), "error");
//                                mProgressDialog.dismiss();
                            }
                        }

                        @Override
                        public void onFailure(Call<JsonElement> call, Throwable t) {
                            rlCurtain.setVisibility(View.GONE);
//                            mProgressDialog.dismiss();
                            t.getMessage();
                            Log.e(TAG, "[Viajes: Failure - Error desde el servicio] \n" + t.getMessage());
                            showSnackbar("Sync Viajes: " + "Error desde el servicio " + t.getMessage(), "error");
                        }
                    });
                } catch (Exception e) {
                    rlCurtain.setVisibility(View.GONE);
                    e.printStackTrace();
                    showSnackbar("Sync Viajes: " + e.getMessage(), "error");
//                    mProgressDialog.dismiss();
                }
            } else {
                rlCurtain.setVisibility(View.GONE);
                Log.i(TAG, "[Viajes: No existen viajes para sincronizar]");
            }
        }
    }

    private void showSnackbar(String message, String type) {
        int backgroundColor, textColor, duration;
        if (type == null) type = "";
        switch (type) {
            case "error":
                backgroundColor = ContextCompat.getColor(getApplicationContext(), R.color.warning);
                duration = Snackbar.LENGTH_LONG;
                textColor = ContextCompat.getColor(getApplicationContext(), R.color.white);
                break;
            case "warning":
                backgroundColor = ContextCompat.getColor(getApplicationContext(), R.color.sand);
                duration = Snackbar.LENGTH_LONG;
                textColor = ContextCompat.getColor(getApplicationContext(), R.color.white);
                break;

            default:
                backgroundColor = ContextCompat.getColor(getApplicationContext(), R.color.colorPrimaryDark);
                duration = Snackbar.LENGTH_SHORT;
                textColor = ContextCompat.getColor(getApplicationContext(), R.color.white);
                break;
        }
        Snackbar snackbar = Snackbar.make(findViewById(R.id.rl_main), message, duration);
        View snackView = snackbar.getView();
        snackView.setBackgroundColor(backgroundColor);
        snackbar.show();
    }

    private ArrayList<Viajes> getViajes() {
        try {
            Gson gson = new Gson();
            String query = "select * from " + ViajeEntry.TABLE_NAME + " WHERE " + ViajeEntry.SYNC_ID + " IS NULL OR " + ViajeEntry.SYNC_ID + " = ?";
            String[] whereArgs = new String[]{""};
            JSONArray jsonArray = Utils.getRegistroTablas(HomeActivity.this, query, whereArgs);
            if (jsonArray != null) {
                ArrayList<Viajes> viajesArrayList = new ArrayList<>();
                if (jsonArray.length() > 0) {
                    for (int index = 0; index < jsonArray.length(); index++) {
                        String userID;
                        JSONObject obj = jsonArray.getJSONObject(index);
                        if (obj.getString(ViajeEntry.USER_ID) != null && obj.getString(ViajeEntry.USER_ID).equals("admin")) {
                            userID = "mferreira";
                        } else {
                            userID = obj.getString(ViajeEntry.USER_ID);
                        }

                        Viajes viaje = new Viajes(obj.getString(ViajeEntry.VIAJE_ID),
                                obj.getString(ViajeEntry.DEVICE_ID),
                                obj.getString(ViajeEntry.TRANS_DATE),
                                obj.getString(ViajeEntry.TRANS_TIME),
                                "",
                                obj.getInt(ViajeEntry.TIPO_VIAJE),
                                userID,
                                obj.getString(ViajeEntry.EQUIPMENT_ID),
                                obj.getString(ViajeEntry.EQUIPMENT_NAME),
                                obj.getString(ViajeEntry.ZONE_ID),
                                obj.getString(ViajeEntry.ZONE_NAME),
                                (float) obj.getDouble(ViajeEntry.LATITUDE),
                                (float) obj.getDouble(ViajeEntry.LONGITUDE),
                                "",
                                (float) 0,
                                obj.getString(ViajeEntry.ITEM_OBRA_ID));
                        if (obj.getString(ViajeEntry.PHOTO) != null && !obj.getString(ViajeEntry.PHOTO).isEmpty()) {
//                            viaje.setPhoto(StringEscapeUtils.unescapeJava(Utils.imageToBase64(obj.getString(ViajeEntry.PHOTO))));
                            viaje.setPhoto(Utils.imageToBase64(obj.getString(ViajeEntry.PHOTO)));
//                            Log.d("photoSent", Utils.imageToBase64(obj.getString(ViajeEntry.PHOTO)));
                            viaje.setRotacion_foto(obj.getInt(ViajeEntry.ROTACION_PHOTO));
                        } else {
                            viaje.setProgresiva(Float.valueOf(obj.getString(ViajeEntry.PROGRESIVA)));
                        }
                        viajesArrayList.add(viaje);
                    }
//                    String result = gson.toJson(viajesArrayList);
//                    result = StringEscapeUtils.unescapeJson(result);
                    return viajesArrayList;
                } else {
                    return null;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return null;
    }

    private void clearSelectedZone() {
        SharedPreferences sharedPreferences = getApplicationContext().getSharedPreferences(getString(R.string.preference_file_key_config_data), Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("selectedZone", null);
        SessionManager.getsInstance().setZonaObra(null);
        editor.commit();
    }

    private void timerSync(){
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (rlCurtain.getVisibility() == View.VISIBLE){
                    rlCurtain.setVisibility(View.GONE);
                }
            }
        }, 30000);
    }
}
