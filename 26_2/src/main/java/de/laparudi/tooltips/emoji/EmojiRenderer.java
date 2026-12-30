package de.laparudi.tooltips.emoji;

import de.laparudi.tooltips.util.EmojiList;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.Screen;

public class EmojiRenderer {
    public static void register(final Screen screen) {
        ScreenEvents.afterExtract(screen).register((current, graphics, mouseX, mouseY, tickDelta) ->
                EmojiList.draw(current, graphics, mouseX, mouseY));
    }
}
