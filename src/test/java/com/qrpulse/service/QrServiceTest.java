package com.qrpulse.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QrServiceTest {

    @Test
    void addsHttpsWhenMissing() {
        assertEquals("https://example.com", QrService.normalizeUrl("example.com"));
        assertEquals("https://example.com/menu", QrService.normalizeUrl("  example.com/menu  "));
    }

    @Test
    void keepsHttpAndHttps() {
        assertEquals("http://example.com", QrService.normalizeUrl("http://example.com"));
        assertEquals("https://example.com/a?b=1", QrService.normalizeUrl("https://example.com/a?b=1"));
    }

    @Test
    void rejectsJavascriptLink() {
        assertThrows(IllegalArgumentException.class,
                () -> QrService.normalizeUrl("javascript:alert(1)"));
    }

    @Test
    void rejectsOtherSchemes() {
        assertThrows(IllegalArgumentException.class,
                () -> QrService.normalizeUrl("ftp://example.com/file"));
    }
}
