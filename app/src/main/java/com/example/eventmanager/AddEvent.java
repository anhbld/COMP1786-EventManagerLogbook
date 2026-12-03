
package com.example.eventmanager;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;

public class AddEvent extends AppCompatActivity {

    EditText etEventName, etLocation, etOrganiser;

    Button btnSelectDate, btnAddEvent;

    TextView tvSelectedDate;

    Spinner spEventType, spEventStatus;

    String selectedDate = "";

    int eventId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);

        // Connect XML views
        etEventName = findViewById(R.id.editTextName);
        etLocation = findViewById(R.id.editTextLocation);
        etOrganiser = findViewById(R.id.editTextOrganiser);

        btnSelectDate = findViewById(R.id.buttonDatePicker);
        btnAddEvent = findViewById(R.id.buttonAddEvent);

        tvSelectedDate = findViewById(R.id.textViewDateDisplay);

        spEventType = findViewById(R.id.spinnerEventType);
        spEventStatus = findViewById(R.id.spinnerEventStatus);

        // Setup event type dropdown
        ArrayAdapter<CharSequence> adapter =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.event_types,
                        android.R.layout.simple_spinner_item
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spEventType.setAdapter(adapter);

        // Setup event status dropdown
        ArrayAdapter<CharSequence> statusadapter =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.event_statuses,
                        android.R.layout.simple_spinner_item
                );

        statusadapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spEventStatus.setAdapter(statusadapter);

        // Open Date Picker
        btnSelectDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDatePicker();
            }
        });

        // Check whether this is a new event or an existing event
        Intent intent = getIntent();

        eventId = intent.getIntExtra("eventId", -1);

        if (eventId != -1) {
            setTitle("Edit Event");
            btnAddEvent.setText("Update Event");

            etEventName.setText(intent.getStringExtra("eventName"));
            etLocation.setText(intent.getStringExtra("eventLocation"));
            etOrganiser.setText(intent.getStringExtra("eventOrganiser"));

            selectedDate = intent.getStringExtra("eventDate");
            tvSelectedDate.setText(selectedDate);

            setSpinnerSelection(
                    spEventType,
                    intent.getStringExtra("eventType")
            );

            setSpinnerSelection(
                    spEventStatus,
                    intent.getStringExtra("eventStatus")
            );

        } else {
            setTitle("Add Event");
        }

        // Open date picker
        btnSelectDate.setOnClickListener(view -> showDatePicker());

        // Save or update
        btnAddEvent.setOnClickListener(view -> saveEvent());
    }

    private void setSpinnerSelection(Spinner spinner, String value) {

        if (value == null) {
            return;
        }

        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (datePicker, year, month, day) -> {

                    selectedDate = String.format(
                            java.util.Locale.getDefault(),
                            "%02d/%02d/%04d",
                            day,
                            month + 1,
                            year
                    );

                    tvSelectedDate.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.show();
    }

    private void saveEvent() {

        String name = etEventName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String organiser = etOrganiser.getText().toString().trim();
        String type = spEventType.getSelectedItem().toString();
        String status = spEventStatus.getSelectedItem().toString();

        // Validate required fields
        if (name.isEmpty()) {
            etEventName.setError("Enter an event name");
            etEventName.requestFocus();
            return;
        }

        if (selectedDate.isEmpty()) {
            Toast.makeText(this,
                    "Please select an event date",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (location.isEmpty()) {
            etLocation.setError("Enter a location");
            etLocation.requestFocus();
            return;
        }

        if (organiser.isEmpty()) {
            etOrganiser.setError("Enter an organiser");
            etOrganiser.requestFocus();
            return;
        }

        // Return event details to MainActivity
        Intent resultIntent = new Intent();

        resultIntent.putExtra("eventId", eventId);
        resultIntent.putExtra("eventName", name);
        resultIntent.putExtra("eventDate", selectedDate);
        resultIntent.putExtra("eventLocation", location);
        resultIntent.putExtra("eventOrganiser", organiser);
        resultIntent.putExtra("eventType", type);
        resultIntent.putExtra("eventStatus", status);

        setResult(RESULT_OK, resultIntent);
        finish();
    }
}