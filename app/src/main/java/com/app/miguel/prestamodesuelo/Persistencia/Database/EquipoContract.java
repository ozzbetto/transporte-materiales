package com.app.miguel.prestamodesuelo.Persistencia.Database;

import android.provider.BaseColumns;

public class EquipoContract {
    public EquipoContract() {}

    public static class EquipoEntry implements BaseColumns {
        public static final String TABLE_NAME = "equipos";

        public static final String _ID = BaseColumns._ID;
        public static final String CODE = "code";
        public static final String NAME = "name";
        public static final String PROVEEDOR = "proveedor";
        public static final String PROVEEDORNOMBRE = "proveedor_nombre";
        public static final String CHOFER = "chofer";
        public static final String CAPACIDAD = "capacidad";
        public static final String CHAPA = "chapa";

    }
}
