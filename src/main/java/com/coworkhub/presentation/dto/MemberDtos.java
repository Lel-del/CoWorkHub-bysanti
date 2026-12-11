package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.MemberStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.YearMonth;

public final class MemberDtos {
    private MemberDtos() {}
    public record CreateMember(@NotBlank String documentNumber, @NotBlank String fullName, @NotBlank @Email String email,
                               @NotNull @Positive Long planId, @NotBlank String username, @NotBlank @Size(max=72) String password) {}
    public record UpdateMember(@NotBlank String fullName, @NotBlank @Email String email, @NotNull @Positive Long planId) {}
    public record MemberOutput(Long id, String documentNumber, String fullName, String email, MemberStatus status, Long planId, String username) {}
    public record Consumption(YearMonth month, BigDecimal includedHours, BigDecimal usedHours, BigDecimal remainingHours, BigDecimal excessHours) {}
}
