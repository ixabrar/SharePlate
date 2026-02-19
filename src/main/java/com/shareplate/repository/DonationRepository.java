package com.shareplate.repository;

import com.shareplate.entity.Donation;
import com.shareplate.entity.User;
import com.shareplate.enums.DonationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {

    List<Donation> findByDonor(User donor);

    List<Donation> findByStatus(DonationStatus status);

    List<Donation> findByDonorAndStatus(User donor, DonationStatus status);

    @Query("SELECT d FROM Donation d WHERE d.status = 'AVAILABLE' AND d.pickupDeadline > CURRENT_TIMESTAMP")
    List<Donation> findAllAvailable();

    @Query("SELECT d FROM Donation d WHERE d.donor.id = :userId")
    List<Donation> findByDonorId(@Param("userId") Long userId);
}