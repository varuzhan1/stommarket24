package com.stommarket24.service;

import java.util.Locale;

public final class Slugs {
    private Slugs() {}

    public static String slugify(String s) {
        if (s == null) return "item";
        String r = s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9а-яё]+", "-").replaceAll("^-+|-+$", "");
        if (r.length() > 80) r = r.substring(0, 80);
        return r.isEmpty() ? "item" : r;
    }

    public static String clean(String s, int max) {
        if (s == null) return null;
        String t = s.strip();
        if (t.isEmpty()) return null;
        return t.length() > max ? t.substring(0, max) : t;
    }
}
