
package com.example.eventmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "EventManager.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_EVENTS = "events";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_EVENTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "date TEXT NOT NULL, " +
                "location TEXT NOT NULL, " +
                "organiser TEXT NOT NULL, " +
                "type TEXT NOT NULL, " +
                "status TEXT NOT NULL)";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        onCreate(db);
    }

    // INSERT an event
    public long insertEvent(Event event) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", event.getName());
        values.put("date", event.getDate());
        values.put("location", event.getLocation());
        values.put("organiser", event.getOrganiser());
        values.put("type", event.getType());
        values.put("status", event.getStatus());

        return db.insert(TABLE_EVENTS, null, values);
    }

    // READ all events
    public ArrayList<Event> getAllEvents() {

        ArrayList<Event> eventList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_EVENTS + " ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                Event event = new Event(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("name")),
                        cursor.getString(cursor.getColumnIndexOrThrow("date")),
                        cursor.getString(cursor.getColumnIndexOrThrow("location")),
                        cursor.getString(cursor.getColumnIndexOrThrow("organiser")),
                        cursor.getString(cursor.getColumnIndexOrThrow("type")),
                        cursor.getString(cursor.getColumnIndexOrThrow("status"))
                );

                eventList.add(event);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return eventList;
    }

    // UPDATE an event
    public int updateEvent(Event event) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", event.getName());
        values.put("date", event.getDate());
        values.put("location", event.getLocation());
        values.put("organiser", event.getOrganiser());
        values.put("type", event.getType());
        values.put("status", event.getStatus());

        return db.update(
                TABLE_EVENTS,
                values,
                "id = ?",
                new String[]{String.valueOf(event.getId())}
        );
    }

    // DELETE an event
    public int deleteEvent(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                TABLE_EVENTS,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }
}
