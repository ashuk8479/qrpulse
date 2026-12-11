package com.qrpulse.service;

import com.qrpulse.entity.AppUser;
import com.qrpulse.entity.QrCode;
import com.qrpulse.repository.FeedbackRepository;
import com.qrpulse.repository.QrCodeRepository;
import com.qrpulse.repository.ScanRepository;
import com.qrpulse.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class QrService {

    private static final String ALPHABET = "abcdefghijkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 7;
    private final SecureRandom random = new SecureRandom();

    private final QrCodeRepository qrRepo;
    private final UserRepository userRepo;
    private final ScanRepository scanRepo;
    private final FeedbackRepository feedbackRepo;
    private final PasswordEncoder passwordEncoder;

    public QrService(QrCodeRepository qrRepo, UserRepository userRepo, ScanRepository scanRepo,
                     FeedbackRepository feedbackRepo, PasswordEncoder passwordEncoder) {
        this.qrRepo = qrRepo;
        this.userRepo = userRepo;
        this.scanRepo = scanRepo;
        this.feedbackRepo = feedbackRepo;
        this.passwordEncoder = passwordEncoder;
    }

    /** QR ke extra option (expiry, limit, password, landing page). Form se aata hai. */
    public record Options(LocalDateTime expiresAt, Integer maxScans, String password, boolean clearPassword,
                          boolean landing, String phone, String whatsapp, String mapsUrl, String description) {
    }

    @Transactional
    public QrCode create(String ownerEmail, String title, String url, Options options) {
        AppUser owner = userRepo.findByEmail(ownerEmail).orElseThrow();
        QrCode qr = new QrCode();
        qr.setOwner(owner);
        qr.setTitle(title.trim());
        qr.setDestinationUrl(normalizeUrl(url));
        qr.setShortCode(uniqueCode());
        applyOptions(qr, options);
        return qrRepo.save(qr);
    }

    public List<QrCode> listFor(String email) {
        return qrRepo.findByOwnerEmailOrderByCreatedAtDesc(email);
    }

    public Optional<QrCode> findOwned(Long id, String email) {
        return qrRepo.findByIdAndOwnerEmail(id, email);
    }

    @Transactional
    public void update(Long id, String email, String title, String url, Options options) {
        QrCode qr = qrRepo.findByIdAndOwnerEmail(id, email).orElseThrow();
        qr.setTitle(title.trim());
        qr.setDestinationUrl(normalizeUrl(url));
        applyOptions(qr, options);
    }

    @Transactional
    public void toggle(Long id, String email) {
        QrCode qr = qrRepo.findByIdAndOwnerEmail(id, email).orElseThrow();
        qr.setStatus(qr.isActive() ? "PAUSED" : "ACTIVE");
    }

    @Transactional
    public void delete(Long id, String email) {
        QrCode qr = qrRepo.findByIdAndOwnerEmail(id, email).orElseThrow();
        scanRepo.deleteByQrId(qr.getId());
        feedbackRepo.deleteByQrId(qr.getId());
        qrRepo.delete(qr);
    }

    private void applyOptions(QrCode qr, Options o) {
        if (o.expiresAt() != null && o.expiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Expiry date future ki honi chahiye");
        }
        if (o.maxScans() != null && o.maxScans() < 1) {
            throw new IllegalArgumentException("Scan limit 1 ya usse zyada honi chahiye");
        }
        qr.setExpiresAt(o.expiresAt());
        qr.setMaxScans(o.maxScans());
        qr.setLandingEnabled(o.landing());
        qr.setPhone(blankToNull(o.phone()));
        qr.setWhatsapp(blankToNull(o.whatsapp()));
        qr.setMapsUrl(o.mapsUrl() == null || o.mapsUrl().isBlank() ? null : normalizeUrl(o.mapsUrl()));
        qr.setDescription(blankToNull(o.description()));
        if (o.clearPassword()) {
            qr.setPasswordHash(null);
        } else if (o.password() != null && !o.password().isBlank()) {
            if (o.password().length() < 4) {
                throw new IllegalArgumentException("Password kam se kam 4 character ka ho");
            }
            qr.setPasswordHash(passwordEncoder.encode(o.password()));
        }
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    /** Sirf http/https allow. 'javascript:' jaise links se XSS/phishing rokne ke liye. */
    static String normalizeUrl(String raw) {
        String url = raw.trim();
        if (!url.matches("(?i)^https?://.*")) {
            if (url.contains("://") || url.toLowerCase().startsWith("javascript:")) {
                throw new IllegalArgumentException("Sirf http ya https link allowed hai");
            }
            url = "https://" + url;
        }
        return url;
    }

    private String uniqueCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
            }
            code = sb.toString();
        } while (qrRepo.existsByShortCode(code)); // collision check
        return code;
    }
}
