package com.example.demo.model;

import java.math.BigDecimal;

public class StandartRoom extends HotelRoom {
    protected StandartRoom() {}

    public StandartRoom(int number, String category, int capacity, BigDecimal price) {
        super(number, category, capacity, price);
    }
}
