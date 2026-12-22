package com.example.teatr.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teatr.PlayDetailActivity;
import com.example.teatr.R;

import java.util.List;

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.BannerViewHolder> {

    private List<Integer> imageResIds;
    private Context context;

    // Опционально: если хотите, чтобы по нажатию открывался конкретный спектакль
    private List<Long> playIds;
    private List<String> playTitles;

    // Конструктор без перехода (просто показываем картинки)
    public BannerAdapter(List<Integer> imageResIds, Context context) {
        this.imageResIds = imageResIds;
        this.context = context;
    }

    // Конструктор с переходом на детали спектакля
    public BannerAdapter(List<Integer> imageResIds, List<Long> playIds, List<String> playTitles, Context context) {
        this.imageResIds = imageResIds;
        this.playIds = playIds;
        this.playTitles = playTitles;
        this.context = context;
    }

    @NonNull
    @Override
    public BannerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_banner, parent, false);
        return new BannerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BannerViewHolder holder, int position) {
        holder.ivBanner.setImageResource(imageResIds.get(position));
        if (playIds != null && playTitles != null) {
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, PlayDetailActivity.class);
                intent.putExtra("play_id", playIds.get(position));
                intent.putExtra("play_title", playTitles.get(position));
                context.startActivity(intent);
            });
        }
    }

    @Override
    public int getItemCount() {
        return imageResIds.size();
    }

    static class BannerViewHolder extends RecyclerView.ViewHolder {
        ImageView ivBanner;
        public BannerViewHolder(@NonNull View itemView) {
            super(itemView);
            ivBanner = itemView.findViewById(R.id.iv_banner);
        }
    }
}
