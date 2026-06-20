package com.example.nasaapodviewer;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * Shows saved APOD favourites in a ListView.
 * - Tap: open DetailsActivity
 * - Long tap: delete after confirmation
 */
public class FavouritesActivity extends AppCompatActivity {

    private ListView favouritesListView;
    private ArrayList<ApodItem> favouritesList;
    private ArrayAdapter<ApodItem> adapter;
    private ApodDatabaseHelper dbHelper;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favourites);

        setTitle("Favourites v1.0");

        favouritesListView = findViewById(R.id.list_favourites);
        dbHelper = new ApodDatabaseHelper(this);

        loadFavouritesFromDb();

        favouritesListView.setOnItemClickListener((parent, view, position, id) -> {
            ApodItem item = favouritesList.get(position);

            Intent intent = new Intent(FavouritesActivity.this, DetailsActivity.class);
            intent.putExtra("id", item.getId());
            intent.putExtra("date", item.getDate());
            intent.putExtra("title", item.getTitle());
            intent.putExtra("url", item.getUrl());
            intent.putExtra("hdUrl", item.getHdUrl());
            intent.putExtra("explanation", item.getExplanation());
            intent.putExtra("notes", item.getNotes());
            startActivity(intent);
        });

        favouritesListView.setOnItemLongClickListener((parent, view, position, id) -> {
            ApodItem item = favouritesList.get(position);
            showDeleteDialog(item);
            return true;
        });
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
                .setTitle("Favourites Help")
                .setMessage(
                        "- This screen shows all APOD images you saved.\n" +
                                "- Tap an item to see full details and open it in the browser.\n" +
                                "- Long-press an item to delete it from your favourites."
                )
                .setPositiveButton("OK", null)
                .show();
    }

    // ---- DB helpers ----
    private void loadFavouritesFromDb() {
        favouritesList = dbHelper.getAllApods();
        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1,
                favouritesList);
        favouritesListView.setAdapter(adapter);

        if (favouritesList.isEmpty()) {
            Toast.makeText(this, "No favourites saved yet", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteDialog(ApodItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete favourite")
                .setMessage("Delete this item?\n\n" + item.getDate() + " - " + item.getTitle())
                .setPositiveButton("Delete", (DialogInterface dialog, int which) -> {
                    dbHelper.deleteApod(item.getId());
                    favouritesList.remove(item);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Favourite deleted", Toast.LENGTH_SHORT).show();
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
