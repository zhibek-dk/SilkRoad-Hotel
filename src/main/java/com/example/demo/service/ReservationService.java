package com.example.demo.service;

import com.example.demo.model.*;
import jakarta.validation.Valid;
import org.springframework.jdbc.core.JdbcTemplate;
import java.sql.ResultSet;
import java.sql.SQLException;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@Validated
@Transactional
public class ReservationService {
    private final HotelRoomService rooms;
    private final HotelService hotel;
    private final JdbcTemplate jdbcTemplate;

    public ReservationService(HotelRoomService rooms, HotelService hotel,
                              JdbcTemplate jdbcTemplate) {
        this.rooms = rooms;
        this.hotel = hotel;
        this.jdbcTemplate = jdbcTemplate;
    }

    public record Stay(@NotBlank @Size(max=80) String name,
                       @NotNull @Pattern(regexp="[+0-9 ()-]{7,25}") String phone,
                       @Positive int number, @Positive int party,
                       @NotNull LocalDate arrival, @NotNull LocalDate departure,
                       @NotNull Set<@NotNull Long> extras) {}



    public record Receipt(Long reference, BigDecimal total) {}

    public Receipt reserve(@Valid Stay s) {
        hotel.dates(s.arrival(), s.departure());
        if (s.phone().replaceAll("[^0-9]", "").length() < 7)
            throw new HotelException("Enter at least seven phone digits.");
        HotelRoom room = rooms.lockRoom(s.number());
        if (s.party() > room.getCapacity()) throw new HotelException("Too many guests.");
        if (!hotel.free(room, s.arrival(), s.departure()) || !room.bookRoom())
            throw new HotelException("Room is unavailable for these dates.");
        Set<Extra> selected = new HashSet<>(extras().stream().filter(e -> s.extras().contains(e.getId())).toList());
        if (selected.size() != s.extras().size()) throw new HotelException("Unknown extra.");
        long nights = ChronoUnit.DAYS.between(s.arrival(), s.departure());
        BigDecimal total = room.getPrice().multiply(BigDecimal.valueOf(nights));
        for (Extra extra : selected) total = total.add(extra.getPrice());
        Guest guest = insertGuest(new Guest(s.name().strip(), s.phone().strip()));
        Reservation booking = insertReservation(new Reservation(guest, room, s.arrival(), s.departure(),
                s.party(), total, selected));
        return new Receipt(booking.getId(), total);
    }

    private Extra extra(ResultSet row, int index) throws SQLException {
        Extra extra = new Extra(row.getString("name"), row.getBigDecimal("price"));
        extra.assignId(row.getLong("id"));
        return extra;
    }

    public List<Extra> extras() {
        return jdbcTemplate.query("SELECT * FROM silkroad.extras ORDER BY id", this::extra);
    }

    private Guest insertGuest(Guest guest) {
        guest.assignId(jdbcTemplate.queryForObject("INSERT INTO silkroad.guests(name,phone) VALUES (?,?) RETURNING id",
                Long.class, guest.getName(), guest.getPhone()));
        return guest;
    }

    private Reservation insertReservation(Reservation r) {
        r.assignId(jdbcTemplate.queryForObject("""
                INSERT INTO silkroad.reservations(guest_id,room_id,arrival,departure,party)
                VALUES (?,?,?,?,?) RETURNING id
                """, Long.class, r.getGuest().getId(), r.getRoom().getRoomId(), r.getArrival(),
                r.getDeparture(), r.getParty()));
        jdbcTemplate.update("INSERT INTO silkroad.payments(reservation_id,total) VALUES (?,?)",
                r.getId(), r.getTotal());
        for (Extra extra : r.getExtras()) {
            jdbcTemplate.update("INSERT INTO silkroad.reservation_extras(booking_id,extra_id) VALUES (?,?)", r.getId(), extra.getId());
        }
        return r;
    }

    public List<Reservation> history() {
        Map<Long, Set<Extra>> selected = new HashMap<>();
        jdbcTemplate.query("SELECT b.booking_id,e.* FROM silkroad.reservation_extras b JOIN silkroad.extras e ON e.id=b.extra_id", row -> {
            selected.computeIfAbsent(row.getLong("booking_id"), key -> new LinkedHashSet<>()).add(extra(row, 0));
        });
        return jdbcTemplate.query("""
                SELECT r.*, COALESCE(h.clean,TRUE) AS clean, b.id AS reference, b.guest_id, b.arrival, b.departure, b.party,
                       p.total, b.cancelled, g.name, g.phone
                FROM silkroad.reservations b JOIN silkroad.rooms r ON r.room_id=b.room_id JOIN silkroad.payments p ON p.reservation_id=b.id JOIN silkroad.guests g ON g.id=b.guest_id
                LEFT JOIN silkroad.housekeeping h ON h.room_id=r.room_id
                ORDER BY b.id DESC
                """, (row, index) -> {
            long id = row.getLong("reference");
            Guest guest = new Guest(row.getString("name"), row.getString("phone"));
            guest.assignId(row.getLong("guest_id"));
            Reservation stay = new Reservation(guest, HotelRoomService.mapRoom(row, index),
                    row.getObject("arrival", LocalDate.class), row.getObject("departure", LocalDate.class),
                    row.getInt("party"), row.getBigDecimal("total"), selected.getOrDefault(id, Set.of()));
            stay.assignId(id);
            stay.getRoom().restoreBooking(true);
            if (row.getBoolean("cancelled")) stay.cancel();
            return stay;
        });
    }

    public void cancel(long id) {
        int count = jdbcTemplate.update("UPDATE silkroad.reservations SET cancelled=true WHERE id=?", id);
        if (count == 0) throw new HotelException("Reservation not found.");
        jdbcTemplate.update("UPDATE silkroad.payments SET status='CANCELLED' WHERE reservation_id=?", id);
    }
}
