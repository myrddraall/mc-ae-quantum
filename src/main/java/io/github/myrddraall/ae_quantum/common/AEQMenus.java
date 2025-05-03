package io.github.myrddraall.ae_quantum.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.myrddraall.ae_quantum.client.gui.menus.TestPartMenu;
import io.github.myrddraall.ae_quantum.client.gui.screens.TestPartScreen;
import io.github.myrddraall.ae_quantum.common.definitions.MenuDefinition;

public class AEQMenus {
    private static final Logger logger = LoggerFactory.getLogger(AEQMenus.class);

    public static void initialize() {
        logger.info("Initializing AEQ Menus...");
        MenuDefinition.createMenuDefinition(TestPartMenu.TYPE, TestPartScreen::new, "/screens/my_custom_screen.json");
    }

    public static void register() {
        logger.info("Registering AEQ Menus...");
        MenuDefinition.registerAll();
    }
}
