package com.app.miguel.prestamodesuelo.Persistencia.Database;

import android.provider.BaseColumns;

public class ItemObraContract {

    public ItemObraContract() {}

    public static class ItemObraEntry implements BaseColumns{
        public static final String TABLE_NAME = "item_obra";

        public static final String _ID = BaseColumns._ID;
        public static final String CODE = "code";
        public static final String NAME = "name";
    }
}
