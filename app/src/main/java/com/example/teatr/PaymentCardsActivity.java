package com.example.teatr;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class PaymentCardsActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_PAYMENT_CARDS = "payment_cards";

    private LinearLayout cardsContainer;
    private TextView emptyView;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_cards);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        cardsContainer = findViewById(R.id.cards_container);
        emptyView = findViewById(R.id.tv_empty_cards);
        Button addCardButton = findViewById(R.id.btn_add_card);

        addCardButton.setOnClickListener(v -> showAddCardDialog());
        renderCards();
    }

    private void showAddCardDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_card, null);
        TextInputEditText nameInput = dialogView.findViewById(R.id.et_card_name);
        TextInputEditText numberInput = dialogView.findViewById(R.id.et_card_number);

        new AlertDialog.Builder(this)
                .setTitle("Новая карта")
                .setView(dialogView)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String name = safeText(nameInput);
                    String number = safeText(numberInput);

                    if (name.isEmpty() || number.length() < 4) {
                        Toast.makeText(this, "Заполните название и номер карты", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    addCard(name, number);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private String safeText(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private void addCard(String name, String number) {
        JSONArray cards = loadCards();
        JSONObject card = new JSONObject();

        try {
            card.put("name", name);
            card.put("number", maskCardNumber(number));
            cards.put(card);
            prefs.edit().putString(KEY_PAYMENT_CARDS, cards.toString()).apply();
            renderCards();
            Toast.makeText(this, "Карта добавлена", Toast.LENGTH_SHORT).show();
        } catch (JSONException e) {
            Toast.makeText(this, "Не удалось сохранить карту", Toast.LENGTH_SHORT).show();
        }
    }

    private String maskCardNumber(String number) {
        String digits = number.replaceAll("\\D", "");
        if (digits.length() < 4) {
            return "****";
        }
        return "**** **** **** " + digits.substring(digits.length() - 4);
    }

    private JSONArray loadCards() {
        String raw = prefs.getString(KEY_PAYMENT_CARDS, "[]");
        try {
            return new JSONArray(raw);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    private void renderCards() {
        JSONArray cards = loadCards();
        cardsContainer.removeAllViews();
        emptyView.setVisibility(cards.length() == 0 ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < cards.length(); i++) {
            try {
                JSONObject card = cards.getJSONObject(i);
                View itemView = inflater.inflate(R.layout.item_payment_card, cardsContainer, false);
                TextView title = itemView.findViewById(R.id.tv_card_title);
                TextView subtitle = itemView.findViewById(R.id.tv_card_subtitle);
                Button deleteButton = itemView.findViewById(R.id.btn_delete_card);

                title.setText(card.optString("name", "Карта"));
                subtitle.setText(card.optString("number", "****"));

                final int index = i;
                deleteButton.setOnClickListener(v -> deleteCard(index));
                cardsContainer.addView(itemView);
            } catch (JSONException ignored) {
            }
        }
    }

    private void deleteCard(int index) {
        JSONArray cards = loadCards();
        JSONArray updated = new JSONArray();

        for (int i = 0; i < cards.length(); i++) {
            if (i == index) {
                continue;
            }
            updated.put(cards.opt(i));
        }

        prefs.edit().putString(KEY_PAYMENT_CARDS, updated.toString()).apply();
        renderCards();
        Toast.makeText(this, "Карта удалена", Toast.LENGTH_SHORT).show();
    }
}
