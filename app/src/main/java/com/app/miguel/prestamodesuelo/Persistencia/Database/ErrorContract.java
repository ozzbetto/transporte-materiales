package com.app.miguel.prestamodesuelo.Persistencia.Database;

import android.provider.BaseColumns;

public class ErrorContract {

    public ErrorContract() {}

    public static class ErrorEntry implements BaseColumns {
        public static final String TABLE_NAME = "errores";

        public static final String _ID = BaseColumns._ID;
        public static final String SERVICIO = "servicio";
        public static final String MENSAJE = "mensaje";
        public static final String MENSAJE_RAW = "mensaje_raw";
        public static final String FECHA = "fecha";
        public static final String HORA = "hora";
    }
}
