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

    /** True matlab scan par seedha redirect nahi, apna contact page khulega. */
    @Column(name = "landing_enabled")
    private Boolean landingEnabled;

    @Column(length = 32)
    private String phone;

    @Column(length = 32)
    private String whatsapp;

    @Column(name = "maps_url", length = 1024)
    private String mapsUrl;

    @Column(length = 512)
    private String description;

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

    public Boolean getLandingEnabled() { return landingEnabled; }
    public void setLandingEnabled(Boolean landingEnabled) { this.landingEnabled = landingEnabled; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getWhatsapp() { return whatsapp; }
    public void setWhatsapp(String whatsapp) { this.whatsapp = whatsapp; }
    public String getMapsUrl() { return mapsUrl; }
    public void setMapsUrl(String mapsUrl) { this.mapsUrl = mapsUrl; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isLandingEnabled() { return Boolean.TRUE.equals(landingEnabled); }
    public boolean isActive() { return "ACTIVE".equals(status); }
    public boolean isExpired() { return expiresAt != null && LocalDateTime.now().isAfter(expiresAt); }
    public boolean isPasswordProtected() { return passwordHash != null; }
}
