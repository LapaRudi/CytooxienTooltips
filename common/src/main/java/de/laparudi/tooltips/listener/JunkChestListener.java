package de.laparudi.tooltips.listener;

import de.laparudi.tooltips.CytooxienTooltips;import de.laparudi.tooltips.Language;
import de.laparudi.tooltips.config.CxnConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class JunkChestListener {

    public static boolean opened = false;
    private static final BlockPos position = new BlockPos(-17, 64, 7);

    private static boolean isJunkChestHologram(final Display.TextDisplay display) {
        final String text = display.getText().getString();
        if (text.isEmpty()) return false;

        final String[] lines = text.split("\n");
        final String lastLine = lines[lines.length - 1].trim();
        if (!lastLine.startsWith("(") || !lastLine.endsWith(")")) return false;

        final TextColor color = display.getText().getSiblings().getLast().getStyle().getColor();
        return color != null && color.getValue() == 0xAAAAAA;
    }

    private static void checkJunkChest(final Level level) {
        final AABB boundingBox = new AABB(position);
        final List<Display.TextDisplay> displays = level.getEntitiesOfClass(Display.TextDisplay.class, boundingBox);
        if (displays.isEmpty()) return;

        for (final Display.TextDisplay display : displays) {
            if (!isJunkChestHologram(display)) continue;
            opened = !display.getText().getString().startsWith("\uE001");
            return;
        }
    }

    public static void register() {
        ClientEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (!CytooxienTooltips.cxn || !CxnConfig.junkChestReminder() || !entity.blockPosition().equals(position)) return;

            if (entity instanceof Display.TextDisplay) {
                CompletableFuture.delayedExecutor(1, TimeUnit.SECONDS).execute(() -> {
                    Minecraft.getInstance().execute(() -> checkJunkChest(world));
                });
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!CytooxienTooltips.cxn || !CxnConfig.junkChestReminder()) return;
            final LocalPlayer player = client.player;
            if (client.level == null || player == null) return;

            if (player.tickCount % (20 * 3) == 0) {
                checkJunkChest(client.level);
            }

            if (!opened && player.tickCount % (20 * 60 * CxnConfig.junkChestDelay()) == 0) {
                player.sendSystemMessage(Language.componentPrefix("junkchest_reminder.message", 0x3DD5FF));
            }
        });
    }
}
