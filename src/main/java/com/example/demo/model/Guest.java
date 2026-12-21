package com.example.demo.model;


public class Guest {
    private Long guestId;
    private String name;
    private String phone;

    public Guest(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }

    public Long getId() { return guestId; }

    public void assignId(long id) {
        if (guestId != null) throw new IllegalStateException("ID already assigned");
        guestId = id;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof Guest value
                && guestId != null && guestId.equals(value.guestId));
    }

    @Override public int hashCode() { return Guest.class.hashCode(); }
    @Override public String toString() { return "Guest #" + guestId; }
}
