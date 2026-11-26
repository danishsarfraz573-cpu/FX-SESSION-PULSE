package com.basics.sessionpulse;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.time.DayOfWeek;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class MainActivity extends AppCompatActivity {

    Handler handler = new Handler(Looper.getMainLooper());
    DateTimeFormatter format = DateTimeFormatter.ofPattern("HH:mm:ss");

    TextView sydneyTime, sydneyStatus;
    TextView tokyoTime, tokyoStatus;
    TextView londonTime, londonStatus;
    TextView newYorkTime, newYorkStatus;
    TextView overlapBanner;

    // This code runs again and again, every 1 second
    Runnable ticker = new Runnable() {
        @Override
        public void run() {
            updateAll();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Connect each variable to its view in the XML file
        sydneyTime = findViewById(R.id.sydneyTime);
        sydneyStatus = findViewById(R.id.sydneyStatus);
        tokyoTime = findViewById(R.id.tokyoTime);
        tokyoStatus = findViewById(R.id.tokyoStatus);
        londonTime = findViewById(R.id.londonTime);
        londonStatus = findViewById(R.id.londonStatus);
        newYorkTime = findViewById(R.id.newYorkTime);
        newYorkStatus = findViewById(R.id.newYorkStatus);
        overlapBanner = findViewById(R.id.overlapBanner);
    }

    // Updates all four markets and the overlap banner
    void updateAll() {
        showMarket("Australia/Sydney", 7, 16, sydneyTime, sydneyStatus);
        showMarket("Asia/Tokyo", 9, 18, tokyoTime, tokyoStatus);
        boolean londonOpen = showMarket("Europe/London", 8, 17, londonTime, londonStatus);
        boolean newYorkOpen = showMarket("America/New_York", 8, 17, newYorkTime, newYorkStatus);

        if (londonOpen && newYorkOpen) {
            overlapBanner.setVisibility(View.VISIBLE);
        } else {
            overlapBanner.setVisibility(View.GONE);
        }
    }

    // Shows the time and OPEN/CLOSED for one market.
    // Returns true if the market is open.
    boolean showMarket(String zoneName, int openHour, int closeHour,
                       TextView timeView, TextView statusView) {

        ZonedDateTime now = ZonedDateTime.now(ZoneId.of(zoneName));
        timeView.setText(now.format(format));

        DayOfWeek day = now.getDayOfWeek();
        boolean weekend = (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY);
        int hour = now.getHour();

        boolean open = !weekend && hour >= openHour && hour < closeHour;

        if (open) {
            statusView.setText("OPEN");
            statusView.setTextColor(Color.parseColor("#27500A"));
            statusView.setBackgroundColor(Color.parseColor("#EAF3DE"));
        } else {
            statusView.setText("CLOSED");
            statusView.setTextColor(Color.parseColor("#5F5E5A"));
            statusView.setBackgroundColor(Color.parseColor("#F1EFE8"));
        }
        return open;
    }

    // Start the clock when the screen appears
    @Override
    protected void onStart() {
        super.onStart();
        handler.post(ticker);
    }

    // Stop the clock when the screen is hidden (saves battery)
    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(ticker);
    }
}