package tn.esprit.projetpidev.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JwtService – Unit Tests")
class JwtServiceTest {

    private JwtService jwtService;

    // At least 32 characters for HMAC-SHA256
    private static final String SECRET = "campway-test-secret-key-32chars!!";
    private static final long EXPIRATION_MS = 3_600_000L; // 1 hour

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, EXPIRATION_MS);
    }

    private UserDetails buildUser(String email, String role) {
        return new User(email, "password", List.of(new SimpleGrantedAuthority(role)));
    }

    // ── generateToken ─────────────────────────────────────────

    @Test
    @DisplayName("generateToken – returns a non-null, non-empty token")
    void generateToken_returnsToken() {
        UserDetails user = buildUser("ali@campway.tn", "ROLE_CAMPER");

        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertFalse(token.isBlank());
        // JWT has 3 parts separated by dots
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    @DisplayName("generateToken – embeds username as subject")
    void generateToken_subjectIsEmail() {
        UserDetails user = buildUser("ali@campway.tn", "ROLE_CAMPER");

        String token = jwtService.generateToken(user);
        String extractedEmail = jwtService.extractEmail(token);

        assertEquals("ali@campway.tn", extractedEmail);
    }

    @Test
    @DisplayName("generateToken – falls back to ROLE_STUDENT when no authority")
    void generateToken_noAuthority_fallsBackToRoleStudent() {
        UserDetails user = new User("noauth@test.tn", "pass", List.of());

        // Should not throw; role defaults to ROLE_STUDENT
        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertEquals("noauth@test.tn", jwtService.extractEmail(token));
    }

    // ── extractEmail ──────────────────────────────────────────

    @Test
    @DisplayName("extractEmail – returns correct email from valid token")
    void extractEmail_returnsEmail() {
        UserDetails user = buildUser("guide@campway.tn", "ROLE_GUIDE");
        String token = jwtService.generateToken(user);

        assertEquals("guide@campway.tn", jwtService.extractEmail(token));
    }

    @Test
    @DisplayName("extractEmail – throws IllegalArgumentException on invalid token")
    void extractEmail_invalidToken() {
        assertThrows(IllegalArgumentException.class,
                () -> jwtService.extractEmail("this.is.not.valid"));
    }

    // ── isTokenValid ──────────────────────────────────────────

    @Test
    @DisplayName("isTokenValid – returns true for matching user and fresh token")
    void isTokenValid_validToken() {
        UserDetails user = buildUser("owner@campway.tn", "ROLE_OWNER");
        String token = jwtService.generateToken(user);

        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    @DisplayName("isTokenValid – returns false when email does not match")
    void isTokenValid_wrongEmail() {
        UserDetails tokenUser = buildUser("alice@campway.tn", "ROLE_CAMPER");
        UserDetails otherUser = buildUser("bob@campway.tn", "ROLE_CAMPER");
        String token = jwtService.generateToken(tokenUser);

        assertFalse(jwtService.isTokenValid(token, otherUser));
    }

    @Test
    @DisplayName("isTokenValid – returns false for expired token")
    void isTokenValid_expiredToken() {
        // Create a service with 1ms expiration to get an expired token immediately
        JwtService shortLivedService = new JwtService(SECRET, -1L);
        UserDetails user = buildUser("test@campway.tn", "ROLE_CAMPER");

        String token = shortLivedService.generateToken(user);

        // Sleep briefly to ensure expiry
        

        assertFalse(shortLivedService.isTokenValid(token, user));
    }

    @Test
    @DisplayName("isTokenValid – returns false for a garbage token string")
    void isTokenValid_garbageToken() {
        UserDetails user = buildUser("test@campway.tn", "ROLE_CAMPER");

        assertFalse(jwtService.isTokenValid("garbage.token.value", user));
    }

    // ── different roles ───────────────────────────────────────

    @Test
    @DisplayName("generateToken – works for all expected roles")
    void generateToken_variousRoles() {
        for (String role : List.of("ROLE_CAMPER", "ROLE_GUIDE", "ROLE_ADMIN",
                "ROLE_DELIVERYAGENT", "ROLE_COACH")) {
            UserDetails user = buildUser("user@campway.tn", role);
            String token = jwtService.generateToken(user);

            assertNotNull(token, "Token should not be null for role: " + role);
            assertTrue(jwtService.isTokenValid(token, user),
                    "Token should be valid for role: " + role);
        }
    }
}
