package com.broncolibrary.state;

public class AvailableState implements BookState {

    @Override
    public String getStatus() {
        return "AVAILABLE";
    }
}