package com.coworkhub;

import com.coworkhub.business.BookingRules;
import com.coworkhub.persistence.entity.BookingStatus;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

class BookingRulesTest {
    private final LocalDateTime now = LocalDateTime.of(2030, 6, 3, 8, 0);
    private final LocalDateTime start = now.plusHours(1);
    private final LocalTime opening = LocalTime.of(8, 0);
    private final LocalTime closing = LocalTime.of(18, 0);

    @Test
    void contiguousIntervalsDoNotOverlap() {
        assertFalse(BookingRules.overlaps(start, start.plusHours(1),
                start.plusHours(1), start.plusHours(2)));
        assertTrue(BookingRules.overlaps(start, start.plusHours(1),
                start.plusMinutes(30), start.plusMinutes(90)));
    }

    @Test
    void intervalMustRespectDurationAndHours() {
        assertDoesNotThrow(() -> BookingRules.validateInterval(start, start.plusHours(1), opening, closing, now));
        var duration = assertThrows(BookingRules.RuleViolation.class,
                () -> BookingRules.validateInterval(start, start.plusMinutes(45), opening, closing, now));
        assertEquals("RN-02", duration.getCode());
        var anticipation = assertThrows(BookingRules.RuleViolation.class,
                () -> BookingRules.validateInterval(now.plusMinutes(59), now.plusMinutes(119), opening, closing, now));
        assertEquals("RN-03", anticipation.getCode());
    }

    @Test
    void includedHoursAndDiscountReduceCost() {
        assertEquals(new BigDecimal("120.00"),
                BookingRules.roomCost(new BigDecimal("2.5"), BigDecimal.ONE,
                        new BigDecimal("100"), new BigDecimal("20")));
    }

    @Test
    void cancellationBoundaries() {
        BigDecimal cost = new BigDecimal("100");
        assertEquals(new BigDecimal("0.00"), BookingRules.cancellationFee(now.plusHours(24), now, cost));
        assertEquals(new BigDecimal("50.00"), BookingRules.cancellationFee(now.plusHours(5), now, cost));
        assertEquals(new BigDecimal("50.00"), BookingRules.cancellationFee(now.plusHours(2), now, cost));
        var rule = assertThrows(BookingRules.RuleViolation.class,
                () -> BookingRules.cancellationFee(now.plusHours(1), now, cost));
        assertEquals("RN-08", rule.getCode());
    }

    @Test
    void cancelledCannotBeConfirmed() {
        assertDoesNotThrow(() -> BookingRules.validateTransition(BookingStatus.PENDING, BookingStatus.CONFIRMED));
        assertDoesNotThrow(() -> BookingRules.validateTransition(BookingStatus.CONFIRMED, BookingStatus.COMPLETED));
        var rule = assertThrows(BookingRules.RuleViolation.class,
                () -> BookingRules.validateTransition(BookingStatus.CANCELLED, BookingStatus.CONFIRMED));
        assertEquals("RN-09", rule.getCode());
    }
}
