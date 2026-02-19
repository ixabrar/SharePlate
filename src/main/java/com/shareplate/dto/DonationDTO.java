package com.shareplate.dto;

import com.shareplate.enums.DonationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DonationDTO {

    private Long id;

    @NotBlank(message = "Food name is required")
    private String foodName;

    private String description;

    @NotBlank(message = "Quantity is required")  // Changed from @NotNull
    private String quantity;                      // Changed from Integer to String

    @NotNull(message = "Pickup deadline is required")
    private LocalDateTime pickupDeadline;

    private String pickupLocation;

    private String specialInstructions;

    private DonationStatus status;

    private Long donorId;

    private String donorName;

    private LocalDateTime createdAt;
}