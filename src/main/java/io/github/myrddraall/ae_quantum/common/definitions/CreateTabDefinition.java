package io.github.myrddraall.ae_quantum.common.definitions;

import java.util.List;
import java.util.function.Function;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.ItemLike;

public class CreateTabDefinition extends ResourceDefinition<CreativeModeTab, CreateTabDefinition> {
    public static final CreateTabDefinition createCreativeTabDefinition(
            ResourceLocation location,
            Function<CreativeModeTab.Builder, CreativeModeTab.Builder> config,
            List<ItemLike> items) {
        return new CreateTabDefinition(location, config, items);
    }

    public static final CreateTabDefinition createCreativeTabDefinition(
            ResourceLocation location,
            Function<CreativeModeTab.Builder, CreativeModeTab.Builder> config) {
        return createCreativeTabDefinition(location, config, List.of());
    }

    public static final CreateTabDefinition createCreativeTabDefinition(
            String modId,
            String id,
            Function<CreativeModeTab.Builder, CreativeModeTab.Builder> config,
            List<ItemLike> items) {
        return createCreativeTabDefinition(new ResourceLocation(modId, id), config, items);
    }

    public static final CreateTabDefinition createCreativeTabDefinition(
            String modId,
            String id,
            Function<CreativeModeTab.Builder, CreativeModeTab.Builder> config) {
        return createCreativeTabDefinition(modId, id, config, List.of());
    }

    protected CreateTabDefinition(
            ResourceLocation location,
            Function<CreativeModeTab.Builder, CreativeModeTab.Builder> configureTab,
            List<ItemLike> items) {
        super(location);
        this.create(() -> {
            return _configureTab(configureTab, items);
        });

    }

    private CreativeModeTab _configureTab(Function<CreativeModeTab.Builder, CreativeModeTab.Builder> configureTab,
            List<ItemLike> items) {
        CreativeModeTab.Builder builder = CreativeModeTab.builder();
        builder = configureTab.apply(builder);
        if (items != null && !items.isEmpty()) {
            builder = builder.displayItems((parameters, output) -> {
                items.forEach(item -> {
                    output.accept(item);
                });
            });
        }
        return builder.build();
    }
}
