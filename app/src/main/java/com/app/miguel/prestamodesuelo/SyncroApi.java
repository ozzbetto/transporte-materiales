package com.app.miguel.prestamodesuelo;

import com.google.gson.JsonElement;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Url;

public interface SyncroApi {

    @Headers("jwt_api: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIyMDIzMDYxNyIsIm5hbWUiOiJ3YWt0dSBlcnAiLCJpYXQiOjE1MTYyMzkwMjJ9.98bsMf9n6vd-NxGmqnh4MQheK84lD8BKVW_uLRPDCJ4")
    @POST(Endpoints.usersPath)
    Call<JsonElement> getUsers(@Body JsonElement body);

    @Headers("jwt_api: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIyMDIzMDYxNyIsIm5hbWUiOiJ3YWt0dSBlcnAiLCJpYXQiOjE1MTYyMzkwMjJ9.98bsMf9n6vd-NxGmqnh4MQheK84lD8BKVW_uLRPDCJ4")
    @POST(Endpoints.equipmentPath)
    Call<JsonElement> getEquipment(@Body JsonElement body);

    @Headers("jwt_api: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIyMDIzMDYxNyIsIm5hbWUiOiJ3YWt0dSBlcnAiLCJpYXQiOjE1MTYyMzkwMjJ9.98bsMf9n6vd-NxGmqnh4MQheK84lD8BKVW_uLRPDCJ4")
    @POST(Endpoints.itemObraPath)
    Call<JsonElement> getItemObra(@Body JsonElement body);

    @Headers("jwt_api: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIyMDIzMDYxNyIsIm5hbWUiOiJ3YWt0dSBlcnAiLCJpYXQiOjE1MTYyMzkwMjJ9.98bsMf9n6vd-NxGmqnh4MQheK84lD8BKVW_uLRPDCJ4")
    @POST(Endpoints.zonePath)
    Call<JsonElement> getZones(@Body JsonElement body);

    @Headers("jwt_api: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIyMDIzMDYxNyIsIm5hbWUiOiJ3YWt0dSBlcnAiLCJpYXQiOjE1MTYyMzkwMjJ9.98bsMf9n6vd-NxGmqnh4MQheK84lD8BKVW_uLRPDCJ4")
    @POST(Endpoints.tripsPath)
    Call<JsonElement> sendEquipmentMovement(@Body JsonElement body);
}
