package com.takehome.application;

public class WorkerProfileNotFoundException extends RuntimeException {
    public WorkerProfileNotFoundException() {
        super("Worker profile has not been set up");
    }
}
