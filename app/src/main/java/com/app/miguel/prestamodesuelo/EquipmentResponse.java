package com.app.miguel.prestamodesuelo;

import com.google.gson.annotations.SerializedName;

public class EquipmentResponse {

    @SerializedName("resultado")
    private boolean resultado;
    @SerializedName("mensaje")
    private String mensaje;
    @SerializedName("id")
    private String id;

    public EquipmentResponse(boolean resultado, String mensaje, String id) {
        this.resultado = resultado;
        this.mensaje = mensaje;
        this.id = id;
    }

    public boolean isResultado() {
        return resultado;
    }

    public void setResultado(boolean resultado) {
        this.resultado = resultado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
