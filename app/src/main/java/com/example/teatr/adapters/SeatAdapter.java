package com.example.teatr.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teatr.R;
import com.example.teatr.models.Seat;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class SeatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_ROW_LABEL = 0;
    private static final int VIEW_TYPE_SEAT = 1;

    private final List<Seat> seats;
    private final Set<Long> selectedSeatIds;
    private final OnSeatClickListener listener;
    private final List<Object> displayItems = new ArrayList<>();

    public interface OnSeatClickListener {
        void onSeatClick(Seat seat);
    }

    public SeatAdapter(List<Seat> seats, Set<Long> selectedSeatIds, OnSeatClickListener listener) {
        this.seats = new ArrayList<>(seats);
        this.selectedSeatIds = selectedSeatIds;
        this.listener = listener;
        this.seats.sort(Comparator.comparingInt(Seat::getRowNum).thenComparingInt(Seat::getSeatNum));
        rebuildDisplayItems();
    }

    private void rebuildDisplayItems() {
        displayItems.clear();
        int currentRow = Integer.MIN_VALUE;
        for (Seat seat : seats) {
            if (seat.getRowNum() != currentRow) {
                currentRow = seat.getRowNum();
                displayItems.add(new RowLabelItem(currentRow));
            }
            displayItems.add(seat);
        }
    }

    @Override
    public int getItemViewType(int position) {
        return displayItems.get(position) instanceof RowLabelItem ? VIEW_TYPE_ROW_LABEL : VIEW_TYPE_SEAT;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_ROW_LABEL) {
            View view = inflater.inflate(R.layout.item_row_label, parent, false);
            return new RowLabelViewHolder(view);
        }
        View view = inflater.inflate(R.layout.item_seat, parent, false);
        return new SeatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object item = displayItems.get(position);
        if (holder instanceof RowLabelViewHolder) {
            RowLabelItem rowLabelItem = (RowLabelItem) item;
            ((RowLabelViewHolder) holder).tvRowLabel.setText(String.valueOf(rowLabelItem.rowNumber));
            return;
        }

        Seat seat = (Seat) item;
        SeatViewHolder seatHolder = (SeatViewHolder) holder;
        seatHolder.tvSeatNum.setText(String.valueOf(seat.getSeatNum()));

        if (seat.isBookedForThisSession()) {
            seatHolder.cardSeat.setCardBackgroundColor(seatHolder.itemView.getContext().getColor(R.color.seat_booked));
            seatHolder.tvSeatNum.setTextColor(seatHolder.itemView.getContext().getColor(R.color.white));
        } else if (selectedSeatIds.contains(seat.getId())) {
            seatHolder.cardSeat.setCardBackgroundColor(seatHolder.itemView.getContext().getColor(R.color.seat_selected));
            seatHolder.tvSeatNum.setTextColor(seatHolder.itemView.getContext().getColor(R.color.black));
        } else {
            seatHolder.cardSeat.setCardBackgroundColor(seatHolder.itemView.getContext().getColor(R.color.seat_free));
            seatHolder.tvSeatNum.setTextColor(seatHolder.itemView.getContext().getColor(R.color.black));
        }

        seatHolder.cardSeat.setOnClickListener(v -> listener.onSeatClick(seat));
    }

    @Override
    public int getItemCount() {
        return displayItems.size();
    }

    private static class RowLabelItem {
        private final int rowNumber;

        private RowLabelItem(int rowNumber) {
            this.rowNumber = rowNumber;
        }
    }

    static class SeatViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardSeat;
        TextView tvSeatNum;

        SeatViewHolder(@NonNull View itemView) {
            super(itemView);
            cardSeat = itemView.findViewById(R.id.card_seat);
            tvSeatNum = itemView.findViewById(R.id.tv_seat_number);
        }
    }

    static class RowLabelViewHolder extends RecyclerView.ViewHolder {
        TextView tvRowLabel;

        RowLabelViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRowLabel = itemView.findViewById(R.id.tv_row_label);
        }
    }
}
