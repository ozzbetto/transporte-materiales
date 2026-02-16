package com.app.miguel.prestamodesuelo.UserSettings;

import android.location.Location;
import com.app.miguel.prestamodesuelo.Persistencia.Configuracion;
import com.app.miguel.prestamodesuelo.Persistencia.User;
import com.app.miguel.prestamodesuelo.Persistencia.ZonaObra;

import org.json.JSONObject;

import java.io.File;
import java.util.List;

public final class SessionManager {

    private static SessionManager sInstance;
    private List<SyncData> syncDataList;
    private User loggedUser = new User();
    private ZonaObra zonaObra = new ZonaObra();
    private Configuracion configuracion = new Configuracion();
    private File photoFile;
    private String photoPath;
    private String vehicleId;
    private Location location;
    private String sessionAction;
    private JSONObject qrData;


    private SessionManager(){

    }

    public static SessionManager getsInstance(){
        if (sInstance == null){
            sInstance = new SessionManager();
        }
        return sInstance;
    }

    public static void setsInstance(SessionManager sInstance) {
        SessionManager.sInstance = sInstance;
    }

    public static void clearSession(){
        sInstance = null;
    }

    public List<SyncData> getSyncDataList() {
        return syncDataList;
    }

    public void setSyncDataList(List<SyncData> syncDataList) {
        this.syncDataList = syncDataList;
    }

    public User getLoggedUser() {
        return loggedUser;
    }

    public void setLoggedUser(User loggedUser) {
        this.loggedUser = loggedUser;
    }

    public File getPhotoFile() {
        return photoFile;
    }

    public void setPhotoFile(File photoFile) {
        this.photoFile = photoFile;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public void clearPhoto(){
        this.photoFile = null;
        this.photoPath = null;
    }

    public Configuracion getConfiguracion() {
        return configuracion;
    }

    public void setConfiguracion(Configuracion configuracion) {
        this.configuracion = configuracion;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(String vehicleId) {
        this.vehicleId = vehicleId;
    }

    public ZonaObra getZonaObra() {
        return zonaObra;
    }

    public void setZonaObra(ZonaObra zonaObra) {
        this.zonaObra = zonaObra;
    }

    public String getSessionAction() {
        return sessionAction;
    }

    public void setSessionAction(String sessionAction) {
        this.sessionAction = sessionAction;
    }

    public JSONObject getQrData() { return qrData; }

    public void setQrData(JSONObject qrData) { this.qrData = qrData; }
}
