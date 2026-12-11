package com.coworkhub.business;

import com.coworkhub.persistence.entity.BookingStatus;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class BookingRules {

    private BookingRules() {}

    public static void validateInterval(LocalDateTime start, LocalDateTime end,
                                        LocalTime opening, LocalTime closing, LocalDateTime now) {
        Duration duration = Duration.between(start, end);
        long minutes = duration.toMinutes();
        if (!start.toLocalDate().equals(end.toLocalDate()) || minutes < 30
                || minutes > 480 || minutes % 30 != 0
                || !duration.equals(Duration.ofMinutes(minutes))) {
            throw new RuleViolation("RN-02", "La reserva debe durar de 30 minutos a 8 horas, en múltiplos de 30 y en un mismo día");
        }
        if (start.isBefore(now.plusHours(1)) || start.toLocalTime().isBefore(opening)
                || end.toLocalTime().isAfter(closing)) {
            throw new RuleViolation("RN-03", "La reserva debe respetar el horario y la anticipación mínima de una hora");
        }
    }

    public static boolean overlaps(LocalDateTime firstStart, LocalDateTime firstEnd,
                                   LocalDateTime secondStart, LocalDateTime secondEnd) {
        return firstStart.isBefore(secondEnd) && firstEnd.isAfter(secondStart);
    }

    public static BigDecimal hours(LocalDateTime start, LocalDateTime end) {
        return BigDecimal.valueOf(Duration.between(start, end).toMinutes())
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.UNNECESSARY);
    }

    public static BigDecimal roomCost(BigDecimal hours, BigDecimal availableHours,
                                      BigDecimal hourlyRate, BigDecimal discountPercentage) {
        BigDecimal excess = hours.subtract(availableHours.max(BigDecimal.ZERO)).max(BigDecimal.ZERO);
        BigDecimal factor = BigDecimal.ONE.subtract(discountPercentage.movePointLeft(2));
        return excess.multiply(hourlyRate).multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal cancellationFee(LocalDateTime start, LocalDateTime now, BigDecimal roomCost) {
        if (!start.isBefore(now.plusHours(24))) {
            return BigDecimal.ZERO.setScale(2);
        }
        if (start.isBefore(now.plusHours(2))) {
            throw new RuleViolation("RN-08", "No se puede cancelar con menos de dos horas de anticipación");
        }
        return roomCost.multiply(new BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP);
    }

    public static void validateTransition(BookingStatus from, BookingStatus to) {
        boolean allowed = switch (from) {
            case PENDING -> to == BookingStatus.CONFIRMED || to == BookingStatus.CANCELLED;
            case CONFIRMED -> to == BookingStatus.COMPLETED || to == BookingStatus.CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
        if (!allowed) {
            throw new RuleViolation("RN-09", "Transición de estado no permitida");
        }
    }

    public static class RuleViolation extends RuntimeException {
        private final String code;

        public RuleViolation(String code, String message) {
            super(message);
            this.code = code;
        }

        public String getCode() {
            return code;
        }
    }
}
