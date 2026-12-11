package com.qrpulse.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserAgentParserTest {

    private static final String CHROME_WINDOWS =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";
    private static final String SAFARI_IPHONE =
            "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1";
    private static final String ANDROID_TABLET =
            "Mozilla/5.0 (Linux; Android 13; SM-X700) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    private static final String EDGE_WINDOWS =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36 Edg/131.0.0.0";

    @Test
    void chromeOnWindowsIsDesktop() {
        UserAgentParser.Info info = UserAgentParser.parse(CHROME_WINDOWS);
        assertEquals("Desktop", info.device());
        assertEquals("Windows", info.os());
        assertEquals("Chrome", info.browser());
    }

    @Test
    void iphoneSafariIsMobile() {
        UserAgentParser.Info info = UserAgentParser.parse(SAFARI_IPHONE);
        assertEquals("Mobile", info.device());
        assertEquals("iOS", info.os());
        assertEquals("Safari", info.browser());
    }

    @Test
    void androidWithoutMobileIsTablet() {
        UserAgentParser.Info info = UserAgentParser.parse(ANDROID_TABLET);
        assertEquals("Tablet", info.device());
        assertEquals("Android", info.os());
        assertEquals("Chrome", info.browser());
    }

    @Test
    void edgeIsDetectedBeforeChrome() {
        assertEquals("Edge", UserAgentParser.parse(EDGE_WINDOWS).browser());
    }

    @Test
    void botIsDetected() {
        assertEquals("Bot", UserAgentParser.parse("Googlebot/2.1 (+http://www.google.com/bot.html)").device());
    }

    @Test
    void emptyOrNullIsUnknown() {
        assertEquals("Unknown", UserAgentParser.parse(null).device());
        assertEquals("Unknown", UserAgentParser.parse("   ").os());
    }
}
