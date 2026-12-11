package com.qrpulse.controller;

import com.qrpulse.entity.QrCode;
import com.qrpulse.repository.FeedbackRepository;
import com.qrpulse.repository.QrCodeRepository;
import com.qrpulse.repository.ScanRepository;
import com.qrpulse.service.FeedbackService;
import com.qrpulse.service.QrImageService;
import com.qrpulse.service.ScanService;
import com.qrpulse.util.VCards;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Optional;

@Controller
public class RedirectController {

    /** Session mein yaad rakhta hai ki is QR ka password sahi daala gaya hai. */
    static final String UNLOCKED_PREFIX = "qr_unlocked_";

    /** Ek visitor ek QR par ek hi feedback de, isliye session mein yaad rakhte hain. */
    static final String FEEDBACK_SENT_PREFIX = "fb_sent_";

    private final QrCodeRepository qrRepo;
    private final ScanRepository scanRepo;
    private final FeedbackRepository feedbackRepo;
    private final ScanService scanService;
    private final FeedbackService feedbackService;
    private final QrImageService imageService;
    private final PasswordEncoder passwordEncoder;
    private final String baseUrl;

    public RedirectController(QrCodeRepository qrRepo, ScanRepository scanRepo,
                              FeedbackRepository feedbackRepo, ScanService scanService,
                              FeedbackService feedbackService, QrImageService imageService,
                              PasswordEncoder passwordEncoder,
                              @Value("${app.base-url}") String baseUrl) {
        this.qrRepo = qrRepo;
        this.scanRepo = scanRepo;
        this.feedbackRepo = feedbackRepo;
        this.scanService = scanService;
        this.feedbackService = feedbackService;
        this.imageService = imageService;
        this.passwordEncoder = passwordEncoder;
        this.baseUrl = baseUrl;
    }

    /** Redirect, ya blocked/locked page. Response khud likhte hain, isliye null return. */
    @GetMapping("/q/{code}")
    String scan(@PathVariable String code, HttpServletRequest request,
                HttpServletResponse response, HttpSession session, Model model) throws IOException {
        Optional<QrCode> found = qrRepo.findByShortCode(code);
        if (found.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            model.addAttribute("message", "Ye QR code maujood nahi hai.");
            return "qr-blocked";
        }
        QrCode qr = found.get();

        if (!qr.isActive()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            model.addAttribute("message", "Ye QR code abhi pause hai. Malikh ne ise rok diya hai.");
            return "qr-blocked";
        }
        if (qr.isExpired()) {
            response.setStatus(HttpServletResponse.SC_GONE);
            model.addAttribute("message", "Ye QR code ki expiry date nikal gayi hai.");
            return "qr-blocked";
        }
        if (qr.getMaxScans() != null && scanRepo.countByQrId(qr.getId()) >= qr.getMaxScans()) {
            response.setStatus(HttpServletResponse.SC_GONE);
            model.addAttribute("message", "Is QR code ki scan limit poori ho gayi hai.");
            return "qr-blocked";
        }
        if (qr.isPasswordProtected() && !Boolean.TRUE.equals(session.getAttribute(UNLOCKED_PREFIX + code))) {
            model.addAttribute("code", code);
            return "qr-locked";
        }

        scanService.record(qr.getId(), truncate(request.getHeader("User-Agent"), 512), clientIp(request));

        if (qr.isLandingEnabled()) {
            addLandingLinks(model, qr, session);
            return "landing";
        }

        response.setStatus(HttpServletResponse.SC_FOUND);
        response.setHeader(HttpHeaders.LOCATION, qr.getDestinationUrl());
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        return null;
    }

