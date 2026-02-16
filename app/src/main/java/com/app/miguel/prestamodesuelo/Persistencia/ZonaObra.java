package com.app.miguel.prestamodesuelo.Persistencia;

import com.google.gson.annotations.SerializedName;

public class ZonaObra {

    @SerializedName("Owner")
    private String owner;
    @SerializedName("DistanceToRoute")
    private int distanceToRoute;
    @SerializedName("Code")
    private String code;
    @SerializedName("RouteProgresiveExit")
    private int routeProgresiveExit;
    @SerializedName("Name")
    private String name;

    public ZonaObra() {}

    public ZonaObra(String owner, int distanceToRoute, String code, int routeProgresiveExit, String name) {
        this.owner = owner;
        this.distanceToRoute = distanceToRoute;
        this.code = code;
        this.routeProgresiveExit = routeProgresiveExit;
        this.name = name;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public int getDistanceToRoute() {
        return distanceToRoute;
    }

    public void setDistanceToRoute(int distanceToRoute) {
        this.distanceToRoute = distanceToRoute;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getRouteProgresiveExit() {
        return routeProgresiveExit;
    }

    public void setRouteProgresiveExit(int routeProgresiveExit) {
        this.routeProgresiveExit = routeProgresiveExit;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
