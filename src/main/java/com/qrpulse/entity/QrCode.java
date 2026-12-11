package com.qrpulse.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "qr_codes", indexes = {
        @Index(name = "idx_qr_short_code", columnList = "short_code", unique = true)
})
public class QrCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser owner;

    @Column(name = "short_code", nullable = false, unique = true, length = 12)
    private String shortCode;

    @Column(nullable = false)
    private String title;

    @Column(name = "destination_url", nullable = false, length = 2048)
    private String destinationUrl;

    /** ACTIVE ya PAUSED */
    @Column(nullable = false)
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    /** Null matlab QR kabhi expire nahi hoga. */
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    /** Null matlab kitne bhi scan allowed. */
    @Column(name = "max_scans")
    private Integer maxScans;

    /** BCrypt hash. Null matlab QR par password nahi hai. */
    @Column(name = "password_hash", length = 100)
    private String passwordHash;

    public Long getId() { return id; }
    public AppUser getOwner() { return owner; }
    public void setOwner(AppUser owner) { this.owner = owner; }
    public String getShortCode() { return shortCode; }
    public void setShortCode(String shortCode) { this.shortCode = shortCode; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDestinationUrl() { return destinationUrl; }
    public void setDestinationUrl(String destinationUrl) { this.destinationUrl = destinationUrl; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    public Integer getMaxScans() { return maxScans; }
    public void setMaxScans(Integer maxScans) { this.maxScans = maxScans; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public boolean isActive() { return "ACTIVE".equals(status); }
    public boolean isExpired() { return expiresAt != null && LocalDateTime.now().isAfter(expiresAt); }
    public boolean isPasswordProtected() { return passwordHash != null; }
}
