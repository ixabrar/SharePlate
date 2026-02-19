package com.shareplate.repository;

import com.shareplate.entity.FoodRequest;
import com.shareplate.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodRequestRepository extends JpaRepository<FoodRequest, Long> {

    List<FoodRequest> findByDonationId(Long donationId);

    List<FoodRequest> findByStatus(RequestStatus status);

    @Query("SELECT fr FROM FoodRequest fr WHERE fr.donation.donor.id = :donorId")
    List<FoodRequest> findByDonorId(@Param("donorId") Long donorId);

    @Query("SELECT fr FROM FoodRequest fr WHERE fr.receiver.id = :receiverId")
    List<FoodRequest> findByReceiverId(@Param("receiverId") Long receiverId);

    @Query("SELECT fr FROM FoodRequest fr WHERE fr.donation.id = :donationId AND fr.status = :status")
    List<FoodRequest> findByDonationIdAndStatus(@Param("donationId") Long donationId, @Param("status") RequestStatus status);
}