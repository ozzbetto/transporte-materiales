package com.app.miguel.prestamodesuelo;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.*;
import android.support.annotation.RequiresApi;
import android.support.design.widget.Snackbar;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.webkit.URLUtil;
import android.widget.*;
import com.app.miguel.prestamodesuelo.Persistencia.Database.DBHelper;
import com.app.miguel.prestamodesuelo.Persistencia.Database.UsuariosContract.UsuarioEntry;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ZonasObraContract.ZonaObraEntry;
import com.app.miguel.prestamodesuelo.Persistencia.User;
import com.app.miguel.prestamodesuelo.Persistencia.ZonaObra;
import com.app.miguel.prestamodesuelo.UserSettings.SessionManager;
import com.app.miguel.prestamodesuelo.UserSettings.SyncData;
import com.app.miguel.prestamodesuelo.UserSettings.SyncDataDTO;
import com.app.miguel.prestamodesuelo.custom.tooltip.TooltipManager;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;

import okhttp3.OkHttpClient;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class LoginActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1414;
    private static final int PICTURE_PERMISSION_REQUEST_CODE = 1313;
    private static final int READ_PERMISSION_REQUEST_CODE = 222;
    private static final int WRITE_PERMISSION_REQUEST_CODE = 777;

    private final String syncPref = "syncPreferences";
    private SyncDataDTO syncDataDTO;

    private EditText etUser;
    private EditText etPassword;

    private Button buttonLogin;
    private Button buttonSaveSync;
    private TextView buttonConfig;
    private TextView buttonSync;
    private ImageView imageView;
    private View syncListView;
    private TooltipManager tooltipManager;
    private RelativeLayout rlCurtain;
    private CheckBox checkBoxUsuarios;
    private CheckBox checkBoxZonas;
    private Resources mResources;

    private DBHelper dbHelper;
    private SQLiteDatabase database;

    private Retrofit mRestAdapter;
    private SyncroApi syncroApi;
    private String url;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DBHelper(this);

        tooltipManager = TooltipManager.getInstance();

    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onResume() {
        super.onResume();
        initViews();
        checkSyncConfig();
        checkPermissions();
        scheduleTask();

        tooltipManager = TooltipManager.getInstance();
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
                showSnackbar(backMessage,"error");
                url = null;
            }
        } else {
            final String backMessage = "Para sincronizar debe configurar el host y el puerto.";
            showSnackbar(backMessage, "warning");
        }
    }

    @SuppressLint("NewApi")
    private void scheduleTask() {
        Log.i("SyncAcarreo", "Creando tarea programada...");
        long minutes = 1;
        long periodic = 30000 * minutes;
        JobInfo.Builder builder = new JobInfo.Builder(0, new ComponentName(getApplicationContext(), SyncService.class));
        if ( Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ) {
            builder.setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setRequiresDeviceIdle(false)
                    .setMinimumLatency(periodic)
                    .setPersisted(true)
                    .setRequiresCharging(false);
        } else {
            builder.setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setRequiresDeviceIdle(false)
                    .setPeriodic(periodic)
                    .setPersisted(true)
                    .setRequiresCharging(false);
        }
        JobScheduler jobScheduler = (JobScheduler) getApplicationContext().getSystemService(Context.JOB_SCHEDULER_SERVICE);
        //Se comento por fallas en el API 22
//        JobInfo jobInfo = jobScheduler.getPendingJob(0);
//        if (jobInfo == null) {
            int result = jobScheduler.schedule(builder.build());
            if (result == JobScheduler.RESULT_SUCCESS) {
                Log.i("SyncAcarreo", "Tarea programada creada con exito");
            } else {
                Log.i("SyncAcarreo", "No se creo tarea programada");
            }
//        } else {
//            Log.i("SyncAcarreo", "Tarea programada ya existe...");
//        }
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

    @RequiresApi(api = Build.VERSION_CODES.M)
    private void checkPermissions() {
        int permissionCheckCamera = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA);
        int permissionCheckRead = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE);
        int permissionCheckWrite = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE);
        int permissionCheckLocation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION);
        if (permissionCheckLocation != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        }
        if (permissionCheckCamera != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, PICTURE_PERMISSION_REQUEST_CODE);
        }
        if (permissionCheckWrite != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, WRITE_PERMISSION_REQUEST_CODE);
        }
        if (permissionCheckRead != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, READ_PERMISSION_REQUEST_CODE);
        }
    }


    private void initViews() {
        final Context context = this;
        mResources = context.getResources();

        etUser = findViewById(R.id.et_user);
        etPassword = findViewById(R.id.et_password);

        buttonLogin = findViewById(R.id.btn_login);
        buttonConfig = findViewById(R.id.tv_config);
        buttonSync = findViewById(R.id.tv_sync);
        buttonSaveSync = findViewById(R.id.btn_save_sync);
        syncListView = findViewById(R.id.login_sync);
        rlCurtain = findViewById(R.id.rl_curtain);
        checkBoxUsuarios = findViewById(R.id.cbx_users);
        checkBoxZonas = findViewById(R.id.cbx_zonas);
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

        final Vibrator vibe = (Vibrator) LoginActivity.this.getSystemService(Context.VIBRATOR_SERVICE);

        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    attemptLogin();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

        buttonConfig.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), ConfigurationActivity.class);
                startActivity(intent);
            }
        });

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
                if (url != null) {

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
                        }
                    }

                    saveSyncConfig(syncDataDTO);
                    syncNow();
                } else {
                    final String backMessage = "Para sincronizar debe configurar el host y el puerto.";
                    showSnackbar(backMessage, "warning");
                }
            }
        });
    }

    private void checkSyncConfig() {
        Gson gson = new Gson();
        SharedPreferences sharedPreferences = getApplicationContext().getSharedPreferences(getString(R.string.preference_file_key_config_data), Context.MODE_PRIVATE);
        String stringList = sharedPreferences.getString("syncPreferences", null);
        if (stringList == null) {
            List<SyncData> syncList = new ArrayList<>();
            syncList.add(new SyncData(mResources.getString(R.string.sync_item_usuarios), true, mResources.getString(R.string.sync_section_login)));
            syncList.add(new SyncData(mResources.getString(R.string.sync_item_zonas), true, mResources.getString(R.string.sync_section_login)));
            syncList.add(new SyncData(mResources.getString(R.string.sync_item_equipos), true, mResources.getString(R.string.sync_section_home)));
            syncList.add(new SyncData(mResources.getString(R.string.sync_item_item_obra), true, mResources.getString(R.string.sync_section_home)));
            syncList.add(new SyncData(mResources.getString(R.string.sync_item_viajes), true, mResources.getString(R.string.sync_section_home)));
            this.syncDataDTO = new SyncDataDTO(syncList);
        } else {
            this.syncDataDTO = gson.fromJson(stringList, SyncDataDTO.class);
        }
        saveSyncConfig(this.syncDataDTO);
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
            }
        }
    }

    public void setCourtainVisibility(int visibility){
        rlCurtain.setVisibility(visibility);
    }

    private void syncNow() {
        syncListView.setVisibility(View.GONE);

        SharedPreferences sharedPreferences = getApplicationContext().getSharedPreferences(getString(R.string.preference_file_key_config_data), Context.MODE_PRIVATE);
        String centro = sharedPreferences.getString("centro", null);
        JsonObject body = new JsonObject();
        body.addProperty("centro", centro);

        boolean syncUsuarios = false, syncZonas = false;
        for (int index = 0; index < syncDataDTO.getSyncDataList().size(); index++) {
            if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_usuarios))) {
                if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                    syncUsuarios = true;
                }
            } else if (syncDataDTO.getSyncDataList().get(index).getDataName().equals(mResources.getString(R.string.sync_item_zonas))) {
                if (syncDataDTO.getSyncDataList().get(index).isWillSync()) {
                    syncZonas = true;
                }
            }
        }
        timerSync();
        if (syncUsuarios) {
            rlCurtain.setVisibility(View.VISIBLE);
            Call<JsonElement> usersRequest = syncroApi.getUsers(body);
            usersRequest.enqueue(new Callback<JsonElement>() {
                @Override
                public void onResponse(Call<JsonElement> call, Response<JsonElement> response) {
                    Gson gson = new Gson();
                    try {
//                        JSONArray jsonArray = new JSONArray(gson.toJson(response.body()));
                        JsonArray jsonArray = response.body().getAsJsonObject().getAsJsonArray("resp");
                        database = dbHelper.getWritableDatabase();
                        if (jsonArray.size() > 0) vaciarTabla(UsuarioEntry.TABLE_NAME);
                        for (int j = 0; j < jsonArray.size(); j++) {
                            JsonElement jsonObject = jsonArray.get(j);
                            if (jsonObject != null && jsonObject.toString().length() > 0) {
                                User user = gson.fromJson(jsonObject.toString(), User.class);
                                ContentValues valuesUsu = new ContentValues();
                                valuesUsu.put(UsuarioEntry.NOMBRE, user.getName());
                                valuesUsu.put(UsuarioEntry.CARGA, user.getCargaInt());
                                valuesUsu.put(UsuarioEntry.DESCARGA, user.getDescargaInt());
                                valuesUsu.put(UsuarioEntry.USER, user.getUser());
                                valuesUsu.put(UsuarioEntry.PASSWORD, user.getPassword());
                                long rowID = database.insert(UsuarioEntry.TABLE_NAME, null, valuesUsu);
                            }
                        }
                        //Cuenta admin
                        ContentValues valuesAdmin = new ContentValues();
                        valuesAdmin.put(UsuarioEntry.NOMBRE, "admin");
                        valuesAdmin.put(UsuarioEntry.CARGA, 1);
                        valuesAdmin.put(UsuarioEntry.DESCARGA, 1);
                        valuesAdmin.put(UsuarioEntry.USER, "admin");
                        valuesAdmin.put(UsuarioEntry.PASSWORD, Utils.md5Hash("admin"));
                        long rowID = database.insert(UsuarioEntry.TABLE_NAME, null, valuesAdmin);

                        database.close();
                        rlCurtain.setVisibility(View.GONE);
                    } catch (Exception e) {
                        e.printStackTrace();
                        rlCurtain.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onFailure(Call<JsonElement> call, Throwable t) {
                    rlCurtain.setVisibility(View.GONE);
                    showSnackbar("Sync Usuarios: \n" + "Error desde el servicio " + t.getMessage(), "error");
                }
            });
        }
        if (syncZonas) {
            rlCurtain.setVisibility(View.VISIBLE);
            Call<JsonElement> zonasRequest = syncroApi.getZones(body);
            zonasRequest.enqueue(new Callback<JsonElement>() {
                @Override
                public void onResponse(Call<JsonElement> call, Response<JsonElement> response) {
                    Gson gson = new Gson();
                    try {
//                        JSONArray jsonArray = new JSONArray(gson.toJson(response.body()));
                        JsonArray jsonArray = response.body().getAsJsonObject().getAsJsonArray("resp");
                        database = dbHelper.getWritableDatabase();
                        if (jsonArray.size() > 0) vaciarTabla(ZonaObraEntry.TABLE_NAME);
                        for (int j = 0; j < jsonArray.size(); j++) {
                            JsonElement jsonObject = jsonArray.get(j);
                            ZonaObra zonaObra = gson.fromJson(jsonObject.toString(), ZonaObra.class);
                            ContentValues values = new ContentValues();
                            values.put(ZonaObraEntry.OWNER, zonaObra.getOwner());
                            values.put(ZonaObraEntry.DISTANCE_TO_ROUTE, zonaObra.getDistanceToRoute());
                            values.put(ZonaObraEntry.CODE, zonaObra.getCode());
                            values.put(ZonaObraEntry.ROUTE_PROGRESIVE_EXIT, zonaObra.getRouteProgresiveExit());
                            values.put(ZonaObraEntry.NAME, zonaObra.getName());
                            long rowID = database.insert(ZonaObraEntry.TABLE_NAME, null, values);
                        }
                        database.close();
                        rlCurtain.setVisibility(View.GONE);
                    } catch (Exception e) {
                        e.printStackTrace();
                        rlCurtain.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onFailure(Call<JsonElement> call, Throwable t) {
                    rlCurtain.setVisibility(View.GONE);
                    System.out.println(t.getMessage());
                    showSnackbar("Sync Zonas: \n" + "Error desde el servicio " + t.getMessage(), "error");
                }
            });
        }
    }

    public boolean vaciarTabla(String nombreTabla) {
        boolean resultado;
        database = dbHelper.getWritableDatabase();
        try {
            database.execSQL("DELETE FROM " + nombreTabla);
            resultado = true;
        } catch (SQLException e) {
            resultado = false;
        }
        return resultado;
    }

    private void attemptLogin() throws JSONException {
        User user = existeUsuario(etUser.getText().toString(), etPassword.getText().toString());
        if (user != null) {
            SessionManager.getsInstance().setLoggedUser(user);
            SessionManager.getsInstance().setSessionAction(null);
            SessionManager.getsInstance().setZonaObra(null);
            Intent intent = new Intent(getApplicationContext(), HomeActivity.class);
            startActivity(intent);
            finish();
        } else {
            final String backMessage = "¡Usuario o contraseña incorrectos!";
            showSnackbar(backMessage, "error");
        }
    }

    private User existeUsuario(String usuario, String pass) throws JSONException {

        pass = Utils.md5Hash(pass);
        String query = "select * from " + UsuarioEntry.TABLE_NAME + " where " + UsuarioEntry.USER + " = ? and " + UsuarioEntry.PASSWORD + " = ?";
        String[] whereArgs = new String[]{usuario, pass};
        JSONArray jsonArray = Utils.getRegistroTablas(this, query, whereArgs);
        if (jsonArray != null) {
            if (jsonArray.length() > 0) {
                for (int index = 0; index < jsonArray.length(); index++) {
                    JSONObject obj = jsonArray.getJSONObject(index);
                    boolean carga;
                    boolean descarga;
                    if (obj.getInt(UsuarioEntry.CARGA) == 1) carga = true;
                    else carga = false;
                    if (obj.getInt(UsuarioEntry.DESCARGA) == 1) descarga = true;
                    else descarga = false;
                    User user = new User(obj.getString(UsuarioEntry.NOMBRE),
                            obj.getString(UsuarioEntry.USER), obj.getString(UsuarioEntry.PASSWORD), carga, descarga);
                    return user;
                }
            }
        }
        return null;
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

    private void timerSync() {
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (rlCurtain.getVisibility() == View.VISIBLE) {
                    rlCurtain.setVisibility(View.GONE);
                }
            }
        }, 39000);
    }
}
