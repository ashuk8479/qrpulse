package com.qrpulse.repository;

import com.qrpulse.entity.QrCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface QrCodeRepository extends JpaRepository<QrCode, Long> {
    Optional<QrCode> findByShortCode(String shortCode);
    boolean existsByShortCode(String shortCode);
    List<QrCode> findByOwnerEmailOrderByCreatedAtDesc(String email);
    Optional<QrCode> findByIdAndOwnerEmail(Long id, String email);
    long countByOwnerId(Long ownerId);

    /** Admin page ke liye: owner bhi saath load karo (open-in-view false hai). */
    @Query("select q from QrCode q join fetch q.owner order by q.createdAt desc")
    List<QrCode> findAllWithOwner();
}
