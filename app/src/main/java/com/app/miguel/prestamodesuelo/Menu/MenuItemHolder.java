package com.app.miguel.prestamodesuelo.Menu;

import android.graphics.drawable.Drawable;
import android.support.annotation.NonNull;
import android.support.v7.widget.CardView;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.app.miguel.prestamodesuelo.R;

public class MenuItemHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

    TextView tvTitle;
    ImageView icon;
    CardView cardView;
    LinearLayout llContent;
    private MyClickListener listener;

    public MenuItemHolder(@NonNull View itemView, MyClickListener myClickListener) {
        super(itemView);
        tvTitle = itemView.findViewById(R.id.menu_title);
        icon = itemView.findViewById(R.id.menu_icon);
        cardView = itemView.findViewById(R.id.card_layout);
        llContent = itemView.findViewById(R.id.ll_content);
        this.listener = myClickListener;
        llContent.setOnClickListener(this);
    }

    public void setMenuDetails(MenuItem menuItem){
        tvTitle.setText(menuItem.getTitle());
        icon.setBackground(menuItem.getIcon());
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
