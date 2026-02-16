package com.app.miguel.prestamodesuelo.UserSettings;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SyncDataDTO {

    @SerializedName("syncDataList")
    private List<SyncData> syncDataList;

    public SyncDataDTO(List<SyncData> syncDataList) {
        this.syncDataList = syncDataList;
    }

    public List<SyncData> getSyncDataList() {
        return syncDataList;
    }

    public void setSyncDataList(List<SyncData> syncDataList) {
        this.syncDataList = syncDataList;
    }
}
