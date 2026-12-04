package com.takehome.application;

public class ShiftNotFoundException extends RuntimeException {
    public ShiftNotFoundException() {
        super("Shift was not found");
    }
}
