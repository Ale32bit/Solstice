# Developers

Would you like to interface with Solstice?

Add the Maven repository:

```groovy
maven {
    name "alexdevs"
    url "https://maven.alexdevs.me/releases"
}
```

...and add the dependency:

```groovy
// Solstice Essentials
modImplementation "me.alexdevs:solstice:VERSION"
```

Replace `VERSION` with the preferred version. E.g. `1.9.6+1.21.1` (without `v`).

## Adding modules

This section explains how you can set up the integration of custom modules to Solstice.

Solstice's built-in modules are wired by Dagger. Third-party modules are loaded by Fabric across a
mod classloader boundary, so they cannot be part of that graph. Instead, providers receive the
shared services through `SolsticeContext.services()`.

Create a class that implements `me.alexdevs.solstice.api.module.ModuleEntrypoint`.

This interface exposes the method `register()`, used to return the list of modules to load by Solstice.

```java
package com.example.modules;

import me.alexdevs.solstice.api.SolsticeContext;
import me.alexdevs.solstice.api.SolsticeServices;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.module.ModuleEntrypoint;
import me.alexdevs.solstice.api.module.ModuleRegistry;

import java.util.HashSet;

public class ModuleProvider implements ModuleEntrypoint {
    private final ModuleRegistry modules;
    private final MyModule myModule;
    private final MyCoolModule myCoolModule;

    public ModuleProvider() {
        var services = SolsticeContext.services();

        // Create a ModuleRegistry with the services your modules need.
        this.modules = new ModuleRegistry("my_addon", services);

        // Register modules. The constructor receives the id and the services.
        this.myModule = modules.register(MyModule::new, "my_module");
        this.myCoolModule = modules.register(MyCoolModule::new, "my_cool_module");
    }

    // Return the registered modules.
    // This method is only called once!
    @Override
    public HashSet<ModuleBase> register() {
        return modules.getModules();
    }
}
```

To make the class discoverable by Solstice, add the `"solstice"` entry point to your
`fabric.mod.json`, under the `"entrypoints"` field, along the `"main"` entry point:

```jsonc
"entrypoints": {
    // Main entrypoint of your Fabric mod
    "main": [
        "com.example.modules.MyMod"
    ],

    // Add this entry point to the list:
    "solstice": [
        "com.example.modules.ModuleProvider"
    ]
    // ...
},
```

### Module example

All Solstice modules extend the abstract class `me.alexdevs.solstice.api.module.ModuleBase`.

Modules need to provide a `SolsticeIdentifier` to the super constructor, ideally all lowercase.
This ID is used to differentiate between modules and is also used to make permission nodes.

```java
package com.example.modules.mymodule;

import me.alexdevs.solstice.api.SolsticeServices;
import me.alexdevs.solstice.api.module.ModuleBase;
import me.alexdevs.solstice.api.utils.SolsticeIdentifier;

// Use ModuleBase.Toggleable to make it toggleable from modules.conf.
public class MyModule extends ModuleBase {
    public MyModule(SolsticeIdentifier id, SolsticeServices services) {
        super(id,
                services.configManager(),
                services.localeManager(),
                services.serverData(),
                services.playerData());
    }

    @Override
    public void init() {
        // Register the configuration section
        registerConfig(MyModuleConfig.class, MyModuleConfig::new);

        // Register the locale
        registerLocale(MyModuleLocale.MODULE);

        // Register the player data
        registerPlayerData(MyModulePlayerData.class, MyModulePlayerData::new);

        // Register the server data
        registerServerData(MyModuleServerData.class, MyModuleServerData::new);

        // Add a command to your module
        commands.add(new MyCommand(this));
    }
}
```

Use the injected dependencies instead of the old `Solstice.configManager` / `Solstice.playerData`
static fields: they no longer exist. `ModuleBase` exposes `configManager()`, `localeManager()`,
`serverData()` and `playerData()` to subclasses and their commands.

### Commands vs modules

Commands are thin adapters. Modules own behaviour and state.

A command should only:

- declare the Brigadier tree, arguments and suggestions
- resolve targets and profiles
- evaluate permission predicates
- select and build the reply (locale keys, buttons, list rendering)
- call a module method and map its result to a reply

A module should own:

- validation and decision rules
- calculations (cooldowns, limits, expiry, eligibility)
- player/server data mutation and persistence
- server-side effects: teleports, inventory/equipment changes, entity/world state,
  GUI opening, broadcasts/notifications to other players, ban/kick actions, scheduling

Module APIs must not take `CommandContext` or `CommandSourceStack`. Pass domain objects
and primitives instead (`UUID`, `ServerPlayer`, `ServerLocation`, `ItemStack`, `Component`).
Command dispatch (`sudo`, `doas`, timebar end-command, GUI click handlers) is the one
exception: keep it in the command layer or a dedicated command runner.

For multi-branch operations, return a small result enum and let the command map it to the
locale key. For simple CRUD, `boolean` or `Optional<T>` is enough. `NoteModule` and
`HomeModule` are the reference implementations.

The `checkCommandBoundary` Gradle task rejects effects and domain mutations in migrated
command classes. Add each migrated command to `scripts/check-command-boundary.sh`
so the guard covers it:

```bash
./gradlew checkCommandBoundary
```

See the source code of Solstice modules for practical examples.

### Solstice Identifier

The `SolsticeIdentifier` class is a wrapper around Minecraft's ResourceLocation/Identifier to facilitate multiversion compatibility.