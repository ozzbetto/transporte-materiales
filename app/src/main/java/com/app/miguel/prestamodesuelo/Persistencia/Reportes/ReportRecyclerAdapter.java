package com.app.miguel.prestamodesuelo.Persistencia.Reportes;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.app.miguel.prestamodesuelo.Persistencia.Viajes;
import com.app.miguel.prestamodesuelo.R;

import java.util.ArrayList;

public class ReportRecyclerAdapter extends RecyclerView.Adapter<ReportItemHolder> {

    private Context context;
    private ArrayList<Viajes> reportItems;
    private ReportsActivity homeActivity;

    public ReportRecyclerAdapter(Context context, ArrayList<Viajes> reportItems) {
        this.context = context;
        this.reportItems = reportItems;
        this.homeActivity = (ReportsActivity) context;
    }

    @NonNull
    @Override
    public ReportItemHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(context).inflate(R.layout.report_item_v2, viewGroup, false);
        ReportItemHolder holder = new ReportItemHolder(view, new ReportItemHolder.MyClickListener() {
            @Override
            public void onClickAction(int position) {
                Viajes viaje = reportItems.get(position);
                homeActivity.setViaje(viaje);
                Fragment fragment = new ReportDetailFragment();
                String tag = fragment.getClass().getSimpleName();
                FragmentManager manager = homeActivity.getSupportFragmentManager();
                FragmentTransaction ft = manager.beginTransaction();
                ft.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.slide_in_left, R.anim.slide_out_right);
                ft.replace(R.id.container, fragment, tag);
                ft.addToBackStack(null);
                ft.commit();
            }
        });
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull ReportItemHolder reportItemHolder, int position) {
        Viajes viajes = reportItems.get(position);
        reportItemHolder.setItemDetails(viajes);
    }

    @Override
    public int getItemCount() {
        return reportItems.size();
    }
}
