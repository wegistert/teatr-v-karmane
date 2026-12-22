package com.example.teatr;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.switchmaterial.SwitchMaterial;

public class NotificationsActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SwitchMaterial notificationsSwitch = findViewById(R.id.switch_notifications);
        LinearLayout notificationsContainer = findViewById(R.id.notifications_container);

        boolean enabled = prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
        notificationsSwitch.setChecked(enabled);
        notificationsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, isChecked).apply();
            Toast.makeText(
                    this,
                    isChecked ? "Уведомления включены" : "Уведомления выключены",
                    Toast.LENGTH_SHORT
            ).show();
        });

        addNotification(notificationsContainer,
                "Билет оформлен",
                "Ваш билет уже доступен в разделе \u00abБилеты\u00bb.");
        addNotification(notificationsContainer,
                "Новая афиша",
                "В приложении появились новые показы на эту неделю.");
        addNotification(notificationsContainer,
                "Напоминание",
                "Загляните в избранное: там вас ждут сохраненные спектакли.");
    }

    private void addNotification(LinearLayout container, String titleText, String bodyText) {
        View itemView = LayoutInflater.from(this).inflate(R.layout.item_notification, container, false);
        TextView title = itemView.findViewById(R.id.tv_notification_title);
        TextView body = itemView.findViewById(R.id.tv_notification_text);
        title.setText(titleText);
        body.setText(bodyText);
        container.addView(itemView);
    }
}
