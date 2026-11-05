package me.alexdevs.solstice.modules;

import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.module.ModuleEntrypoint;
import me.alexdevs.solstice.api.module.di.BuiltinsComponent;

import java.util.HashSet;
import java.util.Set;

public class ModuleProvider implements ModuleEntrypoint {
    private final Set<ModuleBase> modules = new HashSet<>();

    public ModuleProvider(BuiltinsComponent component) {
        add(component.core());
        add(component.admin());
        add(component.experiments());

        add(component.afk());
        add(component.back());
        add(component.ban());
        add(component.customname());
        add(component.sign());
        add(component.spawn());
        add(component.styling());
        add(component.miscellaneous());
        add(component.announcement());
        add(component.cooldown());
        add(component.restart());
        add(component.broadcast());
        add(component.commandspy());
        add(component.enderchest());
        add(component.extinguish());
        add(component.feed());
        add(component.fly());
        add(component.god());
        add(component.hat());
        add(component.heal());
        add(component.help());
        add(component.helpop());
        add(component.home());
        add(component.ignite());
        add(component.ignore());
        add(component.info());
        add(component.inventorysee());
        add(component.item());
        add(component.jail());
        add(component.kick());
        add(component.kit());
        add(component.mail());
        add(component.mute());
        add(component.near());
        add(component.note());
        add(component.notifications());
        add(component.placeholders());
        add(component.powertool());
        add(component.rtp());
        add(component.seen());
        add(component.skull());
        add(component.smite());
        add(component.staffchat());
        add(component.sudo());
        add(component.suicide());
        add(component.tablist());
        add(component.teleporthere());
        add(component.teleportoffline());
        add(component.teleportposition());
        add(component.teleportrequest());
        add(component.tell());
        add(component.timebar());
        add(component.trash());
        add(component.utilities());
        add(component.warp());
    }

    private <T extends ModuleBase> void add(T module) {
        modules.add(module);
    }

    @Override
    public HashSet<ModuleBase> register() {
        return new HashSet<>(modules);
    }
}
