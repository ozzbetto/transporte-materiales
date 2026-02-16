package com.app.miguel.prestamodesuelo.Persistencia;

public class Configuracion {

    private String host;
    private String port;

    private String centro;
    private int camera;

    public Configuracion() {}

    public Configuracion(String host, String port, String centro, int camera) {
        this.host = host;
        this.port = port;
        this.centro = centro;
        this.camera = camera;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getPort() {
        return port;
    }

    public void setPort(String port) {
        this.port = port;
    }

    public int getCamera() {
        return camera;
    }

    public void setCamera(int camera) {
        this.camera = camera;
    }

    public String getCentro() { return centro; }

    public void setCentro(String centro) { this.centro = centro; }
}
