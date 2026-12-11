package com.qrpulse.controller;

import com.qrpulse.repository.ScanRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class StatsController {

    /** Kitne din ka daily chart dikhana hai. */
    private static final int DAYS = 14;

    private final ScanRepository scanRepo;

    public StatsController(ScanRepository scanRepo) {
        this.scanRepo = scanRepo;
    }

    @GetMapping("/api/qr/{id}/stats")
    Map<String, Object> stats(@PathVariable Long id) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("device", toMap(scanRepo.countByDevice(id)));
        out.put("os", toMap(scanRepo.countByOs(id)));
        out.put("browser", toMap(scanRepo.countByBrowser(id)));
        out.put("daily", daily(id));
        return out;
    }

    /** Pichhle 14 din, jisme scan na ho us din ka count 0. */
    private Map<String, Long> daily(Long qrId) {
        Map<String, Long> days = new LinkedHashMap<>();
        LocalDate start = LocalDate.now().minusDays(DAYS - 1L);
        for (int i = 0; i < DAYS; i++) {
            days.put(start.plusDays(i).toString(), 0L);
        }
        for (Object[] row : scanRepo.countDaily(qrId, start.atStartOfDay())) {
            String key = String.valueOf(row[0]);
            long count = ((Number) row[1]).longValue();
            if (days.containsKey(key)) {
                days.put(key, count);
            }
        }
        return days;
    }

    private static Map<String, Long> toMap(List<Object[]> rows) {
        Map<String, Long> m = new LinkedHashMap<>();
        for (Object[] r : rows) {
            m.put(String.valueOf(r[0]), (Long) r[1]);
        }
        return m;
    }
}
