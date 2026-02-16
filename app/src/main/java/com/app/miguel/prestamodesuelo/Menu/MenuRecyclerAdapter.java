package com.app.miguel.prestamodesuelo.Menu;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.design.widget.Snackbar;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.app.miguel.prestamodesuelo.*;
import com.app.miguel.prestamodesuelo.Persistencia.Database.EquipoContract;
import com.app.miguel.prestamodesuelo.Persistencia.Database.ItemObraContract;
import com.app.miguel.prestamodesuelo.Persistencia.Reportes.ReportsActivity;
import org.json.JSONArray;

import java.util.ArrayList;

public class MenuRecyclerAdapter extends RecyclerView.Adapter<MenuItemHolder> {

    private Context context;
    private ArrayList<MenuItem> menuItems;
    private HomeActivity homeActivity;

    public MenuRecyclerAdapter(Context context, ArrayList<MenuItem> menuItems){
        this.context = context;
        this.menuItems = menuItems;
        this.homeActivity = (HomeActivity) context;
    }

    @NonNull
    @Override
    public MenuItemHolder onCreateViewHolder(@NonNull final ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(context).inflate(R.layout.menu_card, viewGroup, false);
        MenuItemHolder holder = new MenuItemHolder(view, new MenuItemHolder.MyClickListener() {
            @Override
            public void onClickAction(int position) {
                MenuItem menuItem = menuItems.get(position);
                Intent intent;
                Bundle bundle = new Bundle();
                switch (menuItem.getTitle()){
                    case "Carga":
                        if (checkNecesaryData("Carga")) {
                            intent = new Intent(context, BaseActivity.class);
                            bundle.putString("ciclo", "prestamo");
                            intent.putExtras(bundle);
                            context.startActivity(intent);
                        } else {
                            showSnackbar("Necesita sincronizar datos para acceder a esta opción.", "error");
                        }
                        break;
                    case "Recepción":
                        if (checkNecesaryData("Recepción")) {
                            intent = new Intent(context, BaseActivity.class);
                            bundle.putString("ciclo", "recepcion");
                            intent.putExtras(bundle);
                            context.startActivity(intent);
                        } else {
                            showSnackbar("Necesita sincronizar datos para acceder a esta opción.", "error");
                        }
                        break;
                    case "Reportes":
                        if (checkNecesaryData("Reportes")) {
                            intent = new Intent(context, ReportsActivity.class);
                            context.startActivity(intent);
                        } else {
                            showSnackbar("Necesita sincronizar datos para acceder a esta opción.", "error");
                        }
                        break;
                    case "Salir":
                        intent = new Intent(context, LoginActivity.class);
                        context.startActivity(intent);
                        homeActivity.finish();
                        break;
                }
            }
        });
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull MenuItemHolder menuItemHolder, int position) {
        MenuItem menuItem = menuItems.get(position);
        menuItemHolder.setMenuDetails(menuItem);
    }

    @Override
    public int getItemCount() {
        return menuItems.size();
    }

    private boolean checkNecesaryData(String opcion){
        String query;
        JSONArray jsonArray, jsonArray1;
        switch (opcion){
            case "Carga":
                query = "select * from " + EquipoContract.EquipoEntry.TABLE_NAME;
                jsonArray = Utils.getRegistroTablas(homeActivity, query, null);
                if (jsonArray == null) {
                    return false;
                }
                break;
            case "Recepción":
                query = "select * from " + EquipoContract.EquipoEntry.TABLE_NAME;
                jsonArray = Utils.getRegistroTablas(homeActivity, query, null);
                query = "select * from " + ItemObraContract.ItemObraEntry.TABLE_NAME;
                jsonArray1 = Utils.getRegistroTablas(homeActivity, query, null);
                if (jsonArray == null || jsonArray1 == null) {
                    return false;
                }
                break;
            case "Reportes":
                query = "select * from " + EquipoContract.EquipoEntry.TABLE_NAME;
                jsonArray = Utils.getRegistroTablas(homeActivity, query, null);
                query = "select * from " + ItemObraContract.ItemObraEntry.TABLE_NAME;
                jsonArray1 = Utils.getRegistroTablas(homeActivity, query, null);
                if (jsonArray == null || jsonArray1 == null) {
                    return false;
                }
                break;
        }
        return true;
    }

    private void showSnackbar(String message, String type){
        int backgroundColor, textColor, duration;
        if (type == null) type = "";
        switch (type){
            case "error":
                backgroundColor = ContextCompat.getColor(homeActivity, R.color.warning);
                duration = Snackbar.LENGTH_LONG;
                textColor = ContextCompat.getColor(homeActivity, R.color.white);
                break;
            case "warning":
                backgroundColor = ContextCompat.getColor(homeActivity, R.color.sand);
                duration = Snackbar.LENGTH_LONG;
                textColor = ContextCompat.getColor(homeActivity, R.color.white);
                break;

            default:
                backgroundColor = ContextCompat.getColor(homeActivity, R.color.colorPrimaryDark);
                duration = Snackbar.LENGTH_SHORT;
                textColor = ContextCompat.getColor(homeActivity, R.color.white);
                break;
        }
        Snackbar snackbar = Snackbar.make(homeActivity.findViewById(R.id.rl_main), message, duration);
        View snackView = snackbar.getView();
        snackView.setBackgroundColor(backgroundColor);
        snackbar.show();
    }
}
