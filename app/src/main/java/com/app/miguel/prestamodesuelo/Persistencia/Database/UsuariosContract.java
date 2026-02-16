package com.app.miguel.prestamodesuelo.Persistencia.Database;

import android.provider.BaseColumns;

public class UsuariosContract {

    private UsuariosContract() {
    }

    public static class UsuarioEntry implements BaseColumns {
        public static final String TABLE_NAME = "usuarios";

        public static final String _ID = BaseColumns._ID;
        public static final String NOMBRE = "nombre";
        public static final String QRCARD = "qr_card";
        public static final String OPERADOR = "operador";
        public static final String USER = "user";
        public static final String PASSWORD = "password";
        public static final String CARGA = "carga";
        public static final String DESCARGA = "descarga";

    }

}
