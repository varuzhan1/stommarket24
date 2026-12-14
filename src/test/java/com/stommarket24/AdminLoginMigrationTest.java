package com.stommarket24;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** V9 sets the admin login to admin / admin: the stored hash must match that password. */
class AdminLoginMigrationTest {
    @Test
    void hashMatchesAdminPassword() throws Exception {
        String sql = Files.readString(Path.of("src/main/resources/db/migration/V9__admin_login_admin.sql"));
        Matcher m = Pattern.compile("'(\\$2a\\$[^']+)'").matcher(sql);
        assertTrue(m.find());
        assertTrue(new BCryptPasswordEncoder().matches("admin", m.group(1)));
        assertTrue(sql.contains("email = 'admin'"));
    }
}
