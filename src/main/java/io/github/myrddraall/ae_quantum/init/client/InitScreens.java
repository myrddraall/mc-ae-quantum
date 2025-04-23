// package io.github.myrddraall.ae_quantum.init.client;

// import java.util.IdentityHashMap;
// import java.util.Map;

// import appeng.client.gui.AEBaseScreen;
// import appeng.client.gui.style.ScreenStyle;
// import appeng.client.gui.style.StyleManager;
// import appeng.menu.AEBaseMenu;
// import net.minecraft.client.gui.screens.MenuScreens;
// import net.minecraft.client.gui.screens.Screen;
// import net.minecraft.client.gui.screens.inventory.MenuAccess;
// import net.minecraft.network.chat.Component;
// import net.minecraft.world.entity.player.Inventory;
// import net.minecraft.world.inventory.AbstractContainerMenu;
// import net.minecraft.world.inventory.MenuType;

// public class InitScreens {
//     static final Map<MenuType<?>, String> MENU_STYLES = new IdentityHashMap<>();

//     public static void initialize() {

//     }

//     /**
//      * Registers a screen for a given menu and ensures the given style is applied
//      * after opening the screen.
//      */
//     public static <M extends AEBaseMenu, U extends AEBaseScreen<M>> void register(MenuType<M> type,
//             StyledScreenFactory<M, U> factory,
//             String stylePath) {
//         MENU_STYLES.put(type, stylePath);
//         MenuScreens.<M, U>register(type, (menu, playerInv, title) -> {
//             var style = StyleManager.loadStyleDoc(stylePath);
//             // Component
//             return factory.create(menu, playerInv, title, style);
//         });
//     }

//     /**
//      * A type definition that matches the constructors of our screens, which take an
//      * additional {@link ScreenStyle}
//      * argument.
//      */
//     @FunctionalInterface
//     public interface StyledScreenFactory<T extends AbstractContainerMenu, U extends Screen & MenuAccess<T>> {
//         U create(T t, Inventory pi, Component title, ScreenStyle style);
//     }

// }
