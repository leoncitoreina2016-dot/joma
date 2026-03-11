package com.ponpaper.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.mindrot.jbcrypt.BCrypt;

public class BCryptMigrationTest {
    @Test
    void migratePlainToBCrypt() {
        String plain = "abc123";
        // Simula login correcto con contraseña en claro
        String hash = BCrypt.hashpw(plain, BCrypt.gensalt(10));
        assertTrue(BCrypt.checkpw(plain, hash));
        assertFalse(BCrypt.checkpw("wrong", hash));
    }
}
