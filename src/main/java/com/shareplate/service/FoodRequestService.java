package com.shareplate.service;

import com.shareplate.dto.FoodRequestDTO;
import com.shareplate.entity.Donation;
import com.shareplate.entity.FoodRequest;
import com.shareplate.entity.User;
import com.shareplate.enums.DonationStatus;
import com.shareplate.enums.RequestStatus;
import com.shareplate.repository.DonationRepository;
import com.shareplate.repository.FoodRequestRepository;
import com.shareplate.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FoodRequestService {

    private final FoodRequestRepository requestRepository;
    private final DonationRepository donationRepository;
    private final UserRepository userRepository;

    @Transactional
    public FoodRequestDTO createRequest(FoodRequestDTO requestDTO) {
        User currentUser = getCurrentUser();

        if (!"RECEIVER".equals(currentUser.getRole().name())) {
            throw new RuntimeException("Only receivers can create requests");
        }

        Donation donation = donationRepository.findById(requestDTO.getDonationId())
                .orElseThrow(() -> new RuntimeException("Donation not found"));

        if (donation.getStatus() != DonationStatus.AVAILABLE) {
            throw new RuntimeException("This donation is no longer available");
        }

        boolean hasPendingRequest = requestRepository
                .findByDonationIdAndStatus(donation.getId(), RequestStatus.PENDING)
                .stream()
                .anyMatch(req -> req.getReceiver().getId().equals(currentUser.getId()));

        if (hasPendingRequest) {
            throw new RuntimeException("You already have a pending request for this donation");
        }

        FoodRequest request = FoodRequest.builder()
                .donation(donation)
                .receiver(currentUser)
                .message(requestDTO.getMessage())
                .requestedQuantity(requestDTO.getRequestedQuantity())
                .status(RequestStatus.PENDING)
                .build();

        donation.setStatus(DonationStatus.PENDING);
        donationRepository.save(donation);

        FoodRequest savedRequest = requestRepository.save(request);
        return mapToDTO(savedRequest);
    }

    @Transactional
    public FoodRequestDTO approveRequest(Long requestId) {
        FoodRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        User currentUser = getCurrentUser();

        if (!request.getDonation().getDonor().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Only the donor can approve requests");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException("Only pending requests can be approved");
        }

        request.setStatus(RequestStatus.APPROVED);
        request.setResponseDate(LocalDateTime.now());

        Donation donation = request.getDonation();
        donation.setStatus(DonationStatus.COMPLETED);

        List<FoodRequest> otherRequests = requestRepository
                .findByDonationIdAndStatus(donation.getId(), RequestStatus.PENDING)
                .stream()
                .filter(req -> !req.getId().equals(requestId))
                .collect(Collectors.toList());

        for (FoodRequest otherRequest : otherRequests) {
            otherRequest.setStatus(RequestStatus.REJECTED);
            otherRequest.setResponseDate(LocalDateTime.now());
            otherRequest.setRejectionReason("Another request was approved");
            requestRepository.save(otherRequest);
        }

        donationRepository.save(donation);
        FoodRequest approvedRequest = requestRepository.save(request);

        return mapToDTO(approvedRequest);
    }

    @Transactional
    public FoodRequestDTO rejectRequest(Long requestId, String reason) {
        FoodRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        User currentUser = getCurrentUser();

        if (!request.getDonation().getDonor().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Only the donor can reject requests");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException("Only pending requests can be rejected");
        }

        request.setStatus(RequestStatus.REJECTED);
        request.setResponseDate(LocalDateTime.now());
        request.setRejectionReason(reason);

        long pendingCount = requestRepository
                .findByDonationIdAndStatus(request.getDonation().getId(), RequestStatus.PENDING)
                .stream()
                .filter(req -> !req.getId().equals(requestId))
                .count();

        if (pendingCount == 0) {
            Donation donation = request.getDonation();
            donation.setStatus(DonationStatus.AVAILABLE);
            donationRepository.save(donation);
        }

        FoodRequest rejectedRequest = requestRepository.save(request);
        return mapToDTO(rejectedRequest);
    }

    @Transactional
    public FoodRequestDTO cancelRequest(Long requestId) {
        FoodRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        User currentUser = getCurrentUser();

        if (!request.getReceiver().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Only the receiver can cancel their requests");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException("Only pending requests can be cancelled");
        }

        request.setStatus(RequestStatus.CANCELLED);

        long otherPendingCount = requestRepository
                .findByDonationIdAndStatus(request.getDonation().getId(), RequestStatus.PENDING)
                .stream()
                .filter(req -> !req.getId().equals(requestId))
                .count();

        if (otherPendingCount == 0) {
            Donation donation = request.getDonation();
            donation.setStatus(DonationStatus.AVAILABLE);
            donationRepository.save(donation);
        }

        FoodRequest cancelledRequest = requestRepository.save(request);
        return mapToDTO(cancelledRequest);
    }

    public List<FoodRequestDTO> getRequestsForMyDonations() {
        User currentUser = getCurrentUser();
        List<FoodRequest> requests = requestRepository.findByDonorId(currentUser.getId());
        return requests.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<FoodRequestDTO> getMyRequests() {
        User currentUser = getCurrentUser();
        List<FoodRequest> requests = requestRepository.findByReceiverId(currentUser.getId());
        return requests.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<FoodRequestDTO> getRequestsByDonation(Long donationId) {
        List<FoodRequest> requests = requestRepository.findByDonationId(donationId);
        return requests.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public FoodRequestDTO getRequestById(Long id) {
        FoodRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        return mapToDTO(request);
    }

    private User getCurrentUser() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private FoodRequestDTO mapToDTO(FoodRequest request) {
        return FoodRequestDTO.builder()
                .id(request.getId())
                .donationId(request.getDonation().getId())
                .donationFoodName(request.getDonation().getFoodName())
                .donorName(request.getDonation().getDonor().getName())
                .receiverId(request.getReceiver().getId())
                .receiverName(request.getReceiver().getName())
                .message(request.getMessage())
                .requestedQuantity(request.getRequestedQuantity())
                .status(request.getStatus())
                .requestDate(request.getRequestDate())
                .responseDate(request.getResponseDate())
                .rejectionReason(request.getRejectionReason())
                .build();
    }
}