package me.alexdevs.solstice.api.module;

import me.alexdevs.solstice.api.SolsticeContext;
import me.alexdevs.solstice.api.SolsticeServices;
import me.alexdevs.solstice.api.utils.SolsticeIdentifier;

import java.util.HashSet;
import java.util.function.BiFunction;

public class ModuleRegistry {
    protected HashSet<ModuleBase> modules = new HashSet<>();
    protected final SolsticeIdentifier namespace;
    protected final SolsticeServices services;

    public ModuleRegistry(String namespace) {
        this(namespace, SolsticeContext.services());
    }

    public ModuleRegistry(String namespace, SolsticeServices services) {
        this.namespace = SolsticeIdentifier.of(namespace, "module");
        this.services = services;
    }

    public <T extends ModuleBase> T register(BiFunction<SolsticeIdentifier, SolsticeServices, T> constructor, String path) {
        var module = constructor.apply(namespace.withPath(path), services);
        modules.add(module);
        return module;
    }

    public String getNamespace() {
        return namespace.toString();
    }

    public HashSet<ModuleBase> getModules() {
        return modules;
    }
}
