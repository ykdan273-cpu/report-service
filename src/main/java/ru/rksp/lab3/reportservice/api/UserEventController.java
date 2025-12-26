package ru.rksp.lab3.reportservice.api;

import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import ru.rksp.lab3.reportservice.entity.UserEvent;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/events")
public class UserEventController {

    private final JdbcTemplate jdbcTemplate;

    public UserEventController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> write(@RequestBody List<UserEvent> events) {
        String sql = "INSERT INTO analytics.user_events (event_date, event_time, id, event_type) VALUES (?, ?, ?, ?)";

        jdbcTemplate.batchUpdate(sql, events, 500, (ps, e) -> {
            var utc = e.getEventTime().withOffsetSameInstant(ZoneOffset.UTC);
            ps.setDate(1, Date.valueOf(utc.toLocalDate()));
            ps.setTimestamp(2, Timestamp.valueOf(utc.toLocalDateTime()));
            ps.setLong(3, ThreadLocalRandom.current().nextLong(Long.MAX_VALUE));
            ps.setString(4, e.getEventType());
        });

        return ResponseEntity.status(201).body(Map.of());
    }
}
