package com.app.miguel.prestamodesuelo.Persistencia.Database;

import android.provider.BaseColumns;

public class ZonasObraContract {

    public ZonasObraContract() {}

    public static class ZonaObraEntry implements BaseColumns {
        public static final String TABLE_NAME = "zona_obra";

        public static final String _ID = BaseColumns._ID;
        public static final String OWNER = "owner";
        public static final String DISTANCE_TO_ROUTE = "distance_to_route";
        public static final String CODE = "code";
        public static final String ROUTE_PROGRESIVE_EXIT = "route_progresive_exit";
        public static final String NAME = "name";

    }
}
