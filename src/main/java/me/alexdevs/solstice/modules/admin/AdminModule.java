package me.alexdevs.solstice.modules.admin;

import me.alexdevs.solstice.Solstice;
import me.alexdevs.solstice.api.events.PlayerConnectionEvents;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.utils.PlayerUtils;
import me.lucko.fabric.api.permissions.v0.Permissions;
import me.alexdevs.solstice.api.config.IConfigDataManager;
import me.alexdevs.solstice.data.PlayerDataManager;
import me.alexdevs.solstice.data.ServerData;
import me.alexdevs.solstice.locale.LocaleManager;

public class AdminModule extends ModuleBase {
    public AdminModule(IConfigDataManager configManager, LocaleManager localeManager, ServerData serverData, PlayerDataManager playerData) {
        super(Solstice.ID.withPath("admin"), configManager, localeManager, serverData, playerData);
    }

    @Override
    public void init() {
        PlayerConnectionEvents.WHITELIST_BYPASS.register(profile -> {
            try {
                return Permissions.check(profile, getWhitelistBypassPermission(), false).get();
            } catch (Exception e) {
                Solstice.LOGGER.error("Error checking whitelist bypass for profile {}", PlayerUtils.getId(profile), e);
            }
            return false;
        });

        PlayerConnectionEvents.FULL_SERVER_BYPASS.register(profile -> {
            try {
                return Permissions.check(profile, getFullServerBypassPermission(), false).get();
            } catch (Exception e) {
                Solstice.LOGGER.error("Error checking full server bypass for profile {}", PlayerUtils.getId(profile), e);
            }
            return false;
        });
    }

    public String getWhitelistBypassPermission() {
        return getPermissionNode("bypass.whitelist");
    }

    public String getFullServerBypassPermission() {
        return getPermissionNode("bypass.fullserver");
    }
}
