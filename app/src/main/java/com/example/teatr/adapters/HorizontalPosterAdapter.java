package com.example.teatr.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.teatr.PlayDetailActivity;
import com.example.teatr.R;
import com.example.teatr.models.Play;

import java.util.List;

public class HorizontalPosterAdapter extends RecyclerView.Adapter<HorizontalPosterAdapter.ViewHolder> {

    private List<Play> plays;
    private Context context;

    public HorizontalPosterAdapter(List<Play> plays, Context context) {
        this.plays = plays;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_horizontal_poster, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Play play = plays.get(position);
        holder.tvTitle.setText(play.getTitle());

        // Загружаем изображение (пока заглушка, можно заменить на реальное из БД)
        // Если у вас есть поле imageUrl, используйте Glide:
        // Glide.with(context).load(play.getImageUrl()).placeholder(R.drawable.placeholder).into(holder.ivPoster);
        // Пока используем локальную заглушку
        holder.ivPoster.setImageResource(R.drawable.ic_placeholder_image);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, PlayDetailActivity.class);
            intent.putExtra("play_id", play.getId());
            intent.putExtra("play_title", play.getTitle());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return plays.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPoster;
        TextView tvTitle;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.iv_poster);
            tvTitle = itemView.findViewById(R.id.tv_title);
        }
    }
}
