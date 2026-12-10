package de.laparudi.tooltips.listener;

import de.laparudi.tooltips.config.CxnConfig;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;

public class ChatListener {

    public static void register() {
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, playerChatMessage, sender, boundChatType, timeStamp) -> {
            final String text = message.getString();

            if (CxnConfig.hideAds()) {
                return !text.startsWith("\uE381") || !text.contains("\uE212") || !text.endsWith(")");
            }

            return true;
        });

        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (!CxnConfig.hideAuctions()) return true;

            if (message.getString().contains("[Skyblock]") && hasItemHover(message)) {
                final String runCommand = getRunCommand(message);
                if (runCommand == null) return true;

                return !runCommand.startsWith("RunCommand[command=/ah");
            }

            return true;
        });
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
        final ClickEvent click = component.getStyle().getClickEvent();

        if (click != null && click.action() == ClickEvent.Action.RUN_COMMAND) {
            return click.toString();
        }

        for (final Component sibling : component.getSiblings()) {
            final String result = getRunCommand(sibling);
            if (result != null) return result;
        }

        return null;
    }
}
