package com.qrpulse.service;

import com.qrpulse.entity.Scan;
import com.qrpulse.repository.QrCodeRepository;
import com.qrpulse.repository.ScanRepository;
import com.qrpulse.util.UserAgentParser;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class ScanService {

    private final ScanRepository scanRepo;
    private final QrCodeRepository qrRepo;

    public ScanService(ScanRepository scanRepo, QrCodeRepository qrRepo) {
        this.scanRepo = scanRepo;
        this.qrRepo = qrRepo;
    }

    /** Background thread mein chalta hai, taaki redirect slow na ho. */
    @Async
    public void record(Long qrId, String userAgent, String ip) {
        UserAgentParser.Info info = UserAgentParser.parse(userAgent);
        Scan scan = new Scan();
        scan.setQr(qrRepo.getReferenceById(qrId));
        scan.setUserAgent(userAgent);
        scan.setIpAddress(ip);
        scan.setDeviceType(info.device());
        scan.setOs(info.os());
        scan.setBrowser(info.browser());
        scanRepo.save(scan);
    }
}