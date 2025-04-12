package io.github.myrddraall.ae_quantum.common.definitions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import org.slf4j.Logger;

import io.github.myrddraall.ae_quantum.ExampleMod;
import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class CreateTabDefinition {
    protected static final Logger logger = LogUtils.getLogger();

    private static final DeferredRegister<CreativeModeTab> _tabRegistry = DeferredRegister
            .create(Registries.CREATIVE_MODE_TAB, ExampleMod.MODID);

    private static final List<CreateTabDefinition> _tabs = new ArrayList<>();

    public static List<CreateTabDefinition> getTabs() {
        return Collections.unmodifiableList(_tabs);
    }

    public static CreateTabDefinition createCreativeTabDefinition(String id,
            Function<CreativeModeTab.Builder, CreativeModeTab.Builder> config) {
        return createCreativeTabDefinition(id, config, List.of());
    }

    public static CreateTabDefinition createCreativeTabDefinition(String id,
            Function<CreativeModeTab.Builder, CreativeModeTab.Builder> config, List<ItemLike> items) {
        return new CreateTabDefinition(id, config, items);
    }

    public static void initialize(IEventBus modEventBus) {
        _tabRegistry.register(modEventBus);
    }

    private final String _id;
    private final CreativeModeTab _tab;
    private final RegistryObject<CreativeModeTab> _tabRegistration;

    protected CreateTabDefinition(String id, Function<CreativeModeTab.Builder, CreativeModeTab.Builder> config,
            List<ItemLike> items) {
        _id = id;
        CreativeModeTab.Builder builder = CreativeModeTab.builder();
        builder = config.apply(builder);
        builder = builder.displayItems((parameters, output) -> {
            items.forEach(item -> {
                output.accept(item);
            });
        });
        _tab = builder.build();
        _tabRegistration = _tabRegistry.register(id, () -> _tab);
        logger.info("Regisered new createive tab {}", id);
    }

    public String getId() {
        return _id;
    }

    public CreativeModeTab getTab() {
        return _tab;

    }

    public RegistryObject<CreativeModeTab> getTabRegistration() {
        return _tabRegistration;
    }

}
