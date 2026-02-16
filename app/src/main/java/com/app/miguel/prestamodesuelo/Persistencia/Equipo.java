package com.app.miguel.prestamodesuelo.Persistencia;

import com.google.gson.annotations.SerializedName;

public class Equipo {

    @SerializedName("Code")
    private String id;
    @SerializedName("Name")
    private String name;
    @SerializedName("Supplier")
    private String proveedor;
    @SerializedName("SupplierName")
    private String proveedorNombre;
    @SerializedName("Driver")
    private String chofer;
    @SerializedName("CapacidadM3")
    private Double capacidad;
    @SerializedName("Plate")
    private String chapa;

    private boolean checked = false;

    public Equipo(String id, String proveedor, String chofer, Double capacidad, String chapa, String name, String proveedorNombre) {
        this.id = id;
        this.proveedor = proveedor;
        this.chofer = chofer;
        this.capacidad = capacidad;
        this.chapa = chapa;
        this.name = name;
        this.proveedorNombre = proveedorNombre;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProveedor() {
        return proveedor;
    }

    public void setProveedor(String proveedor) {
        this.proveedor = proveedor;
    }

    public String getChofer() {
        return chofer;
    }

    public void setChofer(String chofer) {
        this.chofer = chofer;
    }

    public Double getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(Double capacidad) {
        this.capacidad = capacidad;
    }

    public String getChapa() {
        return chapa;
    }

    public void setChapa(String chapa) {
        this.chapa = chapa;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProveedorNombre() {
        return proveedorNombre;
    }

    public void setProveedorNombre(String proveedorNombre) {
        this.proveedorNombre = proveedorNombre;
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
    }
}
