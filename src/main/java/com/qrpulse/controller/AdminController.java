package com.qrpulse.controller;

import com.qrpulse.entity.AppUser;
import com.qrpulse.entity.QrCode;
import com.qrpulse.repository.QrCodeRepository;
import com.qrpulse.repository.ScanRepository;
import com.qrpulse.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class AdminController {

    /** Admin page par ek user ki line. */
    public record UserRow(String name, String email, String role, long qrCount,
                          long scanCount, LocalDateTime createdAt) {
    }

    private final UserRepository userRepo;
    private final QrCodeRepository qrRepo;
    private final ScanRepository scanRepo;

    public AdminController(UserRepository userRepo, QrCodeRepository qrRepo, ScanRepository scanRepo) {
        this.userRepo = userRepo;
        this.qrRepo = qrRepo;
        this.scanRepo = scanRepo;
    }

    @GetMapping("/admin")
    String admin(Model model) {
        List<UserRow> rows = userRepo.findAll().stream()
                .map(u -> new UserRow(u.getName(), u.getEmail(), u.getRole(),
                        qrRepo.countByOwnerId(u.getId()), scanRepo.countByOwnerId(u.getId()),
                        u.getCreatedAt()))
                .toList();

        Map<Long, Long> perQr = new HashMap<>();
        for (Object[] row : scanRepo.countPerQr()) {
            perQr.put((Long) row[0], (Long) row[1]);
        }

        model.addAttribute("users", rows);
        model.addAttribute("qrs", qrRepo.findAllWithOwner());
        model.addAttribute("perQr", perQr);
        model.addAttribute("totalUsers", userRepo.count());
        model.addAttribute("totalQrs", qrRepo.count());
        model.addAttribute("totalScans", scanRepo.count());
        return "admin";
    }
}
