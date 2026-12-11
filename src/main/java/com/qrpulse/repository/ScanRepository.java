package com.qrpulse.repository;

import com.qrpulse.entity.Scan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ScanRepository extends JpaRepository<Scan, Long> {

    long countByQrId(Long qrId);

    @Query("select s.qr.id, count(s) from Scan s where s.qr.owner.email = :email group by s.qr.id")
    List<Object[]> countPerQrForOwner(@Param("email") String email);

    @Modifying
    @Query("delete from Scan s where s.qr.id = :qrId")
    void deleteByQrId(@Param("qrId") Long qrId);

    @Query("select s.deviceType, count(s) from Scan s where s.qr.id = :qrId group by s.deviceType")
    List<Object[]> countByDevice(@Param("qrId") Long qrId);

    @Query("select s.os, count(s) from Scan s where s.qr.id = :qrId group by s.os")
    List<Object[]> countByOs(@Param("qrId") Long qrId);

    @Query("select s.browser, count(s) from Scan s where s.qr.id = :qrId group by s.browser")
    List<Object[]> countByBrowser(@Param("qrId") Long qrId);

    @Query("select function('date', s.scannedAt), count(s) from Scan s "
            + "where s.qr.id = :qrId and s.scannedAt >= :from "
            + "group by function('date', s.scannedAt)")
    List<Object[]> countDaily(@Param("qrId") Long qrId, @Param("from") java.time.LocalDateTime from);

    @Query("select count(s) from Scan s where s.qr.owner.id = :ownerId")
    long countByOwnerId(@Param("ownerId") Long ownerId);

    @Query("select s.qr.id, count(s) from Scan s group by s.qr.id")
    List<Object[]> countPerQr();
}
