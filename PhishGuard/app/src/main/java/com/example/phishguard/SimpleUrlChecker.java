package com.example.phishguard;

import java.util.regex.Pattern;

public class SimpleUrlChecker {

    public static boolean isSuspicious(String url) {
        if (url == null || url.isEmpty()) return false;

        String lowerUrl = url.toLowerCase();

        Pattern ipPattern = Pattern.compile("\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}");
        if (ipPattern.matcher(lowerUrl).find()) return true;

        if (lowerUrl.contains("@")) return true;

        String[] shorteners = {"bit.ly", "tinyurl", "goo.gl", "t.co"};
        for (String s : shorteners) {
            if (lowerUrl.contains(s)) return true;
        }

        String[] keywords = {"login", "verify", "secure", "account", "update", "confirm"};
        for (String k : keywords) {
            if (lowerUrl.contains(k)) return true;
        }

        if (url.length() > 75) return true;

        return false;
    }
}