package com.app.miguel.prestamodesuelo;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.support.v4.app.DialogFragment;
import android.support.v4.app.FragmentManager;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.ViewGroup;
import com.app.miguel.prestamodesuelo.UserSettings.SessionManager;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.Result;

import org.json.JSONException;
import org.json.JSONObject;

import me.dm7.barcodescanner.zxing.ZXingScannerView;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class QRScannerActivity extends AppCompatActivity implements MessageDialogFragment.MessageDialogListener, ZXingScannerView.ResultHandler {

    private ZXingScannerView mScannerView;
    private final String TAG = "QRScanner";
    private static final String FLASH_STATE = "FLASH_STATE";
    private static final String AUTO_FOCUS_STATE = "AUTO_FOCUS_STATE";
    private static final String SELECTED_FORMATS = "SELECTED_FORMATS";
    private static final String CAMERA_ID = "CAMERA_ID";
    private boolean mFlash;
    private boolean mAutoFocus;
    private ArrayList<Integer> mSelectedIndices;
    private int selectedCamera;
    private int mCameraId = -1;
    private int tipoCarga;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        // Obtener el valor de tipoCarga del intent
        tipoCarga = getIntent().getIntExtra("tipoCarga", 0);

        if(state != null) {
            mFlash = state.getBoolean(FLASH_STATE, false);
            mAutoFocus = state.getBoolean(AUTO_FOCUS_STATE, true);
            mSelectedIndices = state.getIntegerArrayList(SELECTED_FORMATS);
            mCameraId = state.getInt(CAMERA_ID, -1);
        } else {
            mFlash = false;
            mAutoFocus = true;
            mSelectedIndices = null;
            mCameraId = -1;
        }

        SharedPreferences sharedPreferences = this.getSharedPreferences(getString(R.string.preference_file_key_config_data), Context.MODE_PRIVATE);
        selectedCamera = sharedPreferences.getInt("camera", -1);

        setContentView(R.layout.activity_qrscanner);
        setupToolbar();
        ViewGroup contentFrame = findViewById(R.id.content_frame);
        mScannerView = new ZXingScannerView(this);
        contentFrame.addView(mScannerView);
        cameraConfig();

        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    @Override
    protected void onResume() {
        super.onResume();
        mScannerView.setResultHandler(this);
        if (selectedCamera != -1){
            mScannerView.startCamera(selectedCamera);
        } else {
            mScannerView.startCamera();
        }
        cameraConfig();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mScannerView.stopCamera();
    }

    @Override
    public void handleResult(Result rawResult) {
        Log.d(TAG, rawResult.getText());
        Log.d(TAG, rawResult.getBarcodeFormat().toString());
        final Resources resources = getBaseContext().getResources();
//        SharedPreferences sharedPreferences = this.getSharedPreferences(getString(R.string.preference_file_key), Context.MODE_PRIVATE);
//        SharedPreferences.Editor editor = sharedPreferences.edit();

        if (rawResult.getBarcodeFormat() != BarcodeFormat.QR_CODE) {
            SessionManager.getsInstance().setVehicleId(null);
//            editor.putString("vehicleId", null);
//            editor.commit();

            showMessageDialog(resources.getString(R.string.dialog_error_title), resources.getString(R.string.dialog_error_message));
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    closeDialog(resources.getString(R.string.dialog_error_title));
                    mScannerView.resumeCameraPreview(QRScannerActivity.this);
                }
            }, 3000);
        } else {
            System.out.println(tipoCarga);
            if ( tipoCarga == 1 ) {
                SessionManager.getsInstance().setVehicleId(rawResult.getText());
                // editor.putString("vehicleId", rawResult.getText());
                // editor.commit();

                showMessageDialog(resources.getString(R.string.dialog_success_title), resources.getString(R.string.dialog_success_message));

                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        finish();
                    }
                }, 3000);
            } else {
                try {
                    String texto = this.fixQRCodeData(rawResult.getText());
                    String textoLimpio = texto.replaceAll("[\"']+","").trim();
                    Pattern regex = Pattern.compile("(\\w+)\\s*:\\s*([^,}]+)");
                    Matcher matcher = regex.matcher(textoLimpio);
                    List<String> paresFormateados = new ArrayList<>();

                    while (matcher.find()) {
                        // matcher.group(1) es la clave y matcher.group(2) es el valor
                        String clave = matcher.group(1).trim();
                        String valor = matcher.group(2).trim();
                        paresFormateados.add("\"" + clave + "\": \"" + valor + "\"");
                    }

                    String qrString = "{" + String.join(",", paresFormateados) + "}";
                    JSONObject jsonObject = new JSONObject(qrString);
                    SessionManager.getsInstance().setQrData(jsonObject);
                    SessionManager.getsInstance().setVehicleId(jsonObject.get("Equipment").toString());
                    // Aquí puedes procesar la información del QR
                    // Por ejemplo, puedes guardarla en una base de datos o enviarla a un servidor
                    // También puedes mostrarla en una pantalla de detalles
                    showMessageDialog(resources.getString(R.string.dialog_success_title), resources.getString(R.string.dialog_success_message));
                    Handler handler = new Handler();
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            finish();
                        }
                    }, 3000);
                } catch (JSONException e) {
                    e.printStackTrace();
                    showMessageDialog(resources.getString(R.string.dialog_error_title), resources.getString(R.string.dialog_error_message));
                    Handler handler = new Handler();
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            closeDialog(resources.getString(R.string.dialog_error_title));
                            mScannerView.resumeCameraPreview(QRScannerActivity.this);
                        }
                    }, 3000);
                }
            }

        }
    }

    public String fixQRCodeData(String rawData) {
        // Expresión regular que coincide con el formato YYYY'MM'DD
        String regexFecha = "(\\d{4})'(\\d{2})'(\\d{2})";
        // Expresion regular que coincide con el formato HHÑMMÑSS
        String regexHora = "(\\d{2})Ñ(\\d{2})Ñ(\\d{2})";
        // Expresion regular que coincide ? con _
        String regexEspecial = "\\?";

        // Definir un mapeo para las secuencias malformadas que quieres corregir
        String[][] replacements = {
                {"¨Ñ", "\":\""},
                {"¨", "\""},
                {"Â", ""},
                {"Ë", "E"},
                {"Ïd?pesaje", "Id_pesaje"},
                {"Ï", "I"},
                {"nro?tickect", "nro_tickect"},
                {regexEspecial, "_"},
                {regexFecha, "$1-$2-$3"},
                {regexHora, "$1:$2:$3"}
        };

        // Aplicar los reemplazos definidos en la cadena
        String correctedData = rawData;
        for (String[] replacement : replacements) {
            correctedData = correctedData.replaceAll(replacement[0], replacement[1]);
        }

        return correctedData;
    }

    public void cameraConfig(){
        mScannerView.setAspectTolerance(0.5f);
        mScannerView.setFlash(mFlash);
        mScannerView.setAutoFocus(mAutoFocus);
    }

    public void setupToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        final ActionBar ab = getSupportActionBar();
        if(ab != null) {
            ab.setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (mAutoFocus && mFlash){
            getMenuInflater().inflate(R.menu.menu_scan_on, menu);
        } else if (!mAutoFocus && !mFlash){
            getMenuInflater().inflate(R.menu.menu_scan, menu);
        } else if (mAutoFocus){
            getMenuInflater().inflate(R.menu.menu_scan_auto_focus, menu);
        } else if (mFlash){
            getMenuInflater().inflate(R.menu.menu_scan_flash, menu);
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                return true;
            case R.id.menu_flash:
                mFlash = !mFlash;
                if(mFlash) {
                    item.setTitle(R.string.flash_on);
                    item.setIcon(R.drawable.ic_flash_on_24dp);
                } else {
                    item.setTitle(R.string.flash_off);
                    item.setIcon(R.drawable.ic_flash_off_24dp);
                }
                mScannerView.setFlash(mFlash);
                return true;
            case R.id.menu_auto_focus:
                mAutoFocus = !mAutoFocus;
                if(mAutoFocus) {
                    item.setTitle(R.string.auto_focus_on);
                    item.setIcon(R.drawable.ic_auto_focus_on_24dp);
                } else {
                    item.setTitle(R.string.auto_focus_off);
                    item.setIcon(R.drawable.ic_auto_focus_off_24dp);
                }
                mScannerView.setAutoFocus(mAutoFocus);
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    public void showMessageDialog(String title, String message) {
        DialogFragment fragment = MessageDialogFragment.newInstance(title, message, this);
        fragment.show(getSupportFragmentManager(), title);
    }

    public void closeDialog(String dialogName) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        DialogFragment fragment = (DialogFragment) fragmentManager.findFragmentByTag(dialogName);
        if(fragment != null) {
            fragment.dismiss();
            mScannerView.resumeCameraPreview(QRScannerActivity.this);
        }
    }

    public void onCameraSelected(int cameraId) {
        mCameraId = cameraId;
        mScannerView.startCamera(mCameraId);
        mScannerView.setFlash(mFlash);
        mScannerView.setAutoFocus(mAutoFocus);
    }

    @Override
    public void onDialogPositiveClick(DialogFragment dialog) {
        closeDialog(this.getResources().getString(R.string.dialog_error_title));
    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {

    }
}
