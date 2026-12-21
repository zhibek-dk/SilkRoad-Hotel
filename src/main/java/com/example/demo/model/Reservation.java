package com.example.demo.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public class Reservation {
    private Long reservationId;
    private Guest guest;
    private HotelRoom room;
    private LocalDate arrival;
    private LocalDate departure;
    private int party;
    private Payment payment;
    private Set<Extra> extras;
    private boolean cancelled;

    public Reservation(Guest guest, HotelRoom room, LocalDate arrival, LocalDate departure, int party, BigDecimal total, Set<Extra> extras) {
        this.guest = guest;
        this.room = room;
        this.arrival = arrival;
        this.departure = departure;
        this.party = party;
        this.payment = new Payment(total);
        this.extras = extras;
    }

    public Guest getGuest() { return guest; }
    public HotelRoom getRoom() { return room; }
    public LocalDate getArrival() { return arrival; }
    public LocalDate getDeparture() { return departure; }
    public int getParty() { return party; }
    public BigDecimal getTotal() { return payment.getAmount(); }
    public Set<Extra> getExtras() { return Set.copyOf(extras); }
    public boolean isCancelled() { return cancelled; }
    public void cancel() {
        room.cancelBooking();
        cancelled = true;
    }

    public Long getId() { return reservationId; }

    public void assignId(long id) {
        if (reservationId != null) throw new IllegalStateException("ID already assigned");
        reservationId = id;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof Reservation value
                && reservationId != null && reservationId.equals(value.reservationId));
    }

    @Override public int hashCode() { return Reservation.class.hashCode(); }
    @Override public String toString() { return "Reservation #" + reservationId; }
}
