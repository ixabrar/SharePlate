package com.shareplate.controller;

import com.shareplate.dto.FoodRequestDTO;
import com.shareplate.service.FoodRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RequestController {

    private final FoodRequestService requestService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('RECEIVER')")
    public ResponseEntity<FoodRequestDTO> createRequest(@Valid @RequestBody FoodRequestDTO requestDTO) {
        return new ResponseEntity<>(requestService.createRequest(requestDTO), HttpStatus.CREATED);
    }

    @PostMapping("/{requestId}/approve")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<FoodRequestDTO> approveRequest(@PathVariable Long requestId) {
        return ResponseEntity.ok(requestService.approveRequest(requestId));
    }

    @PostMapping("/{requestId}/reject")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<FoodRequestDTO> rejectRequest(
            @PathVariable Long requestId,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(requestService.rejectRequest(requestId, reason));
    }

    @PostMapping("/{requestId}/cancel")
    @PreAuthorize("hasRole('RECEIVER')")
    public ResponseEntity<FoodRequestDTO> cancelRequest(@PathVariable Long requestId) {
        return ResponseEntity.ok(requestService.cancelRequest(requestId));
    }

    @GetMapping("/my-donations")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<List<FoodRequestDTO>> getRequestsForMyDonations() {
        return ResponseEntity.ok(requestService.getRequestsForMyDonations());
    }

    @GetMapping("/my-requests")
    @PreAuthorize("hasRole('RECEIVER')")
    public ResponseEntity<List<FoodRequestDTO>> getMyRequests() {
        return ResponseEntity.ok(requestService.getMyRequests());
    }

    @GetMapping("/donation/{donationId}")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<List<FoodRequestDTO>> getRequestsByDonation(@PathVariable Long donationId) {
        return ResponseEntity.ok(requestService.getRequestsByDonation(donationId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FoodRequestDTO> getRequestById(@PathVariable Long id) {
        return ResponseEntity.ok(requestService.getRequestById(id));
    }
}