package io.github.myrddraall.ae_quantum.common.definitions;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import appeng.client.gui.AEBaseScreen;
import appeng.init.client.InitScreens;
import appeng.init.client.InitScreens.StyledScreenFactory;
import appeng.menu.AEBaseMenu;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.MenuType;

public class MenuDefinition<TMenu extends AEBaseMenu, TScreen extends AEBaseScreen<TMenu>, TResource extends Screen & MenuAccess<TMenu>> {
    private static final Logger logger = LoggerFactory.getLogger(MenuDefinition.class);

    public static final <TMenu extends AEBaseMenu, TScreen extends AEBaseScreen<TMenu>, TResource extends Screen & MenuAccess<TMenu>> MenuDefinition<TMenu, TScreen, TResource> createMenuDefinition(
            MenuType<TMenu> menuType, StyledScreenFactory<TMenu, TScreen> screenFactory, String jsonPath) {
        return new MenuDefinition<>(menuType, screenFactory, jsonPath);
    }

    public static final <TMenu extends AEBaseMenu, TScreen extends AEBaseScreen<TMenu>, TResource extends Screen & MenuAccess<TMenu>> void registerAll() {
        _definitions.forEach(MenuDefinition::register);
    }

    private static final List<MenuDefinition<?, ?, ?>> _definitions = new ArrayList<>();
    private static final Map<MenuType<?>, String> _styles = new IdentityHashMap<>();

    private final MenuType<TMenu> _menuType;
    private final StyledScreenFactory<TMenu, TScreen> _screenFactory;
    private final String _jsonPath;

    public MenuDefinition(MenuType<TMenu> menuType, StyledScreenFactory<TMenu, TScreen> screenFactory,
            String jsonPath) {
        this._menuType = menuType;
        this._jsonPath = jsonPath;
        _screenFactory = screenFactory;
        _styles.put(menuType, jsonPath);
        _definitions.add(this);
        logger.info("Created menu definition: {} -> {}", menuType, jsonPath);
    }

    public void register() {
        // MenuScreens.<TMenu, TScreen>register(_menuType, (menu, playerInv, title) -> {
        // var style = StyleManager.loadStyleDoc(_jsonPath);
        // return _screenFactory.create(menu, playerInv, title, style);
        // });
        InitScreens.register(_menuType, _screenFactory, _jsonPath);
        logger.info("Registered menu definition: {} -> {}", _menuType, _jsonPath);

    }

}
