package com.shareplate.controller;

import com.shareplate.dto.DonationDTO;
import com.shareplate.enums.DonationStatus;
import com.shareplate.service.DonationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donations")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DonationController {

    private final DonationService donationService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<DonationDTO> createDonation(@Valid @RequestBody DonationDTO donationDTO) {
        return new ResponseEntity<>(donationService.createDonation(donationDTO), HttpStatus.CREATED);
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<DonationDTO> updateDonation(
            @PathVariable Long id,
            @Valid @RequestBody DonationDTO donationDTO) {
        return ResponseEntity.ok(donationService.updateDonation(id, donationDTO));
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<Void> deleteDonation(@PathVariable Long id) {
        donationService.deleteDonation(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<DonationDTO> updateStatus(
            @PathVariable Long id,
            @RequestParam DonationStatus status) {
        return ResponseEntity.ok(donationService.updateDonationStatus(id, status));
    }

    @GetMapping("/list")
    public ResponseEntity<List<DonationDTO>> getAvailableDonations() {
        return ResponseEntity.ok(donationService.getAvailableDonations());
    }

    @GetMapping("/my-donations")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<List<DonationDTO>> getMyDonations() {
        return ResponseEntity.ok(donationService.getMyDonations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DonationDTO> getDonationById(@PathVariable Long id) {
        return ResponseEntity.ok(donationService.getDonationById(id));
    }
}