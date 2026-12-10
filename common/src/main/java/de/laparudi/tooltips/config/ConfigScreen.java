package de.laparudi.tooltips.config;

import de.laparudi.tooltips.Language;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen {

    public static Screen create(final Screen parent, final CxnConfig config) {
        return YetAnotherConfigLib.createBuilder()
                .title(Component.literal("Cytooxien Tooltips Config"))

                .category(ConfigCategory.createBuilder()
                        .name(Language.getComponent("settings.general"))

                        .option(Option.<Boolean>createBuilder()
                                .name(Language.getComponent("settings.flying_gifts"))
                                .description(OptionDescription.of(Language.getComponent("settings.flying_gifts.description")))
                                .binding(true, config::isFlyingGifts, newVal -> config.flyingGifts = newVal)
                                .controller(BooleanControllerBuilder::create)
                                .build())

                        .option(Option.<Boolean>createBuilder()
                                .name(Language.getComponent("settings.debug_mode"))
                                .description(OptionDescription.of(Language.getComponent("settings.debug_mode.description")))
                                .binding(false, config::isDebug, newVal -> config.debug = newVal)
                                .controller(BooleanControllerBuilder::create)
                                .build())
                        .build())

                .category(ConfigCategory.createBuilder()
                        .name(Language.getComponent("settings.chat"))

                        .option(Option.<Boolean>createBuilder()
                                .name(Language.getComponent("settings.hide_auctions"))
                                .description(OptionDescription.of(Language.getComponent("settings.hide_auctions.description")))
                                .binding(false, config::isHideAuctions, newVal -> config.hideAuctions = newVal)
                                .controller(BooleanControllerBuilder::create)
                                .build())

                        .option(Option.<Boolean>createBuilder()
                                .name(Language.getComponent("settings.hide_ads"))
                                .description(OptionDescription.of(Language.getComponent("settings.hide_ads.description")))
                                .binding(false, config::isHideAds, newVal -> config.hideAds = newVal)
                                .controller(BooleanControllerBuilder::create)
                                .build())
                        .build())

                .save(config::save)
                .build()
                .generateScreen(parent);
    }
}
