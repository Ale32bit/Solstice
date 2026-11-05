package me.alexdevs.solstice.api;

import me.alexdevs.solstice.CoreComponent;

/**
 * Static access point to the Solstice service graph.
 *
 * <p>Dagger cannot inject into static contexts (mixins, Brigadier argument types, text
 * utilities), and it does not support static injection. Those entry points resolve the same
 * singleton component that {@code Solstice} uses.</p>
 *
 * <p>Injectable code must not use this class; receive the dependencies through a constructor
 * or use the {@code ModuleBase}/{@code ModCommand} accessors instead.</p>
 */
public final class SolsticeContext {
    private SolsticeContext() {
    }

    public static SolsticeServices services() {
        return CoreComponent.get();
    }
}
