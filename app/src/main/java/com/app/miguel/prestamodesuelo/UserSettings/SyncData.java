package com.app.miguel.prestamodesuelo.UserSettings;

public class SyncData {

    private String dataName;
    private boolean willSync = true;
    private String area;

    public SyncData(String dataName, boolean willSync, String area) {
        this.dataName = dataName;
        this.willSync = willSync;
        this.area = area;
    }

    public String getDataName() {
        return dataName;
    }

    public void setDataName(String dataName) {
        this.dataName = dataName;
    }

    public boolean isWillSync() {
        return willSync;
    }

    public void setWillSync(boolean willSync) {
        this.willSync = willSync;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }
}
