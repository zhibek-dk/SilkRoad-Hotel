package com.example.demo.service;

import com.example.demo.model.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional
public class HotelRoomService implements RoomCrud {
    private static final String ROOM_SQL = """
            SELECT r.*, COALESCE(h.clean, TRUE) AS clean
            FROM silkroad.rooms r LEFT JOIN silkroad.housekeeping h ON h.room_id=r.room_id
            """;
    private final JdbcTemplate jdbcTemplate;
    private final HotelService hotel;

    public HotelRoomService(JdbcTemplate jdbcTemplate, HotelService hotel) {
        this.jdbcTemplate = jdbcTemplate;
        this.hotel = hotel;
    }

    static HotelRoom mapRoom(ResultSet row, int index) throws SQLException {
        String type = row.getString("room_type");
        int number = row.getInt("room_number");
        int capacity = row.getInt("capacity");
        var price = row.getBigDecimal("price");
        HotelRoom room = switch (type.strip().toUpperCase(Locale.ROOT)) {
            case "STANDARD", "STANDART" -> new StandartRoom(number, type, capacity, price);
            case "DELUXE" -> new DeluxeRoom(number, type, capacity, price);
            case "SUITE" -> new SuiteRoom(number, type, capacity, price);
            default -> new HotelRoom();
        };
        room.setRoomNumber(number);
        room.setRoomType(type);
        room.setCapacity(capacity);
        room.setPrice(price);
        room.setRoomId(row.getString("room_id"));
        room.setFloor(row.getInt("floor"));
        room.setAvailability(row.getBoolean("availability"));
        if (!row.getBoolean("clean")) room.markDirty();
        return room;
    }

    public List<HotelRoom> getAllRooms() {
        return jdbcTemplate.query(ROOM_SQL + " ORDER BY price, room_number",
                HotelRoomService::mapRoom);
    }

    public HotelRoom getRoomById(int roomNumber) {
        return find(roomNumber, false);
    }

    public HotelRoom lockRoom(int roomNumber) {
        return find(roomNumber, true);
    }

    private HotelRoom find(int number, boolean lock) {
        if (lock) {
            jdbcTemplate.queryForList("SELECT room_id FROM silkroad.rooms WHERE room_number=? FOR UPDATE", number);
        }
        String sql = ROOM_SQL + " WHERE room_number = ?";
        var rows = jdbcTemplate.query(sql, HotelRoomService::mapRoom, number);
        if (rows.isEmpty()) throw new HotelException("Room not found.");
        if (rows.size() > 1) throw new HotelException("Room number must be unique.");
        return rows.get(0);
    }

    public List<HotelRoom> available(LocalDate start, LocalDate end, int party) {
        hotel.dates(start, end);
        if (party < 1) throw new HotelException("Enter at least one guest.");
        return getAllRooms().stream().filter(r -> r.getCapacity() >= party && hotel.free(r,start,end)).toList();
    }

    private void validate(HotelRoom room) {
        if (room.getCapacity() < 1 || room.getPrice() == null || room.getPrice().signum() <= 0
                || room.getPrice().scale() > 2 || room.getPrice().precision() - room.getPrice().scale() > 8)
            throw new HotelException("Enter a positive capacity and a positive price with up to two decimals.");
    }

    public HotelRoom addRoom(HotelRoom room) {
        validate(room);
        int number = room.getRoomNumber();
        if (number < 1) throw new HotelException("Room number must be positive.");
        String type = room.getRoomType() == null ? "STANDARD" : room.getRoomType().strip().toUpperCase(Locale.ROOT);
        if (type.equals("STANDART")) type = "STANDARD";
        String prefix = switch (type) {
            case "STANDARD" -> "S-";
            case "DELUXE" -> "D-";
            case "SUITE" -> "SU-";
            default -> throw new HotelException("Choose Standard, Deluxe or Suite.");
        };
        int count = jdbcTemplate.update("""
                INSERT INTO silkroad.rooms(room_id, room_number, floor, room_type, price, capacity, availability)
                SELECT ?,?,?,?,?,?,? WHERE NOT EXISTS (SELECT 1 FROM silkroad.rooms WHERE room_number=?)
                ON CONFLICT DO NOTHING
                """, prefix + number, number, room.getFloor(), type, room.getPrice(),
                room.getCapacity(), room.isAvailability(), number);
        if (count == 0) throw new HotelException("Duplicate room number or ID.");
        return getRoomById(number);
    }

    public void updateRoom(int roomNumber, HotelRoom updatedRoom) {
        validate(updatedRoom);
        HotelRoom room = lockRoom(roomNumber);
        if (jdbcTemplate.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM silkroad.reservations
                WHERE room_id=? AND NOT cancelled AND departure>CURRENT_DATE AND party>?)
                """, Boolean.class, room.getRoomId(), updatedRoom.getCapacity()))
            throw new HotelException("Existing stay needs more beds.");
        jdbcTemplate.update("""
                UPDATE silkroad.rooms SET floor=?, price=?, capacity=?, availability=? WHERE room_id=?
                """, updatedRoom.getFloor(), updatedRoom.getPrice(), updatedRoom.getCapacity(),
                updatedRoom.isAvailability(), room.getRoomId());
    }

    public void setClean(int roomNumber, boolean clean) {
        HotelRoom room = lockRoom(roomNumber);
        if (clean) room.cleanRoom();
        else room.markDirty();
        jdbcTemplate.update("""
                INSERT INTO silkroad.housekeeping(room_id, clean) VALUES (?,?)
                ON CONFLICT (room_id) DO UPDATE SET clean=EXCLUDED.clean
                """, room.getRoomId(), room.isClean());
    }

    public void deleteRoom(int roomNumber) {
        HotelRoom room = lockRoom(roomNumber);
        int count = jdbcTemplate.update("""
                DELETE FROM silkroad.rooms WHERE room_id=? AND NOT EXISTS
                (SELECT 1 FROM silkroad.reservations WHERE room_id=?)
                """, room.getRoomId(), room.getRoomId());
        if (count == 0) throw new HotelException("Room has reservation history.");
    }
}
