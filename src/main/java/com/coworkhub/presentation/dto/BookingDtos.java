package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.BookingStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

public final class BookingDtos {
    private BookingDtos() {}
    public record ServiceInput(@NotNull @Positive Long serviceId, @NotNull @Positive Integer quantity) {}
    public record BookingInput(@NotNull @Positive Long roomId,@NotNull @Positive Long memberId,
        @NotNull LocalDateTime startTime,@NotNull LocalDateTime endTime,@NotNull @Positive Integer attendees,
        List<@NotNull @Valid ServiceInput> services) {}
    public record ItemOutput(Long id, Long serviceId, int quantity, BigDecimal appliedUnitPrice) {}
    public record BookingOutput(Long id,Long roomId,Long memberId,LocalDateTime startTime,LocalDateTime endTime,
        int attendees,BookingStatus status,BigDecimal roomCost,BigDecimal servicesCost,BigDecimal totalCost,
        BigDecimal cancellationFee,List<ItemOutput> items) {}
}
