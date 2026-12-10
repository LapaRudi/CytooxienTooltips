package de.laparudi.tooltips.listener;

import com.mojang.blaze3d.platform.InputConstants;
import de.laparudi.tooltips.config.ConfigScreen;
import de.laparudi.tooltips.config.CxnConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public class KeyBindListener {

    private static KeyMapping debugToggleKey;

    public static void register() {
        debugToggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("Cytooxien Tooltips Settings", InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            if (debugToggleKey.consumeClick()) {
                client.setScreenAndShow(ConfigScreen.create(null, CxnConfig.get()));
            }
        });
    }
}
