package io.github.myrddraall.ae_quantum.common.localization;

import javax.annotation.Nullable;

import appeng.core.localization.LocalizationEnum;
import io.github.myrddraall.ae_quantum.AEQMod;
import net.minecraft.network.chat.Component;

public enum GuiText implements LocalizationEnum {
    Linked("Linked"),
    TeleporterPads("Teleporter Pads"),
    PowerAmountTooltip("%s / %s"),
    PowerRateTooltip("Rate: %s"),
    Cooldown("Cooldown"),
    Frequency("%s"),

    ScanOnPulse("Scan once per pulse"),
    ScanWithSignal("Scan with signal"),
    ScanWithoutSignal("Scan without signal"),
    ScanContinuously("Scan continuously"),

    RecieveWithSignal("Recieve with signal"),
    RecieveWithoutSignal("Recieve without signal"),
    RecieveContinuously("Recieve continuously");
    // AEPerTick("A");

    private final String baseName;

    @Nullable
    private final String englishText;
    private final Component text;

    GuiText(@Nullable String englishText) {
        this(englishText, "gui." + AEQMod.MODID);
    }

    GuiText(@Nullable String englishText, String baseName) {
        this.baseName = baseName;
        this.englishText = englishText;
        this.text = Component.translatable(getTranslationKey());
    }

    // @Override
    // public String getTranslationKey() {
    // return this.baseName + '.' + name();
    // }

    public String getLocal() {
        return text.getString();
    }

    @Override
    public String getEnglishText() {
        return englishText;
    }

    @Override
    public String getTranslationKey() {
        return this.baseName + '.' + name();
    }

}
