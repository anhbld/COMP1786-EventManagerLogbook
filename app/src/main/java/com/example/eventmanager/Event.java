
package com.example.eventmanager;

// Represents an event in the Event Manager application.
public class Event {

    // Stores the unique ID of the event.
    private int id;

    // Stores the name of the event.
    private String name;

    // Stores the date of the event.
    private String date;

    // Stores the location where the event takes place.
    private String location;

    // Stores the name of the event organiser.
    private String organiser;

    // Stores the category or type of the event.
    private String type;

    // Stores the current status of the event.
    private String status;

    // Constructor used to create an Event object with its details.
    public Event(int id, String name, String date,
                 String location, String organiser,
                 String type, String status) {

        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
        this.status = status;
    }

    // Returns the unique ID of the event.
    public int getId() {
        return id;
    }

    // Returns the name of the event.
    public String getName() {
        return name;
    }

    // Returns the date of the event.
    public String getDate() {
        return date;
    }

    // Returns the location of the event.
    public String getLocation() {
        return location;
    }

    // Returns the name of the event organiser.
    public String getOrganiser() {
        return organiser;
    }

    // Returns the type or category of the event.
    public String getType() {
        return type;
    }

    // Returns the current status of the event.
    public String getStatus() {
        return status;
    }
}
