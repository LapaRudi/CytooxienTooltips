package de.laparudi.tooltips.config;

import de.laparudi.tooltips.Language;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.impl.LabelOptionImpl;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class ConfigScreen {

    public static Screen create(final Screen parent, final CxnConfig config) {
        return YetAnotherConfigLib.createBuilder()
                .title(Component.literal("Cytooxien Tooltips Config"))

                .category(ConfigCategory.createBuilder()
                        .name(Language.getComponent("settings.general"))

                        .option(Option.<Boolean>createBuilder()
                                .name(Language.getComponent("settings.junkchest_reminder"))
                                .description(OptionDescription.of(Language.getComponent("settings.junkchest_reminder.description")))
                                .binding(false, config::isJunkChestReminder, newVal -> config.junkChestReminder = newVal)
                                .controller(TickBoxControllerBuilder::create)
                                .build())

                        .option(Option.<Integer>createBuilder()
                                .name(Language.getComponent("settings.junkchest_reminder_delay"))
                                .description(OptionDescription.of(Language.getComponent("settings.junkchest_reminder_delay.description")))
                                .binding(45, () -> config.junkChestDelay, newVal -> config.junkChestDelay = newVal)
                                .controller(option -> IntegerSliderControllerBuilder.create(option).range(5, 120).step(5))
                                .build())

                        .option(empty())

                        .option(Option.<Boolean>createBuilder()
                                .name(Language.getComponent("settings.debug_mode"))
                                .description(OptionDescription.of(Language.getComponent("settings.debug_mode.description")))
                                .binding(false, config::isDebug, newVal -> config.debug = newVal)
                                .controller(TickBoxControllerBuilder::create)
                                .build())
                        .build())

                .category(ConfigCategory.createBuilder()
                        .name(Language.getComponent("settings.chat"))

                        .option(Option.<Boolean>createBuilder()
                                .name(Language.getComponent("settings.emoji_list"))
                                .description(OptionDescription.of(Language.getComponent("settings.emoji_list.description")))
                                .binding(true, config::isEmojiList, newVal -> config.emojiList = newVal)
                                .controller(TickBoxControllerBuilder::create)
                                .build())

                        .option(Option.<Boolean>createBuilder()
                                .name(Language.getComponent("settings.showitem_count"))
                                .description(OptionDescription.of(Language.getComponent("settings.showitem_count.description")))
                                .binding(false, config::isShowItemCount, newVal -> config.showItemCount = newVal)
                                .controller(TickBoxControllerBuilder::create)
                                .build())

                        .option(empty())

                        .option(Option.<Boolean>createBuilder()
                                .name(Language.getComponent("settings.hide_ads"))
                                .description(OptionDescription.of(Language.getComponent("settings.hide_ads.description")))
                                .binding(false, config::isHideAds, newVal -> config.hideAds = newVal)
                                .controller(TickBoxControllerBuilder::create)
                                .build())

                        .option(Option.<Boolean>createBuilder()
                                .name(Language.getComponent("settings.hide_auctions"))
                                .description(OptionDescription.of(Language.getComponent("settings.hide_auctions.description")))
                                .binding(false, config::isHideAuctions, newVal -> config.hideAuctions = newVal)
                                .controller(TickBoxControllerBuilder::create)
                                .build())
                        .build())

                .category(ConfigCategory.createBuilder()
                        .name(Language.getComponent("settings.event"))

                        .option(Option.<Boolean>createBuilder()
                                .name(Language.getComponent("settings.flying_gifts"))
                                .description(OptionDescription.of(Language.getComponent("settings.flying_gifts.description")))
                                .binding(true, config::isFlyingGifts, newVal -> config.flyingGifts = newVal)
                                .controller(TickBoxControllerBuilder::create)
                                .build())
                        .build())

                .save(config::save)
                .build()
                .generateScreen(parent);
    }

    private static LabelOption empty() {
        return new LabelOptionImpl(Component.empty()) {
            @Override
            public @NonNull Component name() {
                return Component.empty();
            }
        };
    }
}
