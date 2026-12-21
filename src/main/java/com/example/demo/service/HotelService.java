package com.example.demo.service;

import com.example.demo.model.*;
import org.springframework.jdbc.core.JdbcTemplate;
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
public class HotelService {
    private final JdbcTemplate jdbcTemplate;

    public HotelService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void dates(LocalDate start, LocalDate end) {
        if (start.isBefore(LocalDate.now()) || !end.isAfter(start)
                || ChronoUnit.DAYS.between(start, end) > 90)
            throw new HotelException("Choose 1–90 nights starting today or later.");
    }

    public boolean free(HotelRoom room, LocalDate start, LocalDate end) {
        if (!room.isAvailability() || !room.isClean()) return false;
        return !jdbcTemplate.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM silkroad.reservations WHERE room_id=? AND NOT cancelled
                    AND arrival < ? AND departure > ?)
                """, Boolean.class, room.getRoomId(), end, start);
    }
}
