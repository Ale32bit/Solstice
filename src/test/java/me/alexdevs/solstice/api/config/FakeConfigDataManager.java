package me.alexdevs.solstice.api.config;

import me.alexdevs.solstice.api.utils.SolsticeIdentifier;
import org.spongepowered.configurate.ConfigurateException;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * In-memory {@link IConfigDataManager} for unit tests. No file I/O or Configurate.
 */
public class FakeConfigDataManager implements IConfigDataManager {
    private final Map<Class<?>, Object> data = new HashMap<>();

    public <T> void put(Class<T> classOfConfig, T value) {
        data.put(classOfConfig, value);
    }

    @Override
    public <T> void registerData(SolsticeIdentifier id, Class<T> classOfConfig, Supplier<T> creator) {
        data.putIfAbsent(classOfConfig, creator.get());
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getData(Class<T> classOfConfig) {
        return (T) data.get(classOfConfig);
    }

    @Override
    public ConfigDataManager save() {
        return null;
    }

    @Override
    public ConfigDataManager load() throws ConfigurateException {
        return null;
    }

    @Override
    public Path getPath() {
        return null;
    }
}
