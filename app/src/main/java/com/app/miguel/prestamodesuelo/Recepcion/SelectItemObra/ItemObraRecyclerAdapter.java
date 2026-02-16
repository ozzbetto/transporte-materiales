package com.app.miguel.prestamodesuelo.Recepcion.SelectItemObra;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.app.miguel.prestamodesuelo.Persistencia.ItemObra;
import com.app.miguel.prestamodesuelo.R;

import java.util.ArrayList;

public class ItemObraRecyclerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private Context context;
    private ArrayList<ItemObra> itemObraList;
    private SelectItemObraFragment selectItemObraFragment;
    private int rowIndex = -1;

    public ItemObraRecyclerAdapter(Context context, ArrayList<ItemObra> itemObraList, SelectItemObraFragment selectItemObraFragment) {
        this.context = context;
        this.itemObraList = itemObraList;
        this.selectItemObraFragment = selectItemObraFragment;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(this.context).inflate(R.layout.item_obra_list_item, viewGroup, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, final int position) {
        final ItemObra itemObra = itemObraList.get(position);
        final ViewHolder holder = (ViewHolder) viewHolder;

        holder.vTvCodigo.setText(itemObra.getId());
        holder.vTvNombre.setText(itemObra.getNombreItem());

        holder.vLinearLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rowIndex = position;
                notifyDataSetChanged();
            }
        });

        if (rowIndex == position) {
            if (itemObra.isChecked()) {
                holder.vLinearLayout.setBackgroundColor(context.getResources().getColor(R.color.white));
                holder.vTvCodigo.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
                holder.vTvNombre.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
                holder.vTvCodigoTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
                holder.vTvNombreTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));

                itemObra.setChecked(false);
                unselectItemsObra(null);
                selectItemObraFragment.setItemObraSelected(null);
            } else {
                holder.vLinearLayout.setBackgroundColor(context.getResources().getColor(R.color.colorPrimary));
                holder.vTvCodigo.setTextColor(context.getResources().getColor(R.color.white));
                holder.vTvNombre.setTextColor(context.getResources().getColor(R.color.white));
                holder.vTvCodigoTitle.setTextColor(context.getResources().getColor(R.color.white));
                holder.vTvNombreTitle.setTextColor(context.getResources().getColor(R.color.white));

                itemObra.setChecked(true);
                unselectItemsObra(itemObra);
                selectItemObraFragment.setItemObraSelected(itemObra);
            }
        } else {
            holder.vLinearLayout.setBackgroundColor(context.getResources().getColor(R.color.white));

            holder.vTvCodigo.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
            holder.vTvNombre.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
            holder.vTvCodigoTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
            holder.vTvNombreTitle.setTextColor(context.getResources().getColor(R.color.abc_primary_text_material_light));
        }
    }

    @Override
    public int getItemCount() {
        return itemObraList.size();
    }

    private void unselectItemsObra(ItemObra itemObra) {
        if (itemObra != null) {
            for (int index = 0; index < itemObraList.size(); index++) {
                if (!itemObraList.get(index).equals(itemObra)) {
                    itemObraList.get(index).setChecked(false);
                }
            }
        } else {
            for (int index = 0; index < itemObraList.size(); index++) {
                itemObraList.get(index).setChecked(false);
            }
        }
    }


    private static class ViewHolder extends RecyclerView.ViewHolder {

        private final LinearLayout vLinearLayout;
        private final TextView vTvCodigo;
        private final TextView vTvNombre;
        private final TextView vTvCodigoTitle;
        private final TextView vTvNombreTitle;

        public ViewHolder(View itemView) {
            super(itemView);
            vLinearLayout = itemView.findViewById(R.id.ll_content);
            vTvCodigo = itemView.findViewById(R.id.tv_identificador);
            vTvNombre = itemView.findViewById(R.id.tv_nombre);
            vTvCodigoTitle = itemView.findViewById(R.id.tv_identificador_title);
            vTvNombreTitle = itemView.findViewById(R.id.tv_nombre_title);
        }
    }
}
