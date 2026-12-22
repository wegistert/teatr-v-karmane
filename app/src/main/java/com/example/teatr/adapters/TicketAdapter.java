package com.example.teatr.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teatr.R;
import com.example.teatr.models.Ticket;

import java.util.List;

public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.TicketViewHolder> {

    public interface OnTicketClickListener {
        void onTicketClick(Ticket ticket);
    }

    private final List<Ticket> tickets;
    private final OnTicketClickListener listener;

    public TicketAdapter(List<Ticket> tickets, OnTicketClickListener listener) {
        this.tickets = tickets;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TicketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ticket, parent, false);
        return new TicketViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TicketViewHolder holder, int position) {
        Ticket ticket = tickets.get(position);
        holder.tvTitle.setText(ticket.getPlayTitle());
        holder.tvGenre.setText(ticket.getPlayGenre());
        holder.tvDateTime.setText(com.example.teatr.SessionDate.display(ticket.getSessionDate()) + "   ·   " + ticket.getSessionTime());
        holder.tvSeat.setText("Ряд: " + ticket.getRowNum() + "  Место: " + ticket.getSeatNum());
        holder.tvPrice.setText(String.format(java.util.Locale.ROOT, "%.0f ₽", ticket.getPrice()));
        holder.tvStatus.setText(ticket.getStatus());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTicketClick(ticket);
            }
        });
    }

    @Override
    public int getItemCount() {
        return tickets.size();
    }

    static class TicketViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvGenre, tvDateTime, tvSeat, tvPrice, tvStatus;

        TicketViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvGenre = itemView.findViewById(R.id.tv_genre);
            tvDateTime = itemView.findViewById(R.id.tv_date_time);
            tvSeat = itemView.findViewById(R.id.tv_seat);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvStatus = itemView.findViewById(R.id.tv_status);
        }
    }
}
