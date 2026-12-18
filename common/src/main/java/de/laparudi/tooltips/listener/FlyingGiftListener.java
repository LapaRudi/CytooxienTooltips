package de.laparudi.tooltips.listener;

import de.laparudi.tooltips.Language;
import de.laparudi.tooltips.config.CxnConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.waypoints.TrackedWaypoint;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class FlyingGiftListener {

    private static int delay = 0;
    private static boolean waiting = false;
    private static final Set<UUID> detectedBalloons = new HashSet<>();

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!CxnConfig.flyingGifts()) return;
            final LocalPlayer player = client.player;
            if (player == null || client.getConnection() == null) return;

            if (waiting) {
                delay++;
                if (delay >= 20) {
                    waiting = false;
                    delay = 0;
                    findWaypoint(client);
                }
                return;
            }

            client.getConnection().getWaypointManager().forEachWaypoint(player, waypoint -> {
                if (waiting) return;
                final UUID uuid = waypoint.id().left().orElse(null);
                final String identifier = waypoint.icon().style.identifier().toShortString();

                if (identifier.equals("cytooxien:balloon") && !detectedBalloons.contains(uuid)) {
                    waiting = true;
                }
            });
        });
    }

    private static void findWaypoint(final Minecraft client) {
        final LocalPlayer player = client.player;
        if (player == null || client.getConnection() == null) return;

        client.getConnection().getWaypointManager().forEachWaypoint(client.player, waypoint -> {
            final UUID uuid = waypoint.id().left().orElse(null);
            final String identifier = waypoint.icon().style.identifier().toShortString();
            final Vec3i vector = getWaypointLocation(waypoint);
            if (uuid == null || vector == null) return;

            if (identifier.equals("cytooxien:balloon") && !detectedBalloons.contains(uuid)) {
                detectedBalloons.add(uuid);

                player.sendSystemMessage(Component.empty());
                player.sendSystemMessage(Language.skyblockPrefix()
                        .append(Language.getComponent("event.flying_gifts.notification").withColor(0xFF06FF00))
                        .append(Component.literal(" (").withStyle(ChatFormatting.DARK_GRAY))
                        .append(Component.literal(vector.toShortString()).withColor(0xFF50C878))
                        .append(Component.literal(")").withStyle(ChatFormatting.DARK_GRAY)));
                player.sendSystemMessage(Component.empty());
            }
        });
    }

    private static void enableGlow(final Display.ItemDisplay display) {
        display.setGlowColorOverride(0xFF0000);
        display.setSharedFlag(6, true);
    }

    public static Vec3i getWaypointLocation(final TrackedWaypoint waypoint) {
        if (waypoint instanceof TrackedWaypoint.Vec3iWaypoint vec3iWaypoint) {
            return vec3iWaypoint.vector;
        }
        return null;
    }

    private static void checkNearbyDisplays(final Interaction interaction) {
        final List<Display.ItemDisplay> nearby = interaction.level().getEntitiesOfClass(
                Display.ItemDisplay.class,
                interaction.getBoundingBox().inflate(2)
        );

        for (final Display.ItemDisplay display : nearby) {
            final ItemStack item = display.getItemStack();
            if (item.isEmpty()) continue;

            final CustomModelData data = item.get(DataComponents.CUSTOM_MODEL_DATA);
            if (data == null || data.floats().isEmpty()) continue;
            final float value = data.floats().getFirst();

            if (item.is(Items.TIPPED_ARROW) && (value >= 560.0f && value <= 563.0f)) {
                enableGlow(display);
            }
        }
    }
}