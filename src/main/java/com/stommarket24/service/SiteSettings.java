package com.stommarket24.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/** Key/value settings the admin can switch on the fly (table site_setting). */
@Service
public class SiteSettings {
    public static final String SOON_NOTICE = "soon_notice";

    private final JdbcTemplate jdbc;

    public SiteSettings(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public boolean flag(String key, boolean fallback) {
        List<String> v = jdbc.queryForList("SELECT setting_value FROM site_setting WHERE setting_key = ?", String.class, key);
        return v.isEmpty() ? fallback : Boolean.parseBoolean(v.get(0));
    }

    public void setFlag(String key, boolean value) {
        int n = jdbc.update("UPDATE site_setting SET setting_value = ? WHERE setting_key = ?", String.valueOf(value), key);
        if (n == 0) jdbc.update("INSERT INTO site_setting (setting_key, setting_value) VALUES (?, ?)", key, String.valueOf(value));
    }
}
