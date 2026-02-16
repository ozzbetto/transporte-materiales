package com.app.miguel.prestamodesuelo;

import android.content.Context;
import android.content.SharedPreferences;
import android.support.design.widget.TextInputLayout;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;

public class ConfigurationActivity extends AppCompatActivity {

    private Button buttonSave;
    private TextView buttonBack;
    private EditText etHost;
    private EditText etPort;

    private EditText etCentro;
    private TextInputLayout inputLayoutHost;
    private TextInputLayout inputLayoutPort;

    private TextInputLayout inputLayoutCentro;
    private RadioButton rbCamFront;
    private RadioButton rbCamBack;

    private final int CAMERA_FRONT = 1;
    private final int CAMERA_BACK = 0;
    private int selectedCamera = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_configuration);

        initViews();
        getSavedConfig();
    }

    private void initViews() {
        etHost = findViewById(R.id.et_host);
        etPort = findViewById(R.id.et_port);
        etCentro = findViewById(R.id.et_centro);
        inputLayoutHost = findViewById(R.id.input_layout_host);
        inputLayoutPort = findViewById(R.id.input_layout_port);
        inputLayoutCentro = findViewById(R.id.input_layout_centro);
        rbCamFront = findViewById(R.id.rb_camara_frontal);
        rbCamBack = findViewById(R.id.rb_camara_trasera);
        buttonBack = findViewById(R.id.back_button);
        buttonSave = findViewById(R.id.btn_save);

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveConfig();
            }
        });
    }

    private void getSavedConfig(){
        SharedPreferences sharedPreferences = getApplicationContext().getSharedPreferences(getString(R.string.preference_file_key_config_data), Context.MODE_PRIVATE);
        String host = sharedPreferences.getString("host", null);
        String port = sharedPreferences.getString("port", null);
        String centro = sharedPreferences.getString("centro", null);
        int camera = sharedPreferences.getInt("camera", -1);

        if (host != null){
            etHost.setText(host);
        }
        if (port != null){
            etPort.setText(port);
        }
        if ( centro != null ) {
            etCentro.setText(centro);
        }
        if (camera != -1){
            if (camera == CAMERA_BACK){
                rbCamBack.setChecked(true);
                rbCamFront.setChecked(false);
            } else if (camera == CAMERA_FRONT){
                rbCamBack.setChecked(false);
                rbCamFront.setChecked(true);
            }
        }
    }

    private boolean checkFields(){
        if (etHost.getText().length() == 0){
            inputLayoutHost.setError("¡Host no puede estar vacío!");
            etHost.setFocusable(true);
            return false;
        }
        if (etPort.getText().length() == 0){
            inputLayoutPort.setError("¡Puerto no puede estar vacío!");
            etPort.setFocusable(true);
            return false;
        }
        if ( etCentro.getText().length() == 0 ) {
            inputLayoutCentro.setError("!Centro no puede estar vacio!");
            etCentro.setFocusable(true);
            return false;
        }
        if (rbCamBack.isChecked()){
            selectedCamera = CAMERA_BACK;
        } else if (rbCamFront.isChecked()){
            selectedCamera = CAMERA_FRONT;
        }
        return true;
    }

    private void saveConfig(){
        if (checkFields()) {
            String host = etHost.getText().toString();
            String port = etPort.getText().toString();
            String centro = etCentro.getText().toString();
            SharedPreferences sharedPreferences = getApplicationContext().getSharedPreferences(getString(R.string.preference_file_key_config_data), Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("host", host);
            editor.putString("port", port);
            editor.putString("centro", centro);
            editor.putInt("camera", selectedCamera);
            editor.commit();
            finish();
        }
    }
}
