package com.qrpulse.repository;

import com.qrpulse.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    List<Feedback> findByQrIdOrderByCreatedAtDesc(Long qrId);

    long countByQrId(Long qrId);

    @Query("select avg(f.rating) from Feedback f where f.qr.id = :qrId")
    Double averageForQr(@Param("qrId") Long qrId);

    /** Dashboard ke liye: har QR ka average aur count ek query mein. */
    @Query("select f.qr.id, avg(f.rating), count(f) from Feedback f "
            + "where f.qr.owner.email = :email group by f.qr.id")
    List<Object[]> summaryPerQrForOwner(@Param("email") String email);

    @Modifying
    @Query("delete from Feedback f where f.qr.id = :qrId")
    void deleteByQrId(@Param("qrId") Long qrId);
}
