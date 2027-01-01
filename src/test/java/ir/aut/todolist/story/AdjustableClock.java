package ir.aut.todolist.story;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

class AdjustableClock extends Clock {
    private LocalDate today;

    AdjustableClock(LocalDate today) {
        this.today = today;
    }

    void moveTo(LocalDate date) {
        today = date;
    }

    @Override
    public Instant instant() {
        return today.atStartOfDay(ZoneOffset.UTC).toInstant();
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        throw new UnsupportedOperationException();
    }
}
