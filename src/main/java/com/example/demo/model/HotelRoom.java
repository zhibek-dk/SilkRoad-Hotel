package com.example.demo.model;

import java.math.BigDecimal;
import java.util.Objects;

public class HotelRoom implements Bookable, Cleanable {
    private String roomId;
    private int roomNumber;
    private int floor;
    private String roomType;
    private BigDecimal price;
    private int capacity;
    private boolean availability = true;

    private boolean clean = true;
    // Applies to the stay represented by this object. PostgreSQL stores the dates.
    private boolean booked;

    public HotelRoom() {}

    @Override
    public boolean bookRoom() {
        if (!availability || !clean || booked) return false;
        booked = true;
        return true;
    }

    @Override
    public void cancelBooking() {
        booked = false;
    }

    public boolean isBooked() { return booked; }
    public boolean isClean() { return clean; }
    public void markDirty() { clean = false; }

    @Override
    public void cleanRoom() { clean = true; }

    public void restoreBooking(boolean active) { booked = active; }

    public HotelRoom(int roomNumber, int floor, double price, int capacity, boolean availability) {
        this(roomNumber, "STANDARD", capacity, BigDecimal.valueOf(price));
        this.floor = floor;
        this.availability = availability;
    }

    protected HotelRoom(int number, String type, int capacity, BigDecimal price) {
        this.roomNumber = number;
        this.roomType = type;
        this.capacity = capacity;
        this.price = price;
    }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }
    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public boolean isAvailability() { return availability; }
    public void setAvailability(boolean availability) { this.availability = availability; }

    @Override public boolean equals(Object other) {
        return this == other || (other instanceof HotelRoom r && roomId != null && roomId.equals(r.roomId));
    }
    @Override public int hashCode() { return Objects.hashCode(roomId); }
    @Override public String toString() { return roomType + " room " + roomNumber; }
}
