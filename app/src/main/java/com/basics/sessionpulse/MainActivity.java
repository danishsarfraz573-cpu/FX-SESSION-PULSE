
package com.basics.sessionpulse;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatActivity;

import java.time.DayOfWeek;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class MainActivity extends AppCompatActivity {

    // TextViews
    TextView sydneyTime, sydneyStatus;
    TextView tokyoTime, tokyoStatus;
    TextView londonTime, londonStatus;
    TextView newYorkTime, newYorkStatus;
    TextView overlapBanner;

    // Market objects
    Market sydney;
    Market tokyo;
    Market london;
    Market newYork;

    // Handler for automatic updates
    Handler handler = new Handler(Looper.getMainLooper());

    // Time format
    DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("hh:mm:ss a");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect Java with XML
        sydneyTime = findViewById(R.id.sydneyTime);
        sydneyStatus = findViewById(R.id.sydneyStatus);

        tokyoTime = findViewById(R.id.tokyoTime);
        tokyoStatus = findViewById(R.id.tokyoStatus);

        londonTime = findViewById(R.id.londonTime);
        londonStatus = findViewById(R.id.londonStatus);

        newYorkTime = findViewById(R.id.newYorkTime);
        newYorkStatus = findViewById(R.id.newYorkStatus);

        overlapBanner = findViewById(R.id.overlapBanner);

        // Create markets
        sydney = new Market(
                "Sydney",
                java.time.ZoneId.of("Australia/Sydney"),
                java.time.LocalTime.of(7, 0),
                java.time.LocalTime.of(16, 0)
        );

        tokyo = new Market(
                "Tokyo",
                java.time.ZoneId.of("Asia/Tokyo"),
                java.time.LocalTime.of(9, 0),
                java.time.LocalTime.of(18, 0)
        );

        london = new Market(
                "London",
                java.time.ZoneId.of("Europe/London"),
                java.time.LocalTime.of(8, 0),
                java.time.LocalTime.of(17, 0)
        );

        newYork = new Market(
                "New York",
                java.time.ZoneId.of("America/New_York"),
                java.time.LocalTime.of(8, 0),
                java.time.LocalTime.of(17, 0)
        );

        // Update market information
        updateMarkets();

        // Update time every second
        handler.postDelayed(updateRunnable, 1000);
    }

    // This method updates all market times and statuses
    private void updateMarkets() {

        updateMarket(sydney, sydneyTime, sydneyStatus);
        updateMarket(tokyo, tokyoTime, tokyoStatus);
        updateMarket(london, londonTime, londonStatus);
        updateMarket(newYork, newYorkTime, newYorkStatus);

        // Check London and New York overlap
        boolean londonOpen = isMarketOpen(london);
        boolean newYorkOpen = isMarketOpen(newYork);

        if (londonOpen && newYorkOpen) {
            overlapBanner.setVisibility(View.VISIBLE);
        } else {
            overlapBanner.setVisibility(View.GONE);
        }
    }

    // This method displays time and status of one market
    private void updateMarket(
            Market market,
            TextView timeText,
            TextView statusText) {

        ZonedDateTime currentTime =
                ZonedDateTime.now(market.getZoneId());

        timeText.setText(currentTime.format(formatter));

        if (isMarketOpen(market)) {
            statusText.setText("OPEN");
            statusText.setTextColor(Color.parseColor("#008000"));
        } else {
            statusText.setText("CLOSED");
            statusText.setTextColor(Color.RED);
        }
    }

    // This method checks whether a market is open
    private boolean isMarketOpen(Market market) {

        ZonedDateTime currentTime =
                ZonedDateTime.now(market.getZoneId());

        DayOfWeek day = currentTime.getDayOfWeek();

        // Forex market is closed on Saturday and Sunday
        if (day == DayOfWeek.SATURDAY ||
                day == DayOfWeek.SUNDAY) {
            return false;
        }

        java.time.LocalTime time = currentTime.toLocalTime();

        return !time.isBefore(market.getOpenTime())
                && time.isBefore(market.getCloseTime());
    }

    // Automatically update the screen
    private Runnable updateRunnable = new Runnable() {
        @Override
        public void run() {
            updateMarkets();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Stop automatic updates
        handler.removeCallbacks(updateRunnable);
    }
}
