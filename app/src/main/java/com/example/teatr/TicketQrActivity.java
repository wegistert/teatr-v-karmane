package com.example.teatr;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

public class TicketQrActivity extends AppCompatActivity {

    private static final String QR_BASE_URL = "TEATR:";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket_qr);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Электронный билет");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        ImageView qrView = findViewById(R.id.iv_qr);
        TextView titleView = findViewById(R.id.tv_qr_title);
        TextView detailsView = findViewById(R.id.tv_qr_details);
        TextView payloadView = findViewById(R.id.tv_qr_payload_hint);

        long bookingId = getIntent().getLongExtra("booking_id", -1L);
        String playTitle = getIntent().getStringExtra("play_title");
        String playGenre = getIntent().getStringExtra("play_genre");
        String sessionDate = getIntent().getStringExtra("session_date");
        String sessionTime = getIntent().getStringExtra("session_time");
        int rowNum = getIntent().getIntExtra("row_num", 0);
        int seatNum = getIntent().getIntExtra("seat_num", 0);
        double price = getIntent().getDoubleExtra("price", 0.0);
        String bookingDate = getIntent().getStringExtra("booking_date");
        String ticketToken = getIntent().getStringExtra("ticket_token");

        titleView.setText(playTitle);
        detailsView.setText(
                playGenre + "\n" +
                SessionDate.display(sessionDate) + "   ·   " + sessionTime + "\n" +
                "Ряд: " + rowNum + "  Место: " + seatNum + "\n" +
                "Стоимость: " + String.format(java.util.Locale.ROOT, "%.0f", price) + " ₽"
        );

        if (BuildConfig.DEMO && bookingId <= 0) {
            Toast.makeText(this, "Не удалось получить номер билета", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        String qrPayload = buildQrPayload(ticketToken, bookingId);
        if (BuildConfig.DEMO) {
            payloadView.setText("Демобилет  ·  Для входа в театр не действует");
            payloadView.setGravity(android.view.Gravity.CENTER);
        } else {
            payloadView.setVisibility(TextView.GONE);
        }

        try {
            qrView.setImageBitmap(generateQrBitmap(qrPayload, 800));
        } catch (WriterException e) {
            Toast.makeText(this, "Не удалось создать QR-код", Toast.LENGTH_SHORT).show();
        }
    }

    private String buildQrPayload(String ticketToken, long bookingId) {
        if (BuildConfig.DEMO) return com.example.teatr.demo.DemoTicket.payload(bookingId);
        if (ticketToken != null && !ticketToken.trim().isEmpty()) {
            return QR_BASE_URL + ticketToken.trim();
        }
        return QR_BASE_URL + "booking-" + bookingId;
    }

    private Bitmap generateQrBitmap(String payload, int size) throws WriterException {
        BitMatrix bitMatrix = new QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, size, size);
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565);
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
            }
        }
        return bitmap;
    }
}
