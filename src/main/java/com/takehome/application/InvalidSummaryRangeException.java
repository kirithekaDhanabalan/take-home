package com.takehome.application;

public class InvalidSummaryRangeException extends RuntimeException {
    public InvalidSummaryRangeException() {
        super("Summary start date must be on or before the end date");
    }
}
