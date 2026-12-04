package me.alexdevs.solstice.modules.ban;

import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BanModuleTest {
    @Test
    void expiryDateAddsSeconds() {
        assertEquals(60_000, BanModule.expiryDate(new Date(0), 60).getTime());
    }
}
