package com.qrpulse.util;

/** Scan karne wale ke liye vCard ("Save contact") aur phone link banata hai. */
public final class VCards {

    private VCards() {}

    /** Sirf digits. "+91 98765-43210" -> "919876543210" */
    public static String digits(String raw) {
        if (raw == null) return "";
        return raw.replaceAll("[^0-9]", "");
    }

    /** 10 digit number ho to India ka 91 laga dete hain. */
    static String withCountryCode(String raw) {
        String d = digits(raw);
        if (d.length() == 10) d = "91" + d;
        return d;
    }

    /** tel: link ke liye. */
    public static String telLink(String raw) {
        String d = withCountryCode(raw);
        return d.isEmpty() ? null : "tel:+" + d;
    }

    /** wa.me link. */
    public static String whatsappLink(String raw) {
        String d = withCountryCode(raw);
        return d.isEmpty() ? null : "https://wa.me/" + d;
    }

    /** vCard 3.0 text. Line endings CRLF hote hain. */
    public static String build(String name, String phone, String url, String note) {
        StringBuilder sb = new StringBuilder();
        sb.append("BEGIN:VCARD\r\n");
        sb.append("VERSION:3.0\r\n");
        sb.append("FN:").append(escape(name)).append("\r\n");
        sb.append("ORG:").append(escape(name)).append("\r\n");
        String d = withCountryCode(phone);
        if (!d.isEmpty()) {
            sb.append("TEL;TYPE=CELL:+").append(d).append("\r\n");
        }
        if (url != null && !url.isBlank()) {
            sb.append("URL:").append(escape(url)).append("\r\n");
        }
        if (note != null && !note.isBlank()) {
            sb.append("NOTE:").append(escape(note)).append("\r\n");
        }
        sb.append("END:VCARD\r\n");
        return sb.toString();
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace(";", "\\;").replace(",", "\\,")
                .replace("\r", " ").replace("\n", " ");
    }
}
