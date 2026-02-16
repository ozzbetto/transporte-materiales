package com.app.miguel.prestamodesuelo.Persistencia;

import com.google.gson.annotations.SerializedName;

public class User {

    @SerializedName("Name")
    private String name;
    @SerializedName("User")
    private String user;
    @SerializedName("Password")
    private String password;
    @SerializedName("CanDoEquipmentMovementLoad")
    private boolean carga;
    @SerializedName("CanDoEquipmentMovementUnLoad")
    private boolean descarga;

    private int cargaInt;
    private int descargaInt;

    public User() {
    }

    public User(String name, String user, String password, boolean carga, boolean descarga) {
        this.name = name;
        this.user = user;
        this.password = password;
        this.carga = carga;
        this.descarga = descarga;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isCarga() {
        return carga;
    }

    public void setCarga(boolean carga) {
        this.carga = carga;
    }

    public boolean isDescarga() {
        return descarga;
    }

    public void setDescarga(boolean descarga) {
        this.descarga = descarga;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCargaInt() {
        return isCarga() ? 1 : 0;
    }

    public void setCargaInt(int cargaInt) {
        this.cargaInt = cargaInt;
    }

    public int getDescargaInt() {
        return isDescarga() ? 1 : 0;
    }

    public void setDescargaInt(int descargaInt) {
        this.descargaInt = descargaInt;
    }
}
