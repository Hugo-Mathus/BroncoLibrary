package com.broncolibrary.observer;

import java.util.*;

public final class ReservationNotifier {
    private final Map<String, List<BookObserver>> observers = new HashMap<>();

    public void subscribe(String bookId, BookObserver observer) {
        List<BookObserver> list = observers.computeIfAbsent(bookId, key -> new ArrayList<>());
        if (!list.contains(observer)) list.add(observer);
    }

    public void unsubscribe(String bookId, BookObserver observer) {
        List<BookObserver> list = observers.get(bookId);
        if (list != null) {
            list.remove(observer);
            if (list.isEmpty()) observers.remove(bookId);
        }
    }

    public void notifyObserver(String bookId, BookObserver observer, String message) {
        if (observers.getOrDefault(bookId, List.of()).contains(observer))
            observer.update(message);
    }
}
