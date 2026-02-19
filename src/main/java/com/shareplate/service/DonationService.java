package com.shareplate.service;

import com.shareplate.dto.DonationDTO;
import com.shareplate.entity.Donation;
import com.shareplate.entity.User;
import com.shareplate.enums.DonationStatus;
import com.shareplate.repository.DonationRepository;
import com.shareplate.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DonationService {

    private final DonationRepository donationRepository;
    private final UserRepository userRepository;

    @Transactional
    public DonationDTO createDonation(DonationDTO donationDTO) {
        User currentUser = getCurrentUser();

        Donation donation = Donation.builder()
                .donor(currentUser)
                .foodName(donationDTO.getFoodName())
                .description(donationDTO.getDescription())
                .quantity(donationDTO.getQuantity())
                .pickupDeadline(donationDTO.getPickupDeadline())
                .pickupLocation(donationDTO.getPickupLocation())
                .specialInstructions(donationDTO.getSpecialInstructions())
                .status(DonationStatus.AVAILABLE)
                .build();

        Donation savedDonation = donationRepository.save(donation);
        return mapToDTO(savedDonation);
    }

    @Transactional
    public DonationDTO updateDonation(Long id, DonationDTO donationDTO) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donation not found"));

        User currentUser = getCurrentUser();

        if (!donation.getDonor().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only update your own donations");
        }

        if (donation.getStatus() != DonationStatus.AVAILABLE) {
            throw new RuntimeException("Can only update available donations");
        }

        donation.setFoodName(donationDTO.getFoodName());
        donation.setDescription(donationDTO.getDescription());
        donation.setQuantity(donationDTO.getQuantity());
        donation.setPickupDeadline(donationDTO.getPickupDeadline());
        donation.setPickupLocation(donationDTO.getPickupLocation());
        donation.setSpecialInstructions(donationDTO.getSpecialInstructions());

        Donation updatedDonation = donationRepository.save(donation);
        return mapToDTO(updatedDonation);
    }

    @Transactional
    public void deleteDonation(Long id) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donation not found"));

        User currentUser = getCurrentUser();

        if (!donation.getDonor().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only delete your own donations");
        }

        if (donation.getStatus() != DonationStatus.AVAILABLE) {
            throw new RuntimeException("Can only delete available donations");
        }

        donationRepository.delete(donation);
    }

    @Transactional
    public DonationDTO updateDonationStatus(Long id, DonationStatus status) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donation not found"));

        User currentUser = getCurrentUser();

        if (!donation.getDonor().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only update your own donations");
        }

        donation.setStatus(status);
        Donation updatedDonation = donationRepository.save(donation);
        return mapToDTO(updatedDonation);
    }

    public List<DonationDTO> getAvailableDonations() {
        List<Donation> donations = donationRepository.findAllAvailable();
        return donations.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<DonationDTO> getMyDonations() {
        User currentUser = getCurrentUser();
        List<Donation> donations = donationRepository.findByDonor(currentUser);
        return donations.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public DonationDTO getDonationById(Long id) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donation not found"));
        return mapToDTO(donation);
    }

    private User getCurrentUser() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private DonationDTO mapToDTO(Donation donation) {
        return DonationDTO.builder()
                .id(donation.getId())
                .foodName(donation.getFoodName())
                .description(donation.getDescription())
                .quantity(donation.getQuantity())
                .pickupDeadline(donation.getPickupDeadline())
                .pickupLocation(donation.getPickupLocation())
                .specialInstructions(donation.getSpecialInstructions())
                .status(donation.getStatus())
                .donorId(donation.getDonor().getId())
                .donorName(donation.getDonor().getName())
                .createdAt(donation.getCreatedAt())
                .build();
    }
}