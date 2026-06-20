package com.example.nasaapodviewer;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

/**
 * Helper class to manage the favourites database for NASA APOD items.
 */
public class ApodDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "apod.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_NAME = "favourites";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_URL = "url";
    public static final String COLUMN_HDURL = "hdUrl";
    public static final String COLUMN_EXPLANATION = "explanation";
    public static final String COLUMN_NOTES = "notes";

    public ApodDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableSql =
                "CREATE TABLE " + TABLE_NAME + " (" +
                        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COLUMN_DATE + " TEXT, " +
                        COLUMN_TITLE + " TEXT, " +
                        COLUMN_URL + " TEXT, " +
                        COLUMN_HDURL + " TEXT, " +
                        COLUMN_EXPLANATION + " TEXT, " +
                        COLUMN_NOTES + " TEXT" +
                        ");";
        db.execSQL(createTableSql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_NAME + " ADD COLUMN " + COLUMN_NOTES + " TEXT");
            return;
        }

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public long insertApod(ApodItem item) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_DATE, item.getDate());
        values.put(COLUMN_TITLE, item.getTitle());
        values.put(COLUMN_URL, item.getUrl());
        values.put(COLUMN_HDURL, item.getHdUrl());
        values.put(COLUMN_EXPLANATION, item.getExplanation());
        values.put(COLUMN_NOTES, item.getNotes());

        long newId = db.insert(TABLE_NAME, null, values);
        db.close();
        return newId;
    }

    public int deleteApod(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_NAME, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public ArrayList<ApodItem> getAllApods() {
        ArrayList<ApodItem> list = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_NAME,
                null,
                null, null,
                null, null,
                COLUMN_DATE + " DESC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
                String url = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_URL));
                String hdUrl = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HDURL));
                String explanation = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPLANATION));
                int notesIndex = cursor.getColumnIndex(COLUMN_NOTES);
                String notes = notesIndex >= 0 ? cursor.getString(notesIndex) : "";

                ApodItem item = new ApodItem(id, date, title, url, hdUrl, explanation, notes);
                list.add(item);
            }
            cursor.close();
        }

        db.close();
        return list;
    }
}
