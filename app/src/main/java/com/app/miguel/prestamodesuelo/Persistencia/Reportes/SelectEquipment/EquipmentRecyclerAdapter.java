package com.app.miguel.prestamodesuelo.Persistencia.Reportes.SelectEquipment;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.app.miguel.prestamodesuelo.Persistencia.Equipo;
import com.app.miguel.prestamodesuelo.R;

import java.util.ArrayList;

public class EquipmentRecyclerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>{

    private Context context;
    private ArrayList<Equipo> equipoList;
    private SelectEquipmentFragment selectEquipmentFragment;
    private int rowIndex = -1;

    public EquipmentRecyclerAdapter(Context context, ArrayList<Equipo> equipoList, SelectEquipmentFragment selectEquipmentFragment) {
        this.context = context;
        this.equipoList = equipoList;
        this.selectEquipmentFragment = selectEquipmentFragment;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(this.context).inflate(R.layout.equipo_list_item, viewGroup, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, final int position) {
        final Equipo equipo = equipoList.get(position);
        final ViewHolder holder = (ViewHolder) viewHolder;

        holder.vTvCodigo.setText(equipo.getId());
        holder.vTvNombre.setText(equipo.getName());
        holder.vTvProveedor.setText(equipo.getProveedorNombre());
        holder.vTvChofer.setText(equipo.getChofer());
        holder.vTvCapacidad.setText(String.valueOf(equipo.getCapacidad()));
        holder.vTvChapa.setText(equipo.getChapa());

        holder.vLinearLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rowIndex = position;
                notifyDataSetChanged();
            }
        });
        if (rowIndex == position) {
            if (equipo.isChecked()) {
                holder.vLinearLayout.setBackgroundColor(context.getResources().getColor(R.color.white));
                holder.vTvCodigo.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
                holder.vTvNombre.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
                holder.vTvProveedor.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
                holder.vTvChofer.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
                holder.vTvCapacidad.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
                holder.vTvChapa.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
                holder.vTvCodigoTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
                holder.vTvNombreTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
                holder.vTvProveedorTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
                holder.vTvChoferTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
                holder.vTvCapacidadTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
                holder.vTvChapaTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));

                equipo.setChecked(false);
                unselectEquipos(null);
                selectEquipmentFragment.setEquipmentSelected(null);
            } else {
                holder.vLinearLayout.setBackgroundColor(context.getResources().getColor(R.color.colorPrimary));
                holder.vTvCodigo.setTextColor(context.getResources().getColor(R.color.white));
                holder.vTvNombre.setTextColor(context.getResources().getColor(R.color.white));
                holder.vTvProveedor.setTextColor(context.getResources().getColor(R.color.white));
                holder.vTvChofer.setTextColor(context.getResources().getColor(R.color.white));
                holder.vTvCapacidad.setTextColor(context.getResources().getColor(R.color.white));
                holder.vTvChapa.setTextColor(context.getResources().getColor(R.color.white));
                holder.vTvCodigoTitle.setTextColor(context.getResources().getColor(R.color.white));
                holder.vTvNombreTitle.setTextColor(context.getResources().getColor(R.color.white));
                holder.vTvProveedorTitle.setTextColor(context.getResources().getColor(R.color.white));
                holder.vTvChoferTitle.setTextColor(context.getResources().getColor(R.color.white));
                holder.vTvCapacidadTitle.setTextColor(context.getResources().getColor(R.color.white));
                holder.vTvChapaTitle.setTextColor(context.getResources().getColor(R.color.white));

                equipo.setChecked(true);
                unselectEquipos(equipo);
                selectEquipmentFragment.setEquipmentSelected(equipo);
            }
        } else {
            holder.vLinearLayout.setBackgroundColor(context.getResources().getColor(R.color.white));

            holder.vTvCodigo.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
            holder.vTvNombre.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
            holder.vTvProveedor.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
            holder.vTvChofer.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
            holder.vTvCapacidad.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
            holder.vTvChapa.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
            holder.vTvCodigoTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
            holder.vTvNombreTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
            holder.vTvProveedorTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
            holder.vTvChoferTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
            holder.vTvCapacidadTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
            holder.vTvChapaTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
        }
    }

    @Override
    public int getItemCount() {
        return equipoList.size();
    }

    private void unselectEquipos(Equipo equipo) {
        if (equipo != null) {
            for (int index = 0; index < equipoList.size(); index++) {
                if (!equipoList.get(index).equals(equipo)) {
                    equipoList.get(index).setChecked(false);
                }
            }
        } else {
            for (int index = 0; index < equipoList.size(); index++) {
                equipoList.get(index).setChecked(false);
            }
        }
    }

    private static class ViewHolder extends RecyclerView.ViewHolder {

        private final LinearLayout vLinearLayout;
        private final TextView vTvCodigo;
        private final TextView vTvNombre;
        private final TextView vTvProveedor;
        private final TextView vTvChofer;
        private final TextView vTvCapacidad;
        private final TextView vTvChapa;
        private final TextView vTvCodigoTitle;
        private final TextView vTvNombreTitle;
        private final TextView vTvProveedorTitle;
        private final TextView vTvChoferTitle;
        private final TextView vTvCapacidadTitle;
        private final TextView vTvChapaTitle;

        public ViewHolder(View itemView) {
            super(itemView);
            vLinearLayout = itemView.findViewById(R.id.ll_content);
            vTvCodigo = itemView.findViewById(R.id.tv_identificador);
            vTvNombre = itemView.findViewById(R.id.tv_nombre);
            vTvProveedor = itemView.findViewById(R.id.tv_proveedor);
            vTvChofer = itemView.findViewById(R.id.tv_chofer);
            vTvCapacidad = itemView.findViewById(R.id.tv_capacidad);
            vTvChapa = itemView.findViewById(R.id.tv_chapa);
            vTvCodigoTitle = itemView.findViewById(R.id.tv_identificador_title);
            vTvNombreTitle = itemView.findViewById(R.id.tv_nombre_title);
            vTvProveedorTitle = itemView.findViewById(R.id.tv_proveedor_title);
            vTvChoferTitle = itemView.findViewById(R.id.tv_chofer_title);
            vTvCapacidadTitle = itemView.findViewById(R.id.tv_capacidad_title);
            vTvChapaTitle = itemView.findViewById(R.id.tv_chapa_title);
        }
    }
}
