package com.qrpulse.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VCardsTest {

    @Test
    void telLinkKeepsOnlyDigits() {
        assertEquals("tel:+919876543210", VCards.telLink("+91 98765-43210"));
    }

    @Test
    void whatsappAddsIndiaPrefixForTenDigits() {
        assertEquals("https://wa.me/919876543210", VCards.whatsappLink("9876543210"));
        assertEquals("https://wa.me/919876543210", VCards.whatsappLink("+91 9876543210"));
    }

    @Test
    void emptyPhoneGivesNoLink() {
        assertEquals(null, VCards.telLink("  "));
        assertEquals(null, VCards.whatsappLink(null));
    }

    @Test
    void vcardHasRequiredLines() {
        String card = VCards.build("Chai Menu", "9876543210", "https://example.com", "Best chai");
        assertTrue(card.startsWith("BEGIN:VCARD\r\n"));
        assertTrue(card.contains("FN:Chai Menu\r\n"));
        assertTrue(card.contains("TEL;TYPE=CELL:+919876543210\r\n"));
        assertTrue(card.contains("URL:https://example.com\r\n"));
        assertTrue(card.endsWith("END:VCARD\r\n"));
    }

    @Test
    void vcardEscapesCommasAndNewlines() {
        String card = VCards.build("Chai, Corner", null, null, "Line1\nLine2");
        assertTrue(card.contains("FN:Chai\\, Corner"));
        assertTrue(card.contains("NOTE:Line1 Line2"));
    }
}
