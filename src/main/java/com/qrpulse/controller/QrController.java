package com.qrpulse.controller;

import com.qrpulse.entity.QrCode;
import com.qrpulse.repository.FeedbackRepository;
import com.qrpulse.repository.ScanRepository;
import com.qrpulse.service.QrService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

@Controller
public class QrController {

    private final QrService qrService;
    private final ScanRepository scanRepo;
    private final FeedbackRepository feedbackRepo;
    private final String baseUrl;

    public QrController(QrService qrService, ScanRepository scanRepo,
                        FeedbackRepository feedbackRepo,
                        @Value("${app.base-url}") String baseUrl) {
        this.qrService = qrService;
        this.scanRepo = scanRepo;
        this.feedbackRepo = feedbackRepo;
        this.baseUrl = baseUrl;
    }

    @GetMapping("/dashboard")
    String dashboard(Model model, Principal principal) {
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : scanRepo.countPerQrForOwner(principal.getName())) {
            counts.put((Long) row[0], (Long) row[1]);
        }
        Map<Long, Double> ratings = new HashMap<>();
        Map<Long, Long> feedbackCounts = new HashMap<>();
        for (Object[] row : feedbackRepo.summaryPerQrForOwner(principal.getName())) {
            Long qrId = (Long) row[0];
            double avg = ((Number) row[1]).doubleValue();
            ratings.put(qrId, Math.round(avg * 10) / 10.0);
            feedbackCounts.put(qrId, ((Number) row[2]).longValue());
        }
        model.addAttribute("qrs", qrService.listFor(principal.getName()));
        model.addAttribute("counts", counts);
        model.addAttribute("ratings", ratings);
        model.addAttribute("feedbackCounts", feedbackCounts);
        model.addAttribute("baseUrl", baseUrl);
        return "dashboard";
    }

    @GetMapping("/qr/{id}/analytics")
    String analytics(@PathVariable Long id, Principal principal, Model model) {
        QrCode qr = qrService.findOwned(id, principal.getName()).orElseThrow();
        Double avg = feedbackRepo.averageForQr(id);
        model.addAttribute("qr", qr);
        model.addAttribute("totalScans", scanRepo.countByQrId(id));
        model.addAttribute("avgRating", avg == null ? null : Math.round(avg * 10) / 10.0);
        model.addAttribute("feedbacks", feedbackRepo.findByQrIdOrderByCreatedAtDesc(id));
        model.addAttribute("baseUrl", baseUrl);
        return "analytics";
    }

    @GetMapping("/qr/new")
    String newForm() {
        return "qr-form";
    }

    @PostMapping("/qr")
    String create(@RequestParam String title, @RequestParam String url,
                  @RequestParam(required = false) String expiresAt,
                  @RequestParam(required = false) Integer maxScans,
                  @RequestParam(required = false) String password,
                  @RequestParam(required = false) String landing,
                  @RequestParam(required = false) String phone,
                  @RequestParam(required = false) String whatsapp,
                  @RequestParam(required = false) String mapsUrl,
                  @RequestParam(required = false) String description,
                  Principal principal, Model model) {
        try {
            qrService.create(principal.getName(), title, url,
                    options(expiresAt, maxScans, password, false, landing, phone, whatsapp, mapsUrl, description));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "qr-form";
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/qr/{id}/edit")
    String editForm(@PathVariable Long id, Principal principal, Model model) {
        QrCode qr = qrService.findOwned(id, principal.getName()).orElseThrow();
        model.addAttribute("qr", qr);
        return "qr-form";
    }

    @PostMapping("/qr/{id}")
    String update(@PathVariable Long id, @RequestParam String title, @RequestParam String url,
                  @RequestParam(required = false) String expiresAt,
                  @RequestParam(required = false) Integer maxScans,
                  @RequestParam(required = false) String password,
                  @RequestParam(required = false) String clearPassword,
                  @RequestParam(required = false) String landing,
                  @RequestParam(required = false) String phone,
                  @RequestParam(required = false) String whatsapp,
                  @RequestParam(required = false) String mapsUrl,
                  @RequestParam(required = false) String description,
                  Principal principal, Model model) {
        try {
            qrService.update(id, principal.getName(), title, url,
                    options(expiresAt, maxScans, password, clearPassword != null,
                            landing, phone, whatsapp, mapsUrl, description));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("qr", qrService.findOwned(id, principal.getName()).orElseThrow());
            return "qr-form";
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/qr/{id}/toggle")
    String toggle(@PathVariable Long id, Principal principal) {
        qrService.toggle(id, principal.getName());
        return "redirect:/dashboard";
    }

    @PostMapping("/qr/{id}/delete")
    String delete(@PathVariable Long id, Principal principal) {
        qrService.delete(id, principal.getName());
        return "redirect:/dashboard";
    }

    /** Form ki khaali value ko null maano. */
    private static QrService.Options options(String expiresAt, Integer maxScans,
                                             String password, boolean clearPassword,
                                             String landing, String phone, String whatsapp,
                                             String mapsUrl, String description) {
        LocalDateTime parsed = null;
        if (expiresAt != null && !expiresAt.isBlank()) {
            try {
                parsed = LocalDateTime.parse(expiresAt);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Expiry date ka format galat hai");
            }
        }
        String pass = (password == null || password.isBlank()) ? null : password;
        return new QrService.Options(parsed, maxScans, pass, clearPassword,
                landing != null, phone, whatsapp, mapsUrl, description);
    }
}
