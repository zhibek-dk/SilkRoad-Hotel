package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseCheck implements CommandLineRunner {

    private final JdbcTemplate jdbc;

    public DatabaseCheck(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        System.out.println("HOTEL DB " + jdbc.queryForMap("""
            SELECT current_database() AS db,
                   current_user AS username,
                   inet_server_addr() AS host,
                   inet_server_port() AS port,
                   to_regclass('silkroad.extras') AS extras,
                   to_regclass('silkroad.reservations') AS reservations,
                   to_regclass('silkroad.reservation_extras') AS links
            """));
    }
}
