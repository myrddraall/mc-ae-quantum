package io.github.myrddraall.ae_quantum.common.definitions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public abstract class ResourceDefinition<TResource, TDefinition extends ResourceDefinition<TResource, TDefinition>>
        implements Supplier<TResource> {
    private static final Map<Class<?>, List<ResourceDefinition<?, ?>>> _defintiontions = new HashMap<>();

    @SuppressWarnings("unchecked")
    public static <TResource, TDefinition extends ResourceDefinition<TResource, TDefinition>> List<ResourceDefinition<TResource, TDefinition>> getDefinitions(
            Class<TDefinition> type) {
        if (!_defintiontions.containsKey(type)) {
            return List.of();
        }
        return _defintiontions.get(type).stream()
                .map(def -> (ResourceDefinition<TResource, TDefinition>) def)
                .toList();
    }

    public final ResourceLocation location;
    private TResource _resource = null;
    private RegistryObject<TResource> _resourceRegistraction = null;

    public ResourceDefinition(ResourceLocation location, Supplier<TResource> factory) {
        this.location = location;
        if (!_defintiontions.containsKey(this.getClass())) {
            _defintiontions.put(this.getClass(), new ArrayList<>());
        }
        _defintiontions.get(this.getClass()).add(this);
        create(factory);
    }

    public String getModId() {
        return location.getNamespace();
    }

    public String getId() {
        return location.getPath();
    }

    @Override
    public TResource get() {
        return _resource;
    }

    @SuppressWarnings("unchecked")
    public List<ResourceDefinition<TResource, TDefinition>> getDefinitions() {
        return getDefinitions((Class<TDefinition>) this.getClass());
    }

    private void create(Supplier<TResource> factory) {
        if (_resource != null) {
            throw new IllegalStateException("Resource already created for " + location);
        }
        _resource = factory.get();
    }

    public RegistryObject<TResource> register(DeferredRegister<TResource> registry) {
        if (_resourceRegistraction != null) {
            throw new IllegalStateException("Resource already registered for " + location);
        }
        _resourceRegistraction = registry.register(getId(), this);
        return _resourceRegistraction;
    }

}