    @PostMapping("/q/{code}/unlock")
    String unlock(@PathVariable String code, @RequestParam String password,
                  HttpSession session, HttpServletResponse response, Model model) {
        Optional<QrCode> found = qrRepo.findByShortCode(code);
        if (found.isEmpty() || !found.get().isActive()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            model.addAttribute("message", "Ye QR code maujood nahi hai.");
            return "qr-blocked";
        }
        QrCode qr = found.get();
        if (!qr.isPasswordProtected()) {
            return "redirect:/q/" + code;
        }
        if (qr.isExpired()) {
            response.setStatus(HttpServletResponse.SC_GONE);
            model.addAttribute("message", "Ye QR code ki expiry date nikal gayi hai.");
            return "qr-blocked";
        }
        if (passwordEncoder.matches(password, qr.getPasswordHash())) {
            session.setAttribute(UNLOCKED_PREFIX + code, true);
            return "redirect:/q/" + code;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        model.addAttribute("code", code);
        model.addAttribute("error", "Password galat hai.");
        return "qr-locked";
    }

    /** Landing page ka seedha link (share karne ke liye). Scan count nahi badhta. */
    @GetMapping("/p/{code}")
    String landing(@PathVariable String code, HttpServletResponse response,
                   HttpSession session, Model model) {
        Optional<QrCode> found = qrRepo.findByShortCode(code);
        if (found.isEmpty() || !found.get().isActive() || found.get().isExpired()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            model.addAttribute("message", "Ye QR code abhi available nahi hai.");
            return "qr-blocked";
        }
        addLandingLinks(model, found.get(), session);
        return "landing";
    }

    /** Rating form. Save ke baad redirect, taaki refresh se dobara save na ho. */
    @PostMapping("/p/{code}/feedback")
    String feedback(@PathVariable String code,
                    @RequestParam(required = false) Integer rating,
                    @RequestParam(required = false) String comment,
                    HttpSession session, HttpServletResponse response, Model model) {
        Optional<QrCode> found = qrRepo.findByShortCode(code);
        if (found.isEmpty() || !found.get().isActive() || found.get().isExpired()
                || !found.get().isLandingEnabled()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            model.addAttribute("message", "Ye QR code abhi available nahi hai.");
            return "qr-blocked";
        }
        try {
            feedbackService.add(found.get(), rating, comment);
        } catch (IllegalArgumentException e) {
            session.setAttribute("fb_error_" + code, e.getMessage());
            return "redirect:/p/" + code;
        }
        session.removeAttribute("fb_error_" + code);
        session.setAttribute(FEEDBACK_SENT_PREFIX + code, true);
        return "redirect:/p/" + code;
    }

    private void addLandingLinks(Model model, QrCode qr, HttpSession session) {
        model.addAttribute("qr", qr);
        model.addAttribute("telLink", VCards.telLink(qr.getPhone()));
        model.addAttribute("waLink", VCards.whatsappLink(qr.getWhatsapp()));

        Double avg = feedbackRepo.averageForQr(qr.getId());
        model.addAttribute("avgRating", avg == null ? null : Math.round(avg * 10) / 10.0);
        model.addAttribute("feedbackCount", feedbackRepo.countByQrId(qr.getId()));
        model.addAttribute("feedbackSent",
                Boolean.TRUE.equals(session.getAttribute(FEEDBACK_SENT_PREFIX + qr.getShortCode())));
        model.addAttribute("feedbackError", session.getAttribute("fb_error_" + qr.getShortCode()));
    }

    /** "Save contact" button: vCard file. */
    @GetMapping("/p/{code}/vcard")
    @ResponseBody
    ResponseEntity<byte[]> vcard(@PathVariable String code) {
        Optional<QrCode> found = qrRepo.findByShortCode(code);
        if (found.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        QrCode qr = found.get();
        String card = VCards.build(qr.getTitle(), qr.getPhone(), qr.getDestinationUrl(), qr.getDescription());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + code + ".vcf\"")
                .contentType(new MediaType("text", "vcard", java.nio.charset.StandardCharsets.UTF_8))
                .body(card.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    @GetMapping(value = "/img/{code}.png", produces = MediaType.IMAGE_PNG_VALUE)
    @ResponseBody
    ResponseEntity<byte[]> image(@PathVariable String code) {
        if (!qrRepo.existsByShortCode(code)) {
            return ResponseEntity.notFound().build();
        }
        byte[] png = imageService.png(baseUrl + "/q/" + code, 600);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + code + ".png\"")
                .body(png);
    }

    private static String clientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        String ip = (xff != null && !xff.isBlank()) ? xff.split(",")[0].trim() : request.getRemoteAddr();
        return truncate(ip, 64);
    }

    private static String truncate(String s, int max) {
        if (s == null) return null;
        return s.length() > max ? s.substring(0, max) : s;
    }
}
