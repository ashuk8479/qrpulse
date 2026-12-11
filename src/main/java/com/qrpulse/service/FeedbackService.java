package com.qrpulse.service;

import com.qrpulse.entity.Feedback;
import com.qrpulse.entity.QrCode;
import com.qrpulse.repository.FeedbackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedbackService {

    static final int MAX_COMMENT = 1000;

    private final FeedbackRepository repo;

    public FeedbackService(FeedbackRepository repo) {
        this.repo = repo;
    }

    /** Landing page se aayi rating save karta hai. */
    @Transactional
    public Feedback add(QrCode qr, Integer rating, String comment) {
        Feedback fb = new Feedback();
        fb.setQr(qr);
        fb.setRating(checkRating(rating));
        fb.setComment(cleanComment(comment));
        return repo.save(fb);
    }

    /** Rating 1 se 5 ke beech honi chahiye. */
    static int checkRating(Integer rating) {
        if (rating == null || rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating 1 se 5 ke beech chuno");
        }
        return rating;
    }

    /** Comment trim karo, khaali ko null maano, aur 1000 character par kaat do. */
    static String cleanComment(String comment) {
        if (comment == null) return null;
        String trimmed = comment.trim();
        if (trimmed.isEmpty()) return null;
        return trimmed.length() > MAX_COMMENT ? trimmed.substring(0, MAX_COMMENT) : trimmed;
    }
}
