package com.app.miguel.prestamodesuelo;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.RequiresApi;
import android.support.v4.app.DialogFragment;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.util.Base64;
import android.util.Log;
import android.view.MenuItem;
import com.app.miguel.prestamodesuelo.Persistencia.Equipo;
import com.app.miguel.prestamodesuelo.Persistencia.ItemObra;
import com.app.miguel.prestamodesuelo.Persistencia.ZonaObra;
import com.app.miguel.prestamodesuelo.Prestamo.PrestamoScanQRFragment;
import com.app.miguel.prestamodesuelo.Recepcion.RecepcionScanQRFragment;
import com.app.miguel.prestamodesuelo.UserSettings.SessionManager;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class BaseActivity extends AppCompatActivity implements
        MessageDialogFragment.MessageDialogListener, LocationListener {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1414;
    private Equipo equipo;
    private String uriImagenEquipo;
    private File photoFile;
    private Bitmap bitmapEquipo;
    private String comentario;
    private String progresiva;
    private String progresivaCarga;
    private int tipoRecepcion = -1;
    private int tipoCarga = 1;
    private ItemObra itemObra;
    private Location currentLocation;
    private ZonaObra zonaPrestamo;
    private Double latitude;
    private Double longitude;
    private String photoBase64;
    private boolean safeToTakePicture = false;
    private float rotationAngle;

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_base);

        LocationManager locationManager = (LocationManager) this.getSystemService(LOCATION_SERVICE);
        int permissionCheck = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION);
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            currentLocation = locationManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER);
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 10, Float.valueOf(10), this, null);
            updateLocation(currentLocation);
        } else {
            this.requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        }

        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            if (bundle.getString("ciclo").equals("prestamo")) {
                Fragment fragment = new PrestamoScanQRFragment();
                String tag = fragment.getClass().getSimpleName();
                FragmentManager manager = getSupportFragmentManager();
                FragmentTransaction ft = manager.beginTransaction();
                ft.replace(R.id.container, fragment, tag);
                ft.commit();
            } else {
                Fragment fragment = new RecepcionScanQRFragment();
                String tag = fragment.getClass().getSimpleName();
                FragmentManager manager = getSupportFragmentManager();
                FragmentTransaction ft = manager.beginTransaction();
                ft.replace(R.id.container, fragment, tag);
                ft.commit();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onDestroy() {
        this.clearSession();
        super.onDestroy();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        for (int index = 0; index < permissions.length; index++) {
            String value = permissions[index];
            if (value.equals(Manifest.permission.ACCESS_FINE_LOCATION) && grantResults[index] == PackageManager.PERMISSION_GRANTED) {

            }
        }
    }

    public Equipo getEquipo() {
        return equipo;
    }

    public void setEquipo(Equipo equipo) {
        this.equipo = equipo;
    }

    public String getUriImagenEquipo() {
        return uriImagenEquipo;
    }

    public void setUriImagenEquipo(String uriImagenEquipo) {
        this.uriImagenEquipo = uriImagenEquipo;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            // Respond to the action bar's Up/Home button
            case android.R.id.home:
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public Bitmap getBitmapEquipo() {
        return bitmapEquipo;
    }

    public void setBitmapEquipo(Bitmap bitmapEquipo) {
        this.bitmapEquipo = bitmapEquipo;
    }

    public File getPhotoFile() {
        return photoFile;
    }

    public void setPhotoFile(File photoFile) {
        this.photoFile = photoFile;
        SessionManager.getsInstance().setPhotoFile(photoFile);
    }

    public String getProgresiva() {
        return progresiva;
    }

    public void setProgresiva(String progresiva) {
        this.progresiva = progresiva;
    }

    public ItemObra getItemObra() {
        return itemObra;
    }

    public void setItemObra(ItemObra itemObra) {
        this.itemObra = itemObra;
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    public void saveLocation() {
        int permissionCheck = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION);
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {

//            updateLocation(mLastLocation);
        } else {
            this.requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public void showMessageDialog(String title, String message) {
        DialogFragment fragment = MessageDialogFragment.newInstance(title, message, this);
        fragment.show(this.getSupportFragmentManager(), title);
    }

    private void updateLocation(Location location) {
        Float zero = Float.valueOf(0);
//        if (location != null) {
        if (location != null && (location.getLatitude() != zero && location.getLongitude() != zero)) {
            setLatitude(location.getLatitude());
            setLongitude(location.getLongitude());
            SessionManager.getsInstance().setLocation(location);
            Log.e("updateLocation", "Latitud: " + location.getLatitude() + " Longitud: " + location.getLongitude());
        } else {
            showMessageDialog("Error", getString(R.string.ubicacion_error));
        }
    }

    @Override
    public void onDialogPositiveClick(DialogFragment dialog) {
        dialog.dismiss();
        finish();
    }

    @Override
    public void onLocationChanged(Location location) {
        if (currentLocation == null && location != null) {
            currentLocation = location;
            SessionManager.getsInstance().setLocation(location);
            updateLocation(location);
        }
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {

    }

    @Override
    public void onProviderEnabled(String provider) {

    }

    @Override
    public void onProviderDisabled(String provider) {

    }

    private boolean isDeviceOnline(Context context) {
        boolean isConnectionAvail = false;
        try {
            ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(CONNECTIVITY_SERVICE);
            NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
            return networkInfo.isConnected();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return isConnectionAvail;
    }


    public String getPhotoBase64() {
        return photoBase64;
    }

    public void setPhotoBase64(String photoBase64) {
        this.photoBase64 = photoBase64;
    }

    public void imageToBase64(File file) throws FileNotFoundException {
        InputStream inputStream = new FileInputStream(file);//You can get an inputStream using any IO API
        byte[] byteArrayImage;
        byte[] buffer = new byte[8192];
        int bytesRead;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        byteArrayImage = output.toByteArray();
        String encodedImage = Base64.encodeToString(byteArrayImage, Base64.DEFAULT);
        setPhotoBase64(encodedImage);
    }

    public void clearSession(){
        SessionManager.getsInstance().setVehicleId(null);
    }

    public boolean isSafeToTakePicture() {
        return safeToTakePicture;
    }

    public void setSafeToTakePicture(boolean safeToTakePicture) {
        this.safeToTakePicture = safeToTakePicture;
    }

    public float getRotationAngle() {
        return rotationAngle;
    }

    public void setRotationAngle(float rotationAngle) {
        this.rotationAngle = rotationAngle;
    }

    public String getProgresivaCarga() {
        return progresivaCarga;
    }

    public void setProgresivaCarga(String progresivaCarga) {
        this.progresivaCarga = progresivaCarga;
    }

    public int getTipoRecepcion() {
        return tipoRecepcion;
    }

    public void setTipoRecepcion(int tipoRecepcion) {
        this.tipoRecepcion = tipoRecepcion;
    }

    public int getTipoCarga() {
        return tipoCarga;
    }

    public void setTipoCarga(int tipoCarga) {
        this.tipoCarga = tipoCarga;
    }

    public ZonaObra getZonaPrestamo() {
        return zonaPrestamo;
    }

    public void setZonaPrestamo(ZonaObra zonaPrestamo) {
        this.zonaPrestamo = zonaPrestamo;
    }

    public String getDate(){
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String fecha = simpleDateFormat.format(new Date());
        return fecha;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }
}
