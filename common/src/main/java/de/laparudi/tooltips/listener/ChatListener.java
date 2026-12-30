package de.laparudi.tooltips.listener;

import de.laparudi.tooltips.CytooxienTooltips;
import de.laparudi.tooltips.config.CxnConfig;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.*;

import java.util.ArrayList;
import java.util.List;

public class ChatListener {

    public static void register() {
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, playerChatMessage, sender, boundChatType, timeStamp) -> {
            if (!CytooxienTooltips.cxn) return true;
            final String text = message.getString();

            if (CxnConfig.hideAds() && text.startsWith("\uE381") && text.contains("\uE212") && text.endsWith(")")) {
                return false;
            }

            if (CxnConfig.showItemCount()) {
                final Component modified = addItemCount(message);
                if (modified == message) return true;

                final LocalPlayer player = Minecraft.getInstance().player;
                if (player == null) return true;

                player.sendSystemMessage(modified);
                return false;
            }

            return true;
        });

        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (!CytooxienTooltips.cxn || !CxnConfig.hideAuctions()) return true;

            if (message.getString().contains("[Skyblock]") && hasItemHover(message)) {
                final String runCommand = getRunCommand(message);
                if (runCommand == null) return true;

                return !runCommand.startsWith("/ah ");
            }

            return true;
        });
    }

    private static List<Component> toFlatList(final Component message) {
        final List<Component> parts = new ArrayList<>();
        final StringBuilder text = new StringBuilder();
        final Style[] current = {Style.EMPTY};

        message.getVisualOrderText().accept((index, style, codePoint) -> {
            if (!style.equals(current[0]) && !text.isEmpty()) {
                parts.add(Component.literal(text.toString()).setStyle(current[0]));
                text.setLength(0);
            }
            current[0] = style;
            text.appendCodePoint(codePoint);
            return true;
        });

        if (!text.isEmpty()) parts.add(Component.literal(text.toString()).setStyle(current[0]));
        return parts;
    }

    private static Component addItemCount(final Component message) {
        final MutableComponent result = Component.empty();
        HoverEvent previous = null;
        boolean changed = false;

        for (final Component part : toFlatList(message)) {
            final HoverEvent hover = part.getStyle().getHoverEvent();

            if (hover instanceof HoverEvent.ShowItem show && !hover.equals(previous) && show.item().count() > 1) {
                final StringBuilder text = new StringBuilder(part.getString());
                text.insert(text.indexOf("[") + 1, show.item().count() + "x ");
                result.append(Component.literal(text.toString()).setStyle(part.getStyle()));
                changed = true;

            } else {
                result.append(part);
            }
            previous = hover;
        }

        return changed ? result : message;
    }

    private static boolean hasItemHover(final Component component) {
        final HoverEvent hover = component.getStyle().getHoverEvent();
        if (hover != null && hover.action() == HoverEvent.Action.SHOW_ITEM) {
            return true;
        }

        for (final Component sibling : component.getSiblings()) {
            if (hasItemHover(sibling)) {
                return true;
            }
        }

        return false;
    }

    private static String getRunCommand(final Component component) {
        if (component.getStyle().getClickEvent() instanceof ClickEvent.RunCommand(String command)) {
            return command;
        }

        for (final Component sibling : component.getSiblings()) {
            final String result = getRunCommand(sibling);
            if (result != null) return result;
        }

        return null;
    }
}
