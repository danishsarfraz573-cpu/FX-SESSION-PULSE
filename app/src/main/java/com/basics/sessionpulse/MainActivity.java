
package com.basics.sessionpulse;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends AppCompatActivity {

    TextView sydneyTime, sydneyStatus;
    TextView tokyoTime, tokyoStatus;
    TextView londonTime, londonStatus;
    TextView newYorkTime, newYorkStatus;

    TextView overlapBanner;
    TextView rateResult;
    Button rateButton;

    Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect XML with Java

        sydneyTime = findViewById(R.id.sydneyTime);
        sydneyStatus = findViewById(R.id.sydneyStatus);

        tokyoTime = findViewById(R.id.tokyoTime);
        tokyoStatus = findViewById(R.id.tokyoStatus);

        londonTime = findViewById(R.id.londonTime);
        londonStatus = findViewById(R.id.londonStatus);

        newYorkTime = findViewById(R.id.newYorkTime);
        newYorkStatus = findViewById(R.id.newYorkStatus);

        overlapBanner = findViewById(R.id.overlapBanner);

        rateResult = findViewById(R.id.rateResult);
        rateButton = findViewById(R.id.rateButton);

        // Update market times
        updateAllMarkets();

        // Update time every second
        handler.post(updateRunnable);

        // Button click for exchange rates
        rateButton.setOnClickListener(v -> getRates());
    }

    // Update all four markets

    private void updateAllMarkets() {

        updateMarket("Australia/Sydney",
                7, 16, sydneyTime, sydneyStatus);

        updateMarket("Asia/Tokyo",
                9, 18, tokyoTime, tokyoStatus);

        updateMarket("Europe/London",
                8, 17, londonTime, londonStatus);

        updateMarket("America/New_York",
                8, 17, newYorkTime, newYorkStatus);

        boolean london = isOpen("Europe/London", 8, 17);
        boolean newYork = isOpen("America/New_York", 8, 17);

        if (london && newYork) {
            overlapBanner.setVisibility(View.VISIBLE);
        } else {
            overlapBanner.setVisibility(View.GONE);
        }
    }

    // Display time and market status

    private void updateMarket(String zone,
                              int openHour,
                              int closeHour,
                              TextView timeView,
                              TextView statusView) {

        TimeZone timeZone = TimeZone.getTimeZone(zone);

        SimpleDateFormat format =
                new SimpleDateFormat("hh:mm:ss a", Locale.getDefault());

        format.setTimeZone(timeZone);

        String time = format.format(System.currentTimeMillis());

        timeView.setText(time);

        if (isOpen(zone, openHour, closeHour)) {
            statusView.setText("OPEN");
        } else {
            statusView.setText("CLOSED");
        }
    }

    // Check whether market is open

    private boolean isOpen(String zone,
                           int openHour,
                           int closeHour) {

        Calendar calendar = Calendar.getInstance(
                TimeZone.getTimeZone(zone)
        );

        int day = calendar.get(Calendar.DAY_OF_WEEK);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        // Saturday and Sunday are closed

        if (day == Calendar.SATURDAY ||
                day == Calendar.SUNDAY) {
            return false;
        }

        return hour >= openHour && hour < closeHour;
    }

    // Update screen automatically

    Runnable updateRunnable = new Runnable() {
        @Override
        public void run() {
            updateAllMarkets();
            handler.postDelayed(this, 1000);
        }
    };

    // Get exchange rates from API

    private void getRates() {

        rateResult.setText("Loading rates...");
        rateButton.setEnabled(false);

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(
                        "https://open.er-api.com/v6/latest/USD"
                );

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                java.io.InputStream input =
                        connection.getInputStream();

                java.util.Scanner scanner =
                        new java.util.Scanner(input).useDelimiter("\\A");

                String response = scanner.hasNext()
                        ? scanner.next() : "";

                JSONObject object = new JSONObject(response);

                if (!object.getString("result").equals("success")) {
                    throw new Exception("API error");
                }

                JSONObject rates = object.getJSONObject("rates");

                String result =
                        "Base Currency: USD\n\n" +
                                "EUR: " + rates.getDouble("EUR") + "\n" +
                                "GBP: " + rates.getDouble("GBP") + "\n" +
                                "JPY: " + rates.getDouble("JPY") + "\n" +
                                "PKR: " + rates.getDouble("PKR") + "\n" +
                                "CHF: " + rates.getDouble("CHF") +
                                "\n\nRates By Exchange Rate API";

                runOnUiThread(() -> {
                    rateResult.setText(result);
                    rateButton.setEnabled(true);
                });

            } catch (Exception e) {

                runOnUiThread(() -> {
                    rateResult.setText(
                            "Unable to get rates. Check internet connection."
                    );
                    rateButton.setEnabled(true);
                });

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(updateRunnable);
    }
}
