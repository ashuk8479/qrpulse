package com.qrpulse.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FeedbackServiceTest {

    @Test
    void acceptsRatingFromOneToFive() {
        for (int i = 1; i <= 5; i++) {
            assertEquals(i, FeedbackService.checkRating(i));
        }
    }

    @Test
    void rejectsRatingOutsideOneToFive() {
        assertThrows(IllegalArgumentException.class, () -> FeedbackService.checkRating(0));
        assertThrows(IllegalArgumentException.class, () -> FeedbackService.checkRating(6));
        assertThrows(IllegalArgumentException.class, () -> FeedbackService.checkRating(null));
    }

    @Test
    void trimsCommentAndTreatsBlankAsNull() {
        assertEquals("badhiya chai", FeedbackService.cleanComment("  badhiya chai  "));
        assertNull(FeedbackService.cleanComment("   "));
        assertNull(FeedbackService.cleanComment(null));
    }

    @Test
    void cutsLongComment() {
        String longText = "a".repeat(1200);
        String saved = FeedbackService.cleanComment(longText);
        assertEquals(FeedbackService.MAX_COMMENT, saved.length());
    }
}
