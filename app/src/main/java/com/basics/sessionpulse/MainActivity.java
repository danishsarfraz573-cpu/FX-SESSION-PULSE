package com.basics.sessionpulse;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    // =====================================
    // TWELVE DATA API KEY
    // =====================================

    private static final String API_KEY =
            BuildConfig.TWELVE_DATA_API_KEY;

    // =====================================
    // FOREX SESSION VIEWS
    // =====================================

    TextView sydneyTime, sydneyStatus;
    TextView tokyoTime, tokyoStatus;
    TextView londonTime, londonStatus;
    TextView newYorkTime, newYorkStatus;

    TextView overlapBanner;

    // =====================================
    // EXCHANGE RATE VIEWS
    // =====================================

    TextView rateResult;
    Button rateButton;

    // Background thread
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    // Clock handler
    private final Handler handler =
            new Handler(Looper.getMainLooper());

    // =====================================
    // ACTIVITY START
    // =====================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        initializeViews();

        // Start Forex clocks
        updateAllMarkets();

        // Update clocks every second
        handler.post(updateRunnable);

        // Exchange rate button
        rateButton.setOnClickListener(v -> getRates());
    }

    // =====================================
    // INITIALIZE XML VIEWS
    // =====================================

    private void initializeViews() {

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
    }

    // =====================================
    // FOREX SESSION CLOCKS
    // =====================================

    private void updateAllMarkets() {

        updateMarket(
                "Australia/Sydney",
                7, 16,
                sydneyTime, sydneyStatus
        );

        updateMarket(
                "Asia/Tokyo",
                9, 18,
                tokyoTime, tokyoStatus
        );

        updateMarket(
                "Europe/London",
                8, 17,
                londonTime, londonStatus
        );

        updateMarket(
                "America/New_York",
                8, 17,
                newYorkTime, newYorkStatus
        );

        boolean london =
                isOpen("Europe/London", 8, 17);

        boolean newYork =
                isOpen("America/New_York", 8, 17);

        if (london && newYork) {

            overlapBanner.setVisibility(View.VISIBLE);

            overlapBanner.setText(
                    "London and New York overlap: busiest time"
            );

        } else {

            overlapBanner.setVisibility(View.GONE);
        }
    }

    // =====================================
    // DISPLAY MARKET TIME AND STATUS
    // =====================================

    private void updateMarket(
            String zone,
            int openHour,
            int closeHour,
            TextView timeView,
            TextView statusView) {

        TimeZone timeZone =
                TimeZone.getTimeZone(zone);

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "hh:mm:ss a",
                        Locale.getDefault()
                );

        format.setTimeZone(timeZone);

        String time =
                format.format(System.currentTimeMillis());

        timeView.setText(time);

        if (isOpen(zone, openHour, closeHour)) {

            statusView.setText("OPEN");

        } else {

            statusView.setText("CLOSED");
        }
    }

    // =====================================
    // CHECK MARKET OPEN/CLOSED
    // =====================================

    private boolean isOpen(
            String zone,
            int openHour,
            int closeHour) {

        Calendar calendar =
                Calendar.getInstance(
                        TimeZone.getTimeZone(zone)
                );

        int day =
                calendar.get(Calendar.DAY_OF_WEEK);

        int hour =
                calendar.get(Calendar.HOUR_OF_DAY);

        // Weekend closed
        if (day == Calendar.SATURDAY ||
                day == Calendar.SUNDAY) {

            return false;
        }

        return hour >= openHour &&
                hour < closeHour;
    }

    // =====================================
    // UPDATE CLOCK EVERY SECOND
    // =====================================

    private final Runnable updateRunnable =
            new Runnable() {

                @Override
                public void run() {

                    updateAllMarkets();

                    handler.postDelayed(this, 1000);
                }
            };

    // =====================================
    // GET EXCHANGE RATES
    // =====================================

    private void getRates() {

        rateButton.setEnabled(false);

        rateResult.setText("Loading Forex rates...");

        executor.execute(() -> {

            try {

                if (API_KEY == null || API_KEY.trim().isEmpty()) {
                    throw new Exception(
                            "API key is missing. Check local.properties."
                    );
                }

                // Forex pairs and their display currencies.
                // EUR/USD and GBP/USD must be inverted
                // to display the value of 1 USD.

                String[] pairs = {
                        "EUR/USD",
                        "GBP/USD",
                        "USD/JPY",
                        "USD/PKR",
                        "USD/CHF"
                };

                String[] currencies = {
                        "EUR",
                        "GBP",
                        "JPY",
                        "PKR",
                        "CHF"
                };

                boolean[] invert = {
                        true,
                        true,
                        false,
                        false,
                        false
                };

                DecimalFormat decimalFormat =
                        new DecimalFormat("0.######");

                StringBuilder result =
                        new StringBuilder();

                result.append("Base Currency: USD\n\n");

                for (int i = 0; i < pairs.length; i++) {

                    double rate =
                            getExchangeRate(
                                    pairs[i],
                                    invert[i]
                            );

                    result.append(currencies[i])
                            .append(": ")
                            .append(decimalFormat.format(rate))
                            .append("\n");
                }

                result.append(
                        "\nRates By Twelve Data API"
                );

                runOnUiThread(() -> {

                    rateResult.setText(result.toString());

                    rateButton.setEnabled(true);
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    rateResult.setText(
                            "Unable to get Forex rates.\n\n"
                                    + e.getMessage()
                    );

                    rateButton.setEnabled(true);
                });
            }
        });
    }

    // =====================================
    // TWELVE DATA API REQUEST
    // =====================================

    private double getExchangeRate(
            String pair,
            boolean invert) throws Exception {

        String encodedPair =
                URLEncoder.encode(pair, "UTF-8");

        String encodedKey =
                URLEncoder.encode(API_KEY, "UTF-8");

        String apiUrl =
                "https://api.twelvedata.com/exchange_rate"
                        + "?symbol=" + encodedPair
                        + "&apikey=" + encodedKey;

        HttpURLConnection connection = null;

        try {

            URL url = new URL(apiUrl);

            connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");

            connection.setConnectTimeout(15000);

            connection.setReadTimeout(15000);

            int responseCode =
                    connection.getResponseCode();

            InputStream inputStream;

            if (responseCode >= 200 &&
                    responseCode < 300) {

                inputStream =
                        connection.getInputStream();

            } else {

                inputStream =
                        connection.getErrorStream();
            }

            if (inputStream == null) {

                throw new Exception(
                        "Server error: " + responseCode
                );
            }

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(inputStream)
                    );

            StringBuilder response =
                    new StringBuilder();

            String line;

            while ((line = reader.readLine()) != null) {

                response.append(line);
            }

            reader.close();

            JSONObject json =
                    new JSONObject(response.toString());

            // Check API error

            if (responseCode < 200 ||
                    responseCode >= 300 ||
                    "error".equalsIgnoreCase(
                            json.optString("status"))) {

                throw new Exception(
                        json.optString(
                                "message",
                                "Twelve Data API error"
                        )
                );
            }

            if (!json.has("rate") ||
                    json.isNull("rate")) {

                throw new Exception(
                        "Exchange rate not available for " + pair
                );
            }

            double rate =
                    json.getDouble("rate");

            if (rate <= 0) {

                throw new Exception(
                        "Invalid exchange rate for " + pair
                );
            }

            // Reverse EUR/USD and GBP/USD
            // to get USD/EUR and USD/GBP

            if (invert) {
                rate = 1.0 / rate;
            }

            return rate;

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    // =====================================
    // ACTIVITY DESTROY
    // =====================================

    @Override
    protected void onDestroy() {

        handler.removeCallbacks(updateRunnable);

        executor.shutdownNow();

        super.onDestroy();
    }
}
