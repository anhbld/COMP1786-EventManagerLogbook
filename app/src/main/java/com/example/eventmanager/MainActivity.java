
package com.example.eventmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    Button buttonEventAdder;
    ListView listViewEvents;
    TextView textViewEventCount, textViewEmpty;

    DatabaseHelper databaseHelper;

    ArrayList<Event> eventList;
    ArrayList<String> eventDisplayList;

    ArrayAdapter<String> eventAdapter;

    ActivityResultLauncher<Intent> eventLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect XML views
        buttonEventAdder = findViewById(R.id.buttonEventAdder);
        listViewEvents = findViewById(R.id.listViewEvents);
        textViewEventCount = findViewById(R.id.textViewEventCount);

        // Create database helper
        databaseHelper = new DatabaseHelper(this);

        eventList = new ArrayList<>();
        eventDisplayList = new ArrayList<>();

        // Create ListView adapter
        eventAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                eventDisplayList
        );

        listViewEvents.setAdapter(eventAdapter);


        // Register an Activity Result Launcher to receive data
        // when the AddEvent activity finishes.
        eventLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    // Check whether the activity completed successfully
                    // and returned data.
                    if (result.getResultCode() == RESULT_OK
                            && result.getData() != null) {

                        // Retrieve the data returned from AddEvent.
                        Intent data = result.getData();

                        // Get the event ID. A value of -1 means it is a new event.
                        int id = data.getIntExtra("eventId", -1);

                        // Create an Event object using the returned event details.
                        Event event = new Event(
                                id,
                                data.getStringExtra("eventName"),
                                data.getStringExtra("eventDate"),
                                data.getStringExtra("eventLocation"),
                                data.getStringExtra("eventOrganiser"),
                                data.getStringExtra("eventType"),
                                data.getStringExtra("eventStatus")
                        );

                        // Check whether the event is new or already exists.
                        if (id == -1) {

                            // Insert the new event into the SQLite database.
                            long insertedId =
                                    databaseHelper.insertEvent(event);

                            // Check whether the event was saved successfully.
                            if (insertedId != -1) {
                                Toast.makeText(
                                        this,
                                        "Event added successfully",
                                        Toast.LENGTH_SHORT
                                ).show();
                            } else {
                                // Display an error message if insertion fails.
                                Toast.makeText(
                                        this,
                                        "Could not save event",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }

                        } else {

                            // Update the existing event in the SQLite database.
                            int updatedRows =
                                    databaseHelper.updateEvent(event);

                            // Check whether any database rows were updated.
                            if (updatedRows > 0) {
                                Toast.makeText(
                                        this,
                                        "Event updated successfully",
                                        Toast.LENGTH_SHORT
                                ).show();
                            } else {
                                // Display an error message if updating fails.
                                Toast.makeText(
                                        this,
                                        "Could not update event",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }

                        // Refresh the event list to display the latest database data.
                        updateEventList();
                    }
                }
        );

        // Set a click listener for the Add Event button.
        buttonEventAdder.setOnClickListener(view -> {

            // Create an Intent to open the AddEvent activity.
            Intent intent = new Intent(
                    MainActivity.this,
                    AddEvent.class
            );

            // Launch AddEvent and wait for its result.
            eventLauncher.launch(intent);
        });

        // Set a click listener to edit an existing event.
        listViewEvents.setOnItemClickListener((parent, view, position, id) -> {

            // Get the event selected by the user from the event list.
            Event selectedEvent = eventList.get(position);

            // Create an Intent to open the AddEvent activity.
            Intent intent = new Intent(
                    MainActivity.this,
                    AddEvent.class
            );

            // Pass the selected event's details to AddEvent.
            // These values allow the form to display the existing information.
            intent.putExtra("eventId", selectedEvent.getId());
            intent.putExtra("eventName", selectedEvent.getName());
            intent.putExtra("eventDate", selectedEvent.getDate());
            intent.putExtra("eventLocation", selectedEvent.getLocation());
            intent.putExtra("eventOrganiser", selectedEvent.getOrganiser());
            intent.putExtra("eventType", selectedEvent.getType());
            intent.putExtra("eventStatus", selectedEvent.getStatus());

            // Launch AddEvent with the selected event's information.
            eventLauncher.launch(intent);
        });

        // Set a long-click listener to delete an event.
        listViewEvents.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    // Get the event that the user wants to delete.
                    Event selectedEvent = eventList.get(position);

                    // Display a confirmation dialog before deleting the event.
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Delete Event")
                            .setMessage(
                                    "Are you sure you want to delete "
                                            + selectedEvent.getName() + "?"
                            )

                            // Execute this code if the user confirms deletion.
                            .setPositiveButton("Delete", (dialog, which) -> {

                                // Delete the selected event using its unique ID.
                                databaseHelper.deleteEvent(
                                        selectedEvent.getId()
                                );

                                // Refresh the event list after deletion.
                                updateEventList();

                                // Notify the user that the event was deleted.
                                Toast.makeText(
                                        MainActivity.this,
                                        "Event deleted",
                                        Toast.LENGTH_SHORT
                                ).show();
                            })

                            // Close the dialog without deleting the event.
                            .setNegativeButton("Cancel", null)

                            // Display the confirmation dialog.
                            .show();

                    // Return true to indicate that the long-click event was handled.
                    return true;
                }
        );

        // Load the saved events from SQLite when MainActivity opens.
        updateEventList();
    }

    // Method used to retrieve and refresh the event list displayed on screen.
    private void updateEventList() {

        // Retrieve all saved events from the SQLite database.
        eventList = databaseHelper.getAllEvents();

        // Clear the old display data to prevent duplicate entries.
        eventDisplayList.clear();

        // Loop through every event retrieved from the database.
        for (Event event : eventList) {

            // Combine the event details into a single formatted string.
            String displayText =
                    event.getName()
                            + "\nDate: " + event.getDate()
                            + "\nLocation: " + event.getLocation()
                            + "\nOrganiser: " + event.getOrganiser()
                            + "\nType: " + event.getType()
                            + "\nStatus: " + event.getStatus();

            // Add the formatted event information to the display list.
            eventDisplayList.add(displayText);
        }

        // Notify the adapter that the data has changed
        // so the ListView can display the updated information.
        eventAdapter.notifyDataSetChanged();


    // Update event count
        textViewEventCount.setText(
                "Total Events: " + eventList.size()
        );

        // Update empty message
        if (eventList.isEmpty()) {
            textViewEventCount.setText(
                    "There is currently no event"
            );
        }
    }
}
