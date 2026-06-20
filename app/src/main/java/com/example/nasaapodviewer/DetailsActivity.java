package com.example.nasaapodviewer;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Shows details for one APOD favourite.
 * Can open the link in browser and delete the favourite.
 */
public class DetailsActivity extends AppCompatActivity {

    private long itemId;
    private String date;
    private String title;
    private String url;
    private String hdUrl;
    private String explanation;
    private String notes;

    private TextView titleTextView;
    private TextView dateTextView;
    private TextView urlTextView;
    private TextView hdUrlTextView;
    private TextView explanationTextView;
    private TextView notesTextView;
    private Button openBrowserButton;
    private Button deleteButton;

    private ApodDatabaseHelper dbHelper;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        setTitle("APOD Details v1.0");

        Intent intent = getIntent();
        itemId = intent.getLongExtra("id", -1);
        date = intent.getStringExtra("date");
        title = intent.getStringExtra("title");
        url = intent.getStringExtra("url");
        hdUrl = intent.getStringExtra("hdUrl");
        explanation = intent.getStringExtra("explanation");
        notes = intent.getStringExtra("notes");

        dbHelper = new ApodDatabaseHelper(this);

        titleTextView = findViewById(R.id.text_detail_title);
        dateTextView = findViewById(R.id.text_detail_date);
        urlTextView = findViewById(R.id.text_detail_url);
        hdUrlTextView = findViewById(R.id.text_detail_hdurl);
        explanationTextView = findViewById(R.id.text_detail_explanation);
        notesTextView = findViewById(R.id.text_detail_notes);
        openBrowserButton = findViewById(R.id.button_open_browser);
        deleteButton = findViewById(R.id.button_delete_favourite);

        titleTextView.setText("Title: " + title);
        dateTextView.setText("Date: " + date);
        urlTextView.setText("URL: " + url);
        hdUrlTextView.setText("HD URL: " + hdUrl);
        explanationTextView.setText("Explanation: " + explanation);
        if (notes == null || notes.trim().isEmpty()) {
            notesTextView.setText("Notes: (none)");
        } else {
            notesTextView.setText("Notes: " + notes);
        }

        openBrowserButton.setOnClickListener(v -> {
            String openLink = (hdUrl != null && !hdUrl.isEmpty()) ? hdUrl : url;
            if (openLink == null || openLink.isEmpty()) {
                Toast.makeText(this, "No URL available", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(openLink));
            startActivity(browserIntent);
        });

        deleteButton.setOnClickListener(v -> showDeleteDialog());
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
                .setTitle("Details Help")
                .setMessage(
                        "- This screen shows all information about the saved APOD.\n" +
                                "- Tap \"Open in Browser\" to view the HD image or video.\n" +
                                "- Tap \"Delete Favourite\" to remove this item from the database."
                )
                .setPositiveButton("OK", null)
                .show();
    }

    private void showDeleteDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete favourite")
                .setMessage("Are you sure you want to delete this favourite?")
                .setPositiveButton("Delete", (DialogInterface dialog, int which) -> {
                    if (itemId != -1) {
                        dbHelper.deleteApod(itemId);
                        Toast.makeText(this, "Favourite deleted", Toast.LENGTH_SHORT).show();
                    }
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dbHelper.close();
    }
}
