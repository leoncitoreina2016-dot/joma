package com.ponpaper.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.mindrot.jbcrypt.BCrypt;

public class BCryptTest {

    @Test
    void hashAndVerify() {
        String pwd = "s3cret";
        String hash = BCrypt.hashpw(pwd, BCrypt.gensalt(10));
        assertTrue(BCrypt.checkpw(pwd, hash));
        assertFalse(BCrypt.checkpw("wrong", hash));
    }
}
