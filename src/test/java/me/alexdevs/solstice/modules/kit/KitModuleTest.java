package me.alexdevs.solstice.modules.kit;

import me.alexdevs.solstice.modules.kit.data.Kit;
import me.alexdevs.solstice.modules.kit.data.KitPlayerData;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class KitModuleTest {
    private static final String KIT = "starter";

    @Test
    void canClaim_oneTimeAlreadyClaimed() {
        var kit = new Kit();
        kit.oneTime = true;
        var data = new KitPlayerData();
        data.claimedKits.put(KIT, new Date(0));

        assertFalse(KitModule.canClaim(kit, data, KIT, new Date(1000)));
    }

    @Test
    void canClaim_cooldownActive() {
        var kit = new Kit();
        kit.cooldownSeconds = 3600;
        var data = new KitPlayerData();
        data.claimedKits.put(KIT, new Date(0));

        assertFalse(KitModule.canClaim(kit, data, KIT, new Date(1000)));
    }

    @Test
    void canClaim_cooldownExpired() {
        var kit = new Kit();
        kit.cooldownSeconds = 1;
        var data = new KitPlayerData();
        data.claimedKits.put(KIT, new Date(0));

        assertTrue(KitModule.canClaim(kit, data, KIT, new Date(2000)));
    }

    @Test
    void cooldownRemainingSeconds_reportsRemainingTime() {
        var kit = new Kit();
        kit.cooldownSeconds = 3600;
        var data = new KitPlayerData();
        data.claimedKits.put(KIT, new Date(0));

        assertEquals(3599, KitModule.cooldownRemainingSeconds(kit, data, KIT, new Date(1000)));
    }

    @Test
    void cooldownRemainingSeconds_returnsZeroWhenExpiredOrUnclaimed() {
        var kit = new Kit();
        kit.cooldownSeconds = 1;
        var data = new KitPlayerData();

        assertEquals(0, KitModule.cooldownRemainingSeconds(kit, data, KIT, new Date(2000)));

        data.claimedKits.put(KIT, new Date(0));
        assertEquals(0, KitModule.cooldownRemainingSeconds(kit, data, KIT, new Date(2000)));
    }
}
