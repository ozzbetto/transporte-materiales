package com.app.miguel.prestamodesuelo.Persistencia.Reportes;

public class ReportItem {

    private String tipo;
    private String id;
    private String nombreEquipo;
    private String fechaHora;
    private String zona;
    private String syncID;
    private boolean sync;

    public ReportItem() {}

    public ReportItem(String tipo, String id, String nombreEquipo, String fechaHora, String zona, String syncID, boolean sync) {
        this.tipo = tipo;
        this.id = id;
        this.nombreEquipo = nombreEquipo;
        this.fechaHora = fechaHora;
        this.zona = zona;
        this.syncID = syncID;
        this.sync = sync;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombreEquipo() {
        return nombreEquipo;
    }

    public void setNombreEquipo(String nombreEquipo) {
        this.nombreEquipo = nombreEquipo;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(String fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getZona() {
        return zona;
    }

    public void setZona(String zona) {
        this.zona = zona;
    }

    public boolean isSync() {
        return sync;
    }

    public void setSync(boolean sync) {
        this.sync = sync;
    }

    public String getSyncID() {
        return syncID;
    }

    public void setSyncID(String syncID) {
        this.syncID = syncID;
    }
}
