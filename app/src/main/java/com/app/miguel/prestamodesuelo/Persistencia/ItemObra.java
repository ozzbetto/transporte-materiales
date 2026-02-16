package com.app.miguel.prestamodesuelo.Persistencia;

import com.google.gson.annotations.SerializedName;

public class ItemObra {

    @SerializedName("Code")
    private String id;
    @SerializedName("Name")
    private String nombreItem;

    private boolean checked = false;

    public ItemObra(String id, String nombreItem) {
        this.id = id;
        this.nombreItem = nombreItem;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombreItem() {
        return nombreItem;
    }

    public void setNombreItem(String nombreItem) {
        this.nombreItem = nombreItem;
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
    }
}
