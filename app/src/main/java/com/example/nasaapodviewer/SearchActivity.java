package com.example.nasaapodviewer;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Calendar;

/**
 * Activity that lets the user pick a date, load NASA APOD data, and save it to favourites.
 */
public class SearchActivity extends AppCompatActivity {

    private TextView selectedDateTextView;
    private EditText notesEditText;
    private Button chooseDateButton;
    private Button loadImageButton;
    private Button saveFavouriteButton;
    private ProgressBar progressBar;

    private TextView resultTitleTextView;
    private TextView resultDateTextView;
    private TextView resultUrlTextView;
    private TextView resultHdUrlTextView;
    private TextView resultExplanationTextView;

    private String selectedDate = null;        // yyyy-MM-dd
    private ApodItem currentApodItem = null;   // last loaded result

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        selectedDateTextView = findViewById(R.id.text_selected_date);
        notesEditText = findViewById(R.id.edit_notes);
        chooseDateButton = findViewById(R.id.button_choose_date);
        loadImageButton = findViewById(R.id.button_load_image);
        saveFavouriteButton = findViewById(R.id.button_save_favourite);
        progressBar = findViewById(R.id.progress_loading);

        resultTitleTextView = findViewById(R.id.text_result_title);
        resultDateTextView = findViewById(R.id.text_result_date);
        resultUrlTextView = findViewById(R.id.text_result_url);
        resultHdUrlTextView = findViewById(R.id.text_result_hdurl);
        resultExplanationTextView = findViewById(R.id.text_result_explanation);

        setTitle("Search APOD v1.0");

        loadLastDateFromPrefs();

        chooseDateButton.setOnClickListener(v -> showDatePicker());
        loadImageButton.setOnClickListener(this::onLoadImageClicked);
        saveFavouriteButton.setOnClickListener(this::onSaveFavouriteClicked);
    }

    // ---- Help menu ----
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_help, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_help) {
            showHelpDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showHelpDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Search Help")
                .setMessage(
                        "1. Tap \"Choose Date\" to pick a day.\n" +
                                "2. Tap \"Load Image\" to download that day's NASA APOD.\n" +
                                "3. Scroll down to see the title, URL, HD URL, and explanation.\n" +
                                "4. Tap \"Save to Favourites\" to store it in the local database.\n" +
                                "5. Use the navigation drawer to open your Favourites list."
                )
                .setPositiveButton("OK", null)
                .show();
    }

    // ---- SharedPreferences for last date ----
    private void loadLastDateFromPrefs() {
        SharedPreferences prefs = getSharedPreferences("apod_prefs", Context.MODE_PRIVATE);
        String lastDate = prefs.getString("last_date", null);
        if (lastDate != null) {
            selectedDate = lastDate;
            selectedDateTextView.setText("Selected date: " + lastDate);
        }
    }

    // ---- Date picker ----
    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH); // 0-11
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (DatePicker view, int year1, int month1, int dayOfMonth) -> {
                    int realMonth = month1 + 1;
                    selectedDate = String.format("%04d-%02d-%02d", year1, realMonth, dayOfMonth);
                    selectedDateTextView.setText("Selected date: " + selectedDate);
                },
                year, month, day
        );
        dialog.show();
    }

    private void onLoadImageClicked(View view) {
        if (selectedDate == null) {
            Toast.makeText(this, "Please choose a date first", Toast.LENGTH_SHORT).show();
            return;
        }
        new NasaApodTask(view).execute(selectedDate);
    }

    private void onSaveFavouriteClicked(View view) {
        if (currentApodItem == null) {
            Snackbar.make(view, "Load an image before saving", Snackbar.LENGTH_LONG).show();
            return;
        }

        currentApodItem.setNotes(notesEditText.getText().toString().trim());

        ApodDatabaseHelper dbHelper = new ApodDatabaseHelper(this);
        long newId = dbHelper.insertApod(currentApodItem);
        dbHelper.close();

        Snackbar.make(view, "Saved to favourites (id " + newId + ")", Snackbar.LENGTH_LONG).show();
    }

    /**
     * AsyncTask to load APOD data from NASA over HTTP.
     */
    private class NasaApodTask extends AsyncTask<String, Void, ApodItem> {

        private final View rootView;

        public NasaApodTask(View rootView) {
            this.rootView = rootView;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            progressBar.setVisibility(View.VISIBLE);
        }

        @Override
        protected ApodItem doInBackground(String... params) {
            String date = params[0];
            String urlString = "https://api.nasa.gov/planetary/apod?api_key="
                    + BuildConfig.NASA_APOD_API_KEY + "&date=" + date;

            HttpURLConnection connection = null;
            BufferedReader reader = null;

            try {
                URL url = new URL(urlString);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.connect();

                int responseCode = connection.getResponseCode();
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    return null;
                }

                reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }

                JSONObject json = new JSONObject(sb.toString());

                String title = json.optString("title", "No title");
                String mediaType = json.optString("media_type", "image");
                String urlImage = json.optString("url", "");
                String hdUrl = json.optString("hdurl", urlImage);
                String explanation = json.optString("explanation", "");

                // Some APOD entries are videos; still show their URL
                if (!"image".equals(mediaType)) {
                    explanation = "(Media type: " + mediaType + ")\n\n" + explanation;
                }

                return new ApodItem(date, title, urlImage, hdUrl, explanation);

            } catch (Exception e) {
                e.printStackTrace();
                return null;
            } finally {
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (IOException ignored) {}
                }
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }

        @Override
        protected void onPostExecute(ApodItem apodItem) {
            super.onPostExecute(apodItem);
            progressBar.setVisibility(View.GONE);

            if (apodItem == null) {
                Snackbar.make(rootView, "Failed to load image", Snackbar.LENGTH_LONG).show();
                return;
            }

            currentApodItem = apodItem;

            resultTitleTextView.setText("Title: " + apodItem.getTitle());
            resultDateTextView.setText("Date: " + apodItem.getDate());
            resultUrlTextView.setText("URL: " + apodItem.getUrl());
            resultHdUrlTextView.setText("HD URL: " + apodItem.getHdUrl());
            resultExplanationTextView.setText("Explanation: " + apodItem.getExplanation());

            Toast.makeText(SearchActivity.this,
                    "Image loaded for " + apodItem.getDate(),
                    Toast.LENGTH_SHORT).show();

            SharedPreferences prefs = getSharedPreferences("apod_prefs", Context.MODE_PRIVATE);
            prefs.edit().putString("last_date", apodItem.getDate()).apply();
        }
    }
}
