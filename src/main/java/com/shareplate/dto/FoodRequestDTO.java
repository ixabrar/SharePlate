package com.shareplate.dto;

import com.shareplate.enums.RequestStatus;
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
public class FoodRequestDTO {

    private Long id;

    @NotNull(message = "Donation ID is required")
    private Long donationId;

    private String donationFoodName;
    private String donorName;

    private Long receiverId;
    private String receiverName;

    private String message;

    private Integer requestedQuantity;

    private RequestStatus status;

    private LocalDateTime requestDate;
    private LocalDateTime responseDate;

    private String rejectionReason;
}