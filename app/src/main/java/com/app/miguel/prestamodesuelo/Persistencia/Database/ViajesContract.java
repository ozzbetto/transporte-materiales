package com.app.miguel.prestamodesuelo.Persistencia.Database;

import android.provider.BaseColumns;

public class ViajesContract {

    public ViajesContract() {}

    public static class ViajeEntry implements BaseColumns {
        public static final String TABLE_NAME = "viajes";

        public static final String _ID = BaseColumns._ID;
        public static final String SYNC_ID = "sync_id";
        public static final String VIAJE_ID = "viaje_id";
        public static final String TIPO_VIAJE = "tipo_viaje";
        public static final String TIPO_RECEPCION = "tipo_recepcion";
        public static final String DEVICE_ID = "android_id";
        public static final String TRANS_DATE = "trans_date";
        public static final String TRANS_TIME = "trans_time";
        public static final String USER_ID = "user_id";
        public static final String EQUIPMENT_ID = "equipment_id";
        public static final String EQUIPMENT_NAME = "equipment_name";
        public static final String ITEM_OBRA_ID = "item_obra_id";
        public static final String ITEM_OBRA_NAME = "item_obra_name";
        public static final String PROGRESIVA = "progresiva";
        public static final String PROGRESIVA_CARGA = "progresiva_carga";
        public static final String ZONE_ID = "zone_id";
        public static final String ZONE_NAME = "zone_name";
        public static final String LATITUDE = "latitude";
        public static final String LONGITUDE = "longitude";
        public static final String ROTACION_PHOTO = "rotacion";
        public static final String PHOTO = "photo";
        public static final String ARTICULO = "articulo";
        public static final String CANTIDAD = "cantidad";
        public static final String NRO_TICKET = "nro_ticket";
        public static final String ID_PESAJE = "id_pesaje";
        public static final String ERROR_MESSAGE = "error_message";
        public static final String COMMENT = "comment";
    }
}
