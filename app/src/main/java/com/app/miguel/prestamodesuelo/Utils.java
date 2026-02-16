package com.app.miguel.prestamodesuelo;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.util.Base64;
import android.util.Log;
import com.app.miguel.prestamodesuelo.Persistencia.Database.DBHelper;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Utils {

    public static String imageToBase64(String path) {
        InputStream inputStream = null;
        ByteArrayOutputStream output = null;
        Bitmap bitmap = null;
        try {
            inputStream = new FileInputStream(path);
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 4;  // Reduce la resolución de la imagen para ahorrar memoria

            bitmap = BitmapFactory.decodeFile(path, opts);
            if (bitmap == null) {
                throw new FileNotFoundException("No se pudo decodificar la imagen en la ruta: " + path);
            }

            output = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, output);
            byte[] byteArrayImage = output.toByteArray();

            System.out.println("Tamaño de la imagen: " + byteArrayImage.length);

            // Compresión adaptativa
            while (byteArrayImage.length > 2* 1024 * 1024) { // Si la imagen es mayor a 1MB
                output.reset();
                bitmap = scale(bitmap, bitmap.getWidth() / 2.0, bitmap.getHeight() / 2.0);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, output);
                byteArrayImage = output.toByteArray();
                System.out.println("Tamaño de la imagen después de la compresión: " + byteArrayImage.length);
            }

            return Base64.encodeToString(byteArrayImage, Base64.DEFAULT);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return "";
        } finally {
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
                if (output != null) {
                    output.close();
                }
                if (bitmap != null) {
                    bitmap.recycle();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }



    public static Bitmap scale(Bitmap src, double newWidth, double newHeight) {
        // Obtener las dimensiones actuales de la imagen fuente
        float width = src.getWidth();
        float height = src.getHeight();

        // Crear una matriz para la transformación
        Matrix matrix = new Matrix();

        // Calcular las proporciones de escala para el ancho y el alto
        float scaleWidth = ((float) newWidth) / width;
        float scaleHeight = ((float) newHeight) / height;

        // Aplicar la escala a la matriz
        matrix.postScale(scaleWidth, scaleHeight);

        // Crear una nueva imagen escalada a partir de la imagen fuente y la matriz de transformación
        Bitmap scaledBitmap = Bitmap.createBitmap(src, 0, 0, (int) width, (int) height, matrix, true);

        // Reciclar la imagen fuente si ya no se necesita para liberar memoria
        if (src != scaledBitmap) {
            src.recycle();
        }

        // Devolver la nueva imagen escalada
        return scaledBitmap;
    }


    public static final String md5Hash(final String someString) {
        final String MD5 = "MD5";
        try {
            // Create MD5 Hash
            MessageDigest digest = java.security.MessageDigest
                    .getInstance(MD5);
            digest.update(someString.getBytes());
            byte messageDigest[] = digest.digest();

            // Create Hex String
            StringBuilder hexString = new StringBuilder();
            for (byte aMessageDigest : messageDigest) {
                String h = Integer.toHexString(0xFF & aMessageDigest);
                while (h.length() < 2)
                    h = "0" + h;
                hexString.append(h);
            }
            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return "";
    }

    public static JSONArray getRegistroTablas(Context context, String query, String[] args) {
        DBHelper dbHelper = new DBHelper(context);
        SQLiteDatabase database = null;
        Cursor cursor = null;
        JSONArray resultSet = new JSONArray();

        try {
            database = dbHelper.getReadableDatabase();
            cursor = database.rawQuery(query, args);

            if (cursor.getCount() > 0) {
                cursor.moveToFirst();
                while (!cursor.isAfterLast()) {
                    JSONObject rowObject = new JSONObject();
                    int totalColumn = cursor.getColumnCount();
                    for (int i = 0; i < totalColumn; i++) {
                        String columnName = cursor.getColumnName(i);
                        if (columnName != null) {
                            try {
                                switch (cursor.getType(i)) {
                                    case Cursor.FIELD_TYPE_INTEGER:
                                        rowObject.put(columnName, cursor.getInt(i));
                                        break;
                                    case Cursor.FIELD_TYPE_STRING:
                                        rowObject.put(columnName, cursor.getString(i));
                                        break;
                                    case Cursor.FIELD_TYPE_FLOAT:
                                        rowObject.put(columnName, cursor.getFloat(i));
                                        break;
                                    case Cursor.FIELD_TYPE_BLOB:
                                        rowObject.put(columnName, cursor.getBlob(i));
                                        break;
                                    case Cursor.FIELD_TYPE_NULL:
                                        rowObject.put(columnName, JSONObject.NULL);
                                        break;
                                    default:
                                        rowObject.put(columnName, "");
                                        break;
                                }
                            } catch (Exception e) {
                                Log.d("getRegistroTablas", "Error processing column " + columnName + ": " + e.getMessage());
                            }
                        }
                    }
                    resultSet.put(rowObject);
                    cursor.moveToNext();
                }
            }
        } catch (Exception e) {
            Log.e("getRegistroTablas", "Error: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (database != null) {
                database.close();
            }
        }

        Log.d("getRegistroTablas", resultSet.toString());
        return resultSet.length() > 0 ? resultSet : null;
    }


    public static boolean vaciarTabla(Context context, String nombreTabla) {
        boolean resultado;
        DBHelper dbHelper = new DBHelper(context);
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        try {
            database.execSQL("DELETE FROM " + nombreTabla);
            resultado = true;
        } catch (SQLException e) {
            resultado = false;
        }
        return resultado;
    }

    public static void scheduleTask(Context context) {
        Log.i("SyncAcarreo", "Creando tarea programada...");
        long minutes = 16;
        long periodic = 60000 * minutes;
        JobInfo.Builder builder = new JobInfo.Builder(0, new ComponentName(context, SyncService.class));
        builder.setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setRequiresDeviceIdle(false)
                .setPeriodic(periodic)
                .setPersisted(true)
                .setRequiresCharging(false);
        JobScheduler jobScheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        int result = jobScheduler.schedule(builder.build());
        if (result == JobScheduler.RESULT_SUCCESS) {
            Log.i("SyncAcarreo", "Tarea programada creada con exito");
        } else {
            Log.i("SyncAcarreo", "No se creo tarea programada");
        }
    }
}
