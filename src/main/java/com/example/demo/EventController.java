package com.example.demo;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@CrossOrigin("*")
@RestController
@RequestMapping("/api")
public class EventController {

    List<Event> events = new ArrayList<>();
    List<User> users = new ArrayList<>();
    Map<String, List<User>> eventRegistrations = new HashMap<>();


    public EventController() {
        events.add(new Event("Music Fest", "2026-05-10", "Delhi", "Live concert"));
        events.add(new Event("Tech Talk", "2026-06-09", "Mumbai", "AI discussion"));
    }

    @PostMapping("/events")
    public String addEvent(@RequestBody Event event) {
        events.add(0,event);
        return "Event Added";
    }

    @GetMapping("/events")
    public List<Event> getEvents() {
        return events;
    }

    @PostMapping("/register")
    public String register(@RequestBody User user) {
        users.add(user);
        return "User Registered";
    }

    @PostMapping("/login")
    public String login(@RequestBody User user) {

        // Admin login
        if ("admin".equals(user.username) && "admin".equals(user.password)) {
            return "Admin Login Successful";
        }

        // user login
        for (User u : users) {
            if (u.username.equals(user.username) &&
                    u.password.equals(user.password)) {
                return "Login Successful";
            }
        }

        return "Invalid Username or Password";
    }

    @PostMapping("/book/{eventName}")
    public String bookEvent(@PathVariable String eventName, @RequestBody User user) {

        boolean exists = events.stream()
                .anyMatch(e -> e.name.equals(eventName));

        if (!exists) return "Event not found";

        eventRegistrations.putIfAbsent(eventName, new ArrayList<>());

        List<User> list = eventRegistrations.get(eventName);

        for (User u : list) {
            if (u.username.equals(user.username)) {
                return "Already Registered";
            }
        }

        list.add(user);
        return "Registered Successfully";
    }

    @GetMapping("/event-users/{eventName}")
    public List<User> getUsersForEvent(@PathVariable String eventName) {
        return eventRegistrations.getOrDefault(eventName, new ArrayList<>());
    }
}

class Event {
    public String name;
    public String date;
    public String location;
    public String details;

    public Event(String name, String date, String location, String details) {
        this.name = name;
        this.date = date;
        this.location = location;
        this.details = details;
    }

    public Event() {}
}

class User {
    public String username;
    public String password;
}