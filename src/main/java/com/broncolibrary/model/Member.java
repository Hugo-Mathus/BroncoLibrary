package com.broncolibrary.model;

import com.broncolibrary.observer.BookObserver;
import com.broncolibrary.strategy.BorrowingStrategy;
import java.util.*;

public final class Member implements BookObserver {
    private final String id, name, email;
    private BorrowingStrategy borrowingStrategy;
    private final List<String> notifications = new ArrayList<>();

    public Member(String id, String name, String email, BorrowingStrategy strategy) {
        this.id = required(id);
        this.name = required(name);
        this.email = required(email);
        setBorrowingStrategy(strategy);
    }

    private static String required(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Member fields are required.");
        return value.trim();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public BorrowingStrategy getBorrowingStrategy() { return borrowingStrategy; }
    public void setBorrowingStrategy(BorrowingStrategy strategy) { borrowingStrategy = Objects.requireNonNull(strategy); }
    @Override public void update(String message) { notifications.add(Objects.requireNonNull(message)); }
    public List<String> getNotifications() { return List.copyOf(notifications); }
}
