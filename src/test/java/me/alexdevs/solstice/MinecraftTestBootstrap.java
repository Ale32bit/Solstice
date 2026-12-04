package me.alexdevs.solstice;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * Boots Minecraft's registry system before tests that touch registry-bound classes.
 */
public class MinecraftTestBootstrap implements BeforeAllCallback {
    private static boolean bootstrapped = false;

    @Override
    public void beforeAll(ExtensionContext context) {
        if (bootstrapped) {
            return;
        }

        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        bootstrapped = true;
    }
}
