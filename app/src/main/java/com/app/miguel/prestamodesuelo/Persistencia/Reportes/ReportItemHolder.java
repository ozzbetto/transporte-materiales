package com.app.miguel.prestamodesuelo.Persistencia.Reportes;

import android.support.annotation.NonNull;
import android.support.v7.widget.CardView;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.app.miguel.prestamodesuelo.Persistencia.Viajes;
import com.app.miguel.prestamodesuelo.R;

public class ReportItemHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

    TextView tvId;
    TextView tvFechaHora;
    TextView tvEquipo;
    TextView tvZona;
    TextView tvSyncID;
    ImageView iconTipoViaje;
    ImageView iconSync;
    CardView cardView;
    LinearLayout llContent;
    private MyClickListener listener;


    public ReportItemHolder(@NonNull View itemView, MyClickListener myClickListener) {
        super(itemView);
        tvId = itemView.findViewById(R.id.tv_id_viaje);
        tvFechaHora = itemView.findViewById(R.id.tv_fecha_hora);
        tvEquipo = itemView.findViewById(R.id.tv_equipo);
        tvZona = itemView.findViewById(R.id.tv_zona);
        tvSyncID = itemView.findViewById(R.id.tv_sync_id);
        iconTipoViaje = itemView.findViewById(R.id.item_type_icon);
        iconSync = itemView.findViewById(R.id.sync_success);
        cardView = itemView.findViewById(R.id.card_layout);
        llContent = itemView.findViewById(R.id.ll_content);
        this.listener = myClickListener;
        llContent.setOnClickListener(this);

    }

    public void setItemDetails(Viajes item){
        tvId.setText(item.getId());
        tvFechaHora.setText(item.getTransDate() + " " + item.getTransTime());
        tvEquipo.setText(item.getEquipmentName());
        tvZona.setText(item.getZoneName());
        tvSyncID.setText(item.getSyncID());
        if (item.getSyncID() != null && !item.getSyncID().isEmpty()){
            iconSync.setImageResource(R.drawable.ic_check);
        } else {
            iconSync.setImageResource(R.drawable.ic_warning);
        }
        if (item.getTipoViaje().equals("acarreo")){
            iconTipoViaje.setImageResource(R.drawable.ic_truck_load);
        } else {
            iconTipoViaje.setImageResource(R.drawable.ic_truck_unload);
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.ll_content:
                listener.onClickAction(this.getLayoutPosition());
        }
    }

    public interface MyClickListener {
        void onClickAction(int position);
    }
}
