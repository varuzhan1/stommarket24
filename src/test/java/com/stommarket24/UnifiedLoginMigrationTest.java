package com.stommarket24;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** V10 moves the existing admin (admin / admin) into app_user with the ADMIN role, keeping the password hash. */
class UnifiedLoginMigrationTest {
    @Test
    void existingAdminBecomesStoreUserWithAdminRole() {
        var ds = new DriverManagerDataSource("jdbc:h2:mem:" + UUID.randomUUID()
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;NON_KEYWORDS=VALUE;DB_CLOSE_DELAY=-1", "sa", "");
        Flyway.configure().dataSource(ds).target("8").load().migrate();
        var jdbc = new JdbcTemplate(ds);
        jdbc.update("INSERT INTO admin_user (email, password_hash) VALUES ('old@stommarket24.local', 'x')");
        Flyway.configure().dataSource(ds).target("10").load().migrate();   // V9 renames it to admin / admin, V10 merges

        Map<String, Object> u = jdbc.queryForMap("SELECT id, email, password_hash, phone FROM app_user WHERE email = 'admin'");
        assertTrue(((String) u.get("password_hash")).startsWith("$2a$"));
        assertNull(u.get("phone"));
        assertEquals("ADMIN", jdbc.queryForObject("SELECT role FROM app_user_role WHERE user_id = ?", String.class, u.get("id")));
        assertEquals(0, jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'admin_user'", Integer.class));
    }
}
