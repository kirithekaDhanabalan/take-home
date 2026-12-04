package com.takehome.application;

public class CurrencyChangeNotAllowedException extends RuntimeException {
    public CurrencyChangeNotAllowedException() {
        super("Currency cannot be changed after income shifts have been recorded");
    }
}
