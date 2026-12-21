package com.example.demo;

import com.example.demo.service.*;
import com.example.demo.model.HotelRoom;
import org.springframework.test.context.jdbc.Sql;
import com.example.demo.service.ReservationService.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.Set;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties={"hotel.password=test-only","spring.sql.init.data-locations=classpath:test-extras.sql","spring.datasource.url=${TEST_DB_URL:jdbc:postgresql://localhost:5432/hotel_test}"})
@Transactional
@Sql("/sample-rooms.sql")
class HotelTest {
    @Test void originalRoomTypes() {
        var types = hotel.getAllRooms().stream().map(r -> r.getClass().getSimpleName()).toList();
        assertTrue(types.containsAll(java.util.List.of("StandartRoom", "DeluxeRoom", "SuiteRoom")));
    }
    @Autowired HotelRoomService hotel;
    @Autowired ReservationService reservations;
    LocalDate day = LocalDate.now().plusDays(3);

    Stay stay(int party, int nights) {
        return new Stay("Alex", "123456789", 101, party, day, day.plusDays(nights), Set.of(reservations.extras().stream().filter(e -> e.getName().equals("Airport pickup")).findFirst().orElseThrow().getId()));
    }

    @Test void reservationLifecycle() {
        var receipt = reservations.reserve(stay(2, 2));
        assertEquals(new BigDecimal("445.00"), receipt.total());
        assertThrows(HotelException.class, () -> reservations.reserve(stay(1, 1)));
    }

    @Test void cancellationAndAdjacentDates() {
        var receipt = reservations.reserve(stay(1, 2));
        assertTrue(hotel.available(day.plusDays(2), day.plusDays(3), 1).stream()
                .anyMatch(r -> r.getRoomNumber() == 101));
        reservations.cancel(receipt.reference());
        assertTrue(reservations.history().get(0).isCancelled());
        reservations.reserve(stay(2, 1));
    }

    @Test void capacity() { assertThrows(HotelException.class, () -> reservations.reserve(stay(3, 1))); }
    @Test void dates() { assertThrows(HotelException.class, () -> reservations.reserve(stay(1, 0))); }

    @Test void roomCrud() {
        HotelRoom room = new HotelRoom(501, 5, 150, 3, true);
        hotel.addRoom(room);
        assertEquals("S-501", hotel.getRoomById(501).getRoomId());
        room.setCapacity(4);
        room.setFloor(6);
        hotel.updateRoom(501, room);
        assertEquals(4, hotel.getRoomById(501).getCapacity());
        assertEquals(6, hotel.getRoomById(501).getFloor());
        hotel.deleteRoom(501);
        assertThrows(HotelException.class, () -> hotel.getRoomById(501));
    }

    @Test void unavailableRoomCannotBeBooked() {
        assertFalse(hotel.getRoomById(102).isAvailability());
        assertThrows(HotelException.class, () -> reservations.reserve(
                new Stay("Alex", "123456789", 102, 1, day, day.plusDays(1), Set.of())));
    }

    @Test void cannotDeleteReservedRoom() {
        reservations.reserve(stay(2, 2));
        assertThrows(HotelException.class, () -> hotel.deleteRoom(101));
    }

    @Test void bookingAndCleaningInterfaces() {
        var room = hotel.getRoomById(101);
        com.example.demo.model.Bookable bookable = room;
        com.example.demo.model.Cleanable cleanable = room;
        room.markDirty();
        assertFalse(bookable.bookRoom());
        cleanable.cleanRoom();
        assertTrue(bookable.bookRoom());
        assertFalse(bookable.bookRoom());
        bookable.cancelBooking();
        assertFalse(room.isBooked());
    }

    @Test void housekeepingPersists() {
        hotel.setClean(101, false);
        assertFalse(hotel.getRoomById(101).isClean());
        assertTrue(hotel.available(day, day.plusDays(1), 1).stream()
                .noneMatch(r -> r.getRoomNumber() == 101));
        hotel.setClean(101, true);
        assertTrue(hotel.getRoomById(101).isClean());
        reservations.reserve(stay(1, 1));
    }
}
