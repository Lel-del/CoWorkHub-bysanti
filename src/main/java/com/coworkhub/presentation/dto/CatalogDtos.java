package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.RoomType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Set;

public final class CatalogDtos {
    private CatalogDtos() {}
    public record LocationInput(@NotBlank String name, @NotBlank String city, @NotBlank String address,
                                @NotNull LocalTime openingTime, @NotNull LocalTime closingTime) {}
    public record LocationOutput(Long id, String name, String city, String address, LocalTime openingTime, LocalTime closingTime) {}
    public record RoomInput(@NotBlank String name, @NotNull RoomType type, @NotNull @Positive Integer capacity,
                            @NotNull @DecimalMin("0") @Digits(integer=10,fraction=2) BigDecimal hourlyRate, @NotNull Boolean active,
                            @NotNull @Positive Long locationId, Set<@NotNull @Positive Long> equipmentIds) {}
    public record RoomOutput(Long id, String name, RoomType type, int capacity, BigDecimal hourlyRate, boolean active,
                             Long locationId, Set<Long> equipmentIds) {}
    public record EquipmentInput(@NotBlank String name) {}
    public record EquipmentOutput(Long id, String name) {}
    public record AdditionalServiceInput(@NotBlank String name, @NotNull @DecimalMin("0") @Digits(integer=10,fraction=2) BigDecimal unitPrice) {}
    public record AdditionalServiceOutput(Long id, String name, BigDecimal unitPrice) {}
    public record MembershipPlanInput(@NotBlank String name,
         @NotNull @DecimalMin("0") @Digits(integer=6,fraction=2) BigDecimal includedHoursPerMonth,
         @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal overageDiscount,
         @NotNull @PositiveOrZero Integer maxActiveBookings) {}
    public record MembershipPlanOutput(Long id, String name, BigDecimal includedHoursPerMonth,
         BigDecimal overageDiscount, int maxActiveBookings) {}
}
