package com.qrpulse.util;

public final class UserAgentParser {

    public record Info(String device, String os, String browser) {}

    private UserAgentParser() {}

    public static Info parse(String ua) {
        if (ua == null || ua.isBlank()) {
            return new Info("Unknown", "Unknown", "Unknown");
        }
        String s = ua.toLowerCase();

        String os;
        if (s.contains("android")) os = "Android";
        else if (s.contains("iphone") || s.contains("ipad") || s.contains("ipod")) os = "iOS";
        else if (s.contains("windows")) os = "Windows";
        else if (s.contains("mac os x") || s.contains("macintosh")) os = "macOS";
        else if (s.contains("linux")) os = "Linux";
        else os = "Other";

        String device;
        if (s.contains("bot") || s.contains("spider") || s.contains("crawl")) device = "Bot";
        else if (s.contains("ipad") || s.contains("tablet")
                || (s.contains("android") && !s.contains("mobile"))) device = "Tablet";
        else if (s.contains("mobi") || s.contains("iphone")) device = "Mobile";
        else device = "Desktop";

        String browser;
        if (s.contains("edg/") || s.contains("edge/")) browser = "Edge";
        else if (s.contains("opr/") || s.contains("opera")) browser = "Opera";
        else if (s.contains("samsungbrowser")) browser = "Samsung Internet";
        else if (s.contains("chrome") || s.contains("crios")) browser = "Chrome";
        else if (s.contains("firefox") || s.contains("fxios")) browser = "Firefox";
        else if (s.contains("safari")) browser = "Safari";
        else browser = "Other";

        return new Info(device, os, browser);
    }
}