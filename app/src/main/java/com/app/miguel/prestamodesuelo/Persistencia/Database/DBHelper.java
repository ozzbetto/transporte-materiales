package com.app.miguel.prestamodesuelo.Persistencia.Database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import com.app.miguel.prestamodesuelo.Persistencia.Database.EquipoContract.EquipoEntry;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ItemObraContract.ItemObraEntry;
import com.app.miguel.prestamodesuelo.Persistencia.Database.UsuariosContract.UsuarioEntry;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ViajesContract.ViajeEntry;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ZonasObraContract.ZonaObraEntry;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "acarreo_suelo.db";
    public static final int DB_VERSION = 1;

    private static final String TEXT_TYPE = " TEXT";
    private static final String TEXT_TYPE_NN = " TEXT NOT NULL";
    private static final String INT_TYPE = " INTEGER";
    private static final String INT_TYPE_NN = " INTEGER NOT NULL";
    private static final String BLOB_TYPE = " BLOB";
    private static final String BLOB_TYPE_NN = " BLOB NOT NULL";
    private static final String REAL_TYPE = " REAL";
    private static final String REAL_TYPE_NN = " REAL NOT NULL";
    private static final String COMMA_SEP = ",";
    private static final String createTableStatement = "CREATE TABLE IF NOT EXISTS ";
    private static final String dropTableStatement = "DROP TABLE IF EXISTS ";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    //Tabla Usuarios;
    private final String DELETE_TABLE_USUARIOS =
            dropTableStatement + UsuarioEntry.TABLE_NAME;

    private final String CREATE_TABLE_USUARIOS =
            createTableStatement + UsuarioEntry.TABLE_NAME + " (" +
                    UsuarioEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    UsuarioEntry.NOMBRE + TEXT_TYPE + COMMA_SEP +
                    UsuarioEntry.USER + TEXT_TYPE_NN + COMMA_SEP +
                    UsuarioEntry.PASSWORD + TEXT_TYPE_NN + COMMA_SEP +
                    UsuarioEntry.CARGA + INT_TYPE_NN + COMMA_SEP +
                    UsuarioEntry.DESCARGA + INT_TYPE_NN + ");";


    //Tabla Equipos
    private final String DELETE_TABLE_EQUIPOS =
            dropTableStatement + EquipoEntry.TABLE_NAME;

    private final String CREATE_TABLE_EQUIPOS =
            createTableStatement + EquipoEntry.TABLE_NAME + " (" +
                    EquipoEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    EquipoEntry.CODE + TEXT_TYPE_NN + COMMA_SEP +
                    EquipoEntry.NAME + TEXT_TYPE + COMMA_SEP +
                    EquipoEntry.PROVEEDOR + TEXT_TYPE + COMMA_SEP +
                    EquipoEntry.PROVEEDORNOMBRE + TEXT_TYPE + COMMA_SEP +
                    EquipoEntry.CHOFER + TEXT_TYPE + COMMA_SEP +
                    EquipoEntry.CAPACIDAD + REAL_TYPE + COMMA_SEP +
                    EquipoEntry.CHAPA + INT_TYPE_NN + ");";

    //Tabla ZonasObra
    private final String DELETE_TABLE_ZONAS_OBRA =
            dropTableStatement + ZonaObraEntry.TABLE_NAME;

    private final String CREATE_TABLE_ZONAS_OBRA =
            createTableStatement + ZonaObraEntry.TABLE_NAME + " (" +
                    ZonaObraEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    ZonaObraEntry.OWNER + TEXT_TYPE + COMMA_SEP +
                    ZonaObraEntry.DISTANCE_TO_ROUTE + INT_TYPE + COMMA_SEP +
                    ZonaObraEntry.CODE + TEXT_TYPE_NN + COMMA_SEP +
                    ZonaObraEntry.ROUTE_PROGRESIVE_EXIT+ INT_TYPE + COMMA_SEP +
                    ZonaObraEntry.NAME + TEXT_TYPE + ");";

    //Tabla Viajes
    private final String DELETE_TABLE_VIAJES =
            dropTableStatement + ViajeEntry.TABLE_NAME;

    private final String CREATE_TABLE_VIAJES =
            createTableStatement + ViajeEntry.TABLE_NAME + " (" +
                    ViajeEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    ViajeEntry.VIAJE_ID + TEXT_TYPE_NN + COMMA_SEP +
                    ViajeEntry.SYNC_ID + TEXT_TYPE + COMMA_SEP +
                    ViajeEntry.TIPO_VIAJE + INT_TYPE_NN + COMMA_SEP +
                    ViajeEntry.TIPO_RECEPCION + INT_TYPE_NN + COMMA_SEP +
                    ViajeEntry.DEVICE_ID + TEXT_TYPE_NN + COMMA_SEP +
                    ViajeEntry.TRANS_DATE + TEXT_TYPE_NN + COMMA_SEP +
                    ViajeEntry.TRANS_TIME + TEXT_TYPE_NN + COMMA_SEP +
                    ViajeEntry.USER_ID + TEXT_TYPE_NN + COMMA_SEP +
                    ViajeEntry.EQUIPMENT_ID + TEXT_TYPE_NN + COMMA_SEP +
                    ViajeEntry.EQUIPMENT_NAME + TEXT_TYPE_NN + COMMA_SEP +
                    ViajeEntry.ITEM_OBRA_ID + TEXT_TYPE + COMMA_SEP +
                    ViajeEntry.ITEM_OBRA_NAME + TEXT_TYPE + COMMA_SEP +
                    ViajeEntry.PROGRESIVA + REAL_TYPE + COMMA_SEP +
                    ViajeEntry.PROGRESIVA_CARGA + REAL_TYPE + COMMA_SEP +
                    ViajeEntry.ZONE_ID + TEXT_TYPE + COMMA_SEP +
                    ViajeEntry.ZONE_NAME + TEXT_TYPE + COMMA_SEP +
                    ViajeEntry.LATITUDE + REAL_TYPE_NN + COMMA_SEP +
                    ViajeEntry.LONGITUDE + REAL_TYPE_NN + COMMA_SEP +
                    ViajeEntry.ROTACION_PHOTO + INT_TYPE + COMMA_SEP +
                    ViajeEntry.ARTICULO + TEXT_TYPE + COMMA_SEP +
                    ViajeEntry.CANTIDAD + REAL_TYPE + COMMA_SEP +
                    ViajeEntry.ID_PESAJE + TEXT_TYPE + COMMA_SEP +
                    ViajeEntry.NRO_TICKET + TEXT_TYPE + COMMA_SEP +
                    ViajeEntry.ERROR_MESSAGE + TEXT_TYPE + COMMA_SEP +
                    ViajeEntry.COMMENT + TEXT_TYPE + COMMA_SEP +
                    ViajeEntry.PHOTO + TEXT_TYPE + ");";

    //Tabla ItemObra
    private final String DELETE_TABLE_ITEM_OBRA =
            dropTableStatement + ViajeEntry.TABLE_NAME;

    private final String CREATE_TABLE_ITEM_OBRA =
            createTableStatement + ItemObraEntry.TABLE_NAME + " (" +
                    ItemObraEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    ItemObraEntry.CODE + TEXT_TYPE_NN + COMMA_SEP +
                    ItemObraEntry.NAME + TEXT_TYPE_NN + ");";

    @Override
    public void onCreate(SQLiteDatabase db) {
        String TAG = "onCreate DB";
        Log.e(TAG, CREATE_TABLE_USUARIOS);
        db.execSQL(CREATE_TABLE_USUARIOS);

        Log.e(TAG, CREATE_TABLE_EQUIPOS);
        db.execSQL(CREATE_TABLE_EQUIPOS);

        Log.e(TAG, CREATE_TABLE_VIAJES);
        db.execSQL(CREATE_TABLE_VIAJES);

        Log.e(TAG, CREATE_TABLE_ZONAS_OBRA);
        db.execSQL(CREATE_TABLE_ZONAS_OBRA);

        Log.e(TAG, CREATE_TABLE_ITEM_OBRA);
        db.execSQL(CREATE_TABLE_ITEM_OBRA);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        String TAG = "onUpgrade DB";
        Log.e(TAG, DELETE_TABLE_USUARIOS);
        db.execSQL(DELETE_TABLE_USUARIOS);

        Log.e(TAG, DELETE_TABLE_EQUIPOS);
        db.execSQL(DELETE_TABLE_EQUIPOS);

        Log.e(TAG, DELETE_TABLE_VIAJES);
        db.execSQL(DELETE_TABLE_VIAJES);

        Log.e(TAG, DELETE_TABLE_ZONAS_OBRA);
        db.execSQL(DELETE_TABLE_ZONAS_OBRA);

        Log.e(TAG, DELETE_TABLE_ITEM_OBRA);
        db.execSQL(DELETE_TABLE_ITEM_OBRA);

        onCreate(db);
    }
}
