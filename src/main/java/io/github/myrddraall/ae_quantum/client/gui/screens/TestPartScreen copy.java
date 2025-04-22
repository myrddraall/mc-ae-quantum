// package io.github.myrddraall.ae_quantum.client.gui.screens;

// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;

// import appeng.client.gui.implementations.UpgradeableScreen;
// import appeng.client.gui.style.ScreenStyle;
// import appeng.client.gui.widgets.ProgressBar;
// import appeng.menu.interfaces.IProgressProvider;
// import appeng.util.Platform;
// import io.github.myrddraall.ae_quantum.client.gui.menus.TestPartMenu;
// import io.github.myrddraall.ae_quantum.client.gui.widgets.BlitterWidget;
// import io.github.myrddraall.ae_quantum.common.data.TeleporterPads.FrequencyStatus;
// import io.github.myrddraall.ae_quantum.common.localization.GuiText;
// import net.minecraft.network.chat.Component;
// import net.minecraft.world.entity.player.Inventory;

// public class TestPartScreen extends UpgradeableScreen<TestPartMenu> {
//     private static final Logger logger = LoggerFactory.getLogger(TestPartScreen.class);

//     private final ProgressBar energyBarThis;
//     // private final BlitterWidget energyBarBgThis;
//     // private final BlitterWidget energySlotBgThis;
//     // private final BlitterWidget storageSlotBgThis;

//     private final ProgressBar energyBarOther;
//     // private final BlitterWidget energyBarBgOther;
//     // private final BlitterWidget energySlotBgOther;
//     // private final BlitterWidget storageSlotBgOther;

//     public TestPartScreen(TestPartMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
//         super(menu, playerInventory, title, style);
//         logger.info("TestPartScreen created: {} {}", menu, playerInventory);

//         // energySlotBgThis = new BlitterWidget(style.getImage("slotBg"));
//         // widgets.add("energySlotBgThis", energySlotBgThis);

//         // energySlotBgOther = new BlitterWidget(style.getImage("slotBg"));
//         // widgets.add("energySlotBgOther", energySlotBgOther);

//         // storageSlotBgThis = new BlitterWidget(style.getImage("slotBg"));
//         // widgets.add("storageSlotBgThis", storageSlotBgThis);

//         // storageSlotBgOther = new BlitterWidget(style.getImage("slotBg"));
//         // widgets.add("storageSlotBgOther", storageSlotBgOther);

//         // energyBarBgThis = new BlitterWidget(style.getImage("energyBarBg"));
//         // widgets.add("energyBarBgThis", energyBarBgThis);

//         // energyBarBgOther = new BlitterWidget(style.getImage("energyBarBg"));
//         // widgets.add("energyBarBgOther", energyBarBgOther);

//         /*
//         ,
//     "energyBarBgThis": {
//       "left": 67,
//       "top": 15
//     },
//     "energyBarThis": {
//       "left": 67,
//       "top": 15
//     },
//     "energyBarBgOther": {
//       "left": 103,
//       "top": 15
//     },
//     "energyBarOther": {
//       "left": 103,
//       "top": 15
//     },
    
//     "energySlotBg": {
//       "left": 49,
//       "top": 14
//     },
//     "energySlotBgOther": {
//       "left": 109,
//       "top": 14
//     },
//     "storageSlotBg": {
//       "left": 29,
//       "top": 14
//     },
//     "storageSlotBgOther": {
//       "left": 129,
//       "top": 14
//     } 
//       */

//         energyBarThis = new ProgressBar(new IProgressProvider() {
//             @Override
//             public int getCurrentProgress() {
//                 return (int) menu.internalCapacitor;
//             }

//             @Override
//             public int getMaxProgress() {
//                 return (int) menu.internalCapacitorMax;
//             }
//         }, style.getImage("energyBar"), ProgressBar.Direction.VERTICAL);
//         widgets.add("energyBarThis", energyBarThis);

//         energyBarOther = new ProgressBar(new IProgressProvider() {
//             @Override
//             public int getCurrentProgress() {
//                 return (int) menu.internalCapacitorOther;
//             }

//             @Override
//             public int getMaxProgress() {
//                 return (int) menu.internalCapacitorMaxOther;
//             }
//         }, style.getImage("energyBar"), ProgressBar.Direction.VERTICAL);
//         widgets.add("energyBarOther", energyBarOther);

        
        
//         // energyBarOther.setAlpha(DOUBLE_CLICK_THRESHOLD_MS);
//         // energyBarBgOther.
//     }

//     @Override
//     protected void updateBeforeRender() {
//         super.updateBeforeRender();
//         setTextHidden("link_status", menu.linkStatus != FrequencyStatus.LINKED);
//         updateProgressBars();
//     }

//     private void updateOtherSideGui() {
//         if(menu.linkStatus != FrequencyStatus.LINKED){
//             // Screen.hideWidgets(
//             //     (AbstractWidget)energyBarOther,
//             //     (AbstractWidget)energyBarBgOther,
//             //     (AbstractWidget)energySlotBgOther,
//             //     (AbstractWidget)storageSlotBgOther
//             // );
//         }else{

//         }
//     }

//     private void updateProgressBars() {
//         var powerThis = GuiText.PowerAmountTooltip.text(Platform.formatPower(menu.internalCapacitor, false),
//                 Platform.formatPower(menu.internalCapacitorMax, false));
//         var rateThis = GuiText.PowerRateTooltip.text(Platform.formatPower(menu.internalCapacitorChargeRate, true));
//         var powerOther = GuiText.PowerAmountTooltip.text(Platform.formatPower(menu.internalCapacitorOther, false),
//                 Platform.formatPower(menu.internalCapacitorMaxOther, false));
//         var rateOther = GuiText.PowerRateTooltip
//                 .text(Platform.formatPower(menu.internalCapacitorChargeRateOther, true));

//         var tooltipThis = powerThis;
//         if (menu.internalCapacitor < menu.internalCapacitorMax) {
//             tooltipThis = powerThis.append("\n").append(rateThis);
//         }

//         var tooltipOther = powerOther;
//         if (menu.internalCapacitorOther < menu.internalCapacitorMaxOther) {
//             tooltipOther = powerOther.append("\n").append(rateOther);
//         }

//         this.energyBarThis.setFullMsg(tooltipThis);
//         this.energyBarOther.setFullMsg(tooltipOther);
//     }
// }