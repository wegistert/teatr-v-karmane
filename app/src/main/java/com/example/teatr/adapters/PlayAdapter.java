package com.example.teatr.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teatr.R;
import com.example.teatr.models.Play;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class PlayAdapter extends RecyclerView.Adapter<PlayAdapter.PlayViewHolder> {

    private List<Play> plays;
    private OnPlayClickListener listener;

    public interface OnPlayClickListener {
        void onPlayClick(Play play);
    }

    public PlayAdapter(List<Play> plays, OnPlayClickListener listener) {
        this.plays = plays;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_play, parent, false);
        return new PlayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlayViewHolder holder, int position) {
        Play play = plays.get(position);
        holder.tvTitle.setText(play.getTitle());
        holder.tvGenre.setText(play.getGenre());
        holder.tvAge.setText(play.getAgeRestriction());
        holder.tvTheater.setText(emptyToDash(play.getTheaterName()));
        holder.tvSessionDate.setText(formatSessionDateTime(play));
        holder.tvRating.setText(formatRating(play));

        holder.itemView.setOnClickListener(v -> listener.onPlayClick(play));
    }

    @Override
    public int getItemCount() {
        return plays.size();
    }

    private String emptyToDash(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value;
    }

    private String formatRating(Play play) {
        if (play.getRatingCount() == 0) {
            return "★ Нет оценок";
        }
        return String.format(Locale.ROOT, "★ %.1f (%d)", play.getAverageRating(), play.getRatingCount());
    }

    private String formatSessionDateTime(Play play) {
        String date = play.getNearestSessionDate();
        String time = play.getNearestSessionTime();
        if (date == null || date.trim().isEmpty()) {
            return "-";
        }
        return formatDisplayDateTime(date, time);
    }

    private String formatDisplayDateTime(String date, String time) {
        String safeTime = time == null ? "" : time.trim();
        String normalizedTime = safeTime;
        if (normalizedTime.length() >= 5) {
            normalizedTime = normalizedTime.substring(0, 5);
        }

        try {
            SimpleDateFormat sourceFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
            SimpleDateFormat targetFormat = new SimpleDateFormat("d MMMM yyyy", new Locale("ru"));
            String formattedDate = targetFormat.format(sourceFormat.parse(date));
            if (normalizedTime.isEmpty()) {
                return formattedDate;
            }
            return normalizedTime + "\n" + formattedDate;
        } catch (ParseException e) {
            if (normalizedTime.isEmpty()) {
                return date;
            }
            return normalizedTime + "\n" + date;
        }
    }

    static class PlayViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvGenre, tvAge, tvTheater, tvSessionDate, tvRating;

        public PlayViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvRating = itemView.findViewById(R.id.tv_rating);
            tvGenre = itemView.findViewById(R.id.tv_genre);
            tvAge = itemView.findViewById(R.id.tv_age);
            tvTheater = itemView.findViewById(R.id.tv_theater);
            tvSessionDate = itemView.findViewById(R.id.tv_session_date);
        }
    }
}
