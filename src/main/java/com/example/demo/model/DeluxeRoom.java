package com.example.demo.model;

import java.math.BigDecimal;

public class DeluxeRoom extends HotelRoom {
    protected DeluxeRoom() {}

    public DeluxeRoom(int number, String category, int capacity, BigDecimal price) {
        super(number, category, capacity, price);
    }
}
