package com.example.demo.model;

import java.math.BigDecimal;

public class SuiteRoom extends HotelRoom {
    protected SuiteRoom() {}

    public SuiteRoom(int number, String category, int capacity, BigDecimal price) {
        super(number, category, capacity, price);
    }
}
