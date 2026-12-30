package de.laparudi.tooltips;

import de.laparudi.tooltips.config.CxnConfig;
import de.laparudi.tooltips.exclusive.Registry;
import de.laparudi.tooltips.listener.*;
import de.laparudi.tooltips.util.EmojiList;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CytooxienTooltips implements ClientModInitializer {

	public static boolean cxn = false;
	public static final Logger LOGGER = LoggerFactory.getLogger("cytooxien-tooltips");

	@Override
	public void onInitializeClient() {
		CxnConfig.HANDLER.load();
		Registry.load();

		ItemTooltipListener.register();
		JoinListener.register();
		KeyBindListener.register();
		LanguageListener.register();
		FlyingGiftListener.register();
		ChatListener.register();
		JunkChestListener.register();
		EmojiList.register();
	}
}