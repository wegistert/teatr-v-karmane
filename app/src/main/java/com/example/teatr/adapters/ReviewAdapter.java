package com.example.teatr.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teatr.R;
import com.example.teatr.models.Review;

import java.util.List;
import java.util.Locale;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private final List<Review> reviews;

    public ReviewAdapter(List<Review> reviews) {
        this.reviews = reviews;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = reviews.get(position);
        holder.tvRating.setText(String.format(Locale.ROOT, "★ %d/5", review.getRating()));
        holder.tvComment.setText(isBlank(review.getComment())
                ? "Без текста"
                : review.getComment());
    }

    @Override
    public int getItemCount() {
        return reviews.size();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView tvRating, tvComment;

        ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRating = itemView.findViewById(R.id.tv_review_rating);
            tvComment = itemView.findViewById(R.id.tv_review_comment);
        }
    }
}
