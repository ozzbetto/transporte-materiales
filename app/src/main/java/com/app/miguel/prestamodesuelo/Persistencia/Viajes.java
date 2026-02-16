package com.app.miguel.prestamodesuelo.Persistencia;

import com.google.gson.annotations.SerializedName;

public class Viajes {

    @SerializedName("id")
    private String id;
    @SerializedName("androidDevice")
    private String androidDevice;
    @SerializedName("TransDate")
    private String transDate;
    @SerializedName("TransTime")
    private String transTime;
    private String tipoViaje;
    @SerializedName("Type")
    private int tipoViajeInt;
    @SerializedName("User")
    private String user;
    @SerializedName("Equipment")
    private String equipmentId;
    private String equipmentName;
    @SerializedName("Zone")
    private String zoneId;
    private String zoneName;
    @SerializedName("Latitude")
    private Float latitude;
    @SerializedName("Longitude")
    private Float longitude;
    @SerializedName("Photo")
    private String photo;
    @SerializedName("ImageRotation")
    private int rotacion_foto;
    @SerializedName("Progresive")
    private float progresiva;
    @SerializedName("Label")
    private String itemObra;
    @SerializedName("ReceptionType")
    private int receptionType;
    @SerializedName("LoadProgresive")
    private float progresivaCarga;
    private String itemObraNombre;
    private String syncID;
    private String error;
    @SerializedName("Comment")
    private String comentario;

    @SerializedName("Articulo")
    private String articulo;
    @SerializedName("Cantidad")
    private float cantidad;
    @SerializedName("IdPesaje")
    private String idPesaje;
    @SerializedName("NroTicket")
    private String nroTicket;


    public Viajes() {}

    public Viajes(String id, String androidDevice, String transDate, String transTime, String tipoViaje, int tipoViajeInt, String user, String equipmentId, String equipmentName, String zoneId, String zoneName, Float latitude, Float longitude, String photo, float progresiva, String itemObra) {
        this.id = id;
        this.androidDevice = androidDevice;
        this.transDate = transDate;
        this.transTime = transTime;
        this.tipoViaje = tipoViaje;
        this.tipoViajeInt = tipoViajeInt;
        this.user = user;
        this.equipmentId = equipmentId;
        this.equipmentName = equipmentName;
        this.zoneId = zoneId;
        this.zoneName = zoneName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.photo = photo;
        this.progresiva = progresiva;
        this.itemObra = itemObra;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAndroidDevice() {
        return androidDevice;
    }

    public void setAndroidDevice(String androidDevice) {
        this.androidDevice = androidDevice;
    }

    public String getTransDate() {
        return transDate;
    }

    public void setTransDate(String transDate) {
        this.transDate = transDate;
    }

    public String getTransTime() {
        return transTime;
    }

    public void setTransTime(String transTime) {
        this.transTime = transTime;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(String equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getZoneId() {
        return zoneId;
    }

    public void setZoneId(String zoneId) {
        this.zoneId = zoneId;
    }

    public Float getLatitude() {
        return latitude;
    }

    public void setLatitude(Float latitude) {
        this.latitude = latitude;
    }

    public Float getLongitude() {
        return longitude;
    }

    public void setLongitude(Float longitude) {
        this.longitude = longitude;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getTipoViaje() {
        if (this.photo != null && !this.photo.isEmpty()){
            return "acarreo";
        } else {
            return "recepcion";
        }
    }

    public void setTipoViaje(String tipoViaje) {
        this.tipoViaje = tipoViaje;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }

    public String getZoneName() {
        return zoneName;
    }

    public void setZoneName(String zoneName) {
        this.zoneName = zoneName;
    }

    public String getSyncID() {
        return syncID;
    }

    public void setSyncID(String syncID) {
        this.syncID = syncID;
    }

    public float getProgresiva() {
        return progresiva;
    }

    public void setProgresiva(float progresiva) {
        this.progresiva = progresiva;
    }

    public String getItemObra() {
        return itemObra;
    }

    public void setItemObra(String itemObra) {
        this.itemObra = itemObra;
    }

    public String getItemObraNombre() {
        return itemObraNombre;
    }

    public void setItemObraNombre(String itemObraNombre) {
        this.itemObraNombre = itemObraNombre;
    }

    public int getRotacion_foto() {
        return rotacion_foto;
    }

    public void setRotacion_foto(int rotacion_foto) {
        this.rotacion_foto = rotacion_foto;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public int getReceptionType() {
        return receptionType;
    }

    public void setReceptionType(int receptionType) {
        this.receptionType = receptionType;
    }

    public float getProgresivaCarga() {
        return progresivaCarga;
    }

    public void setProgresivaCarga(float progresivaCarga) {
        this.progresivaCarga = progresivaCarga;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public void setArticulo(String articulo) { this.articulo = articulo; }
    public String getArticulo() { return this.articulo; }
    public void setCantidad(float cantidad) { this.cantidad = cantidad; }
    public float getCantidad() { return this.cantidad; }
    public void setIdPesaje(String idPesaje) { this.idPesaje = idPesaje; }
    public String getIdPesaje() {return this.idPesaje; }
    public void setNroTicket(String nroTicket) { this.nroTicket = nroTicket; }
    public String getNroTicket() { return this.nroTicket; }
}
