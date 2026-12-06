package com.takehome.application;

public class ShiftGrossLimitExceededException extends RuntimeException {
    public ShiftGrossLimitExceededException() {
        super("Gross earnings per shift must not exceed 100000 in the worker currency");
    }
}
