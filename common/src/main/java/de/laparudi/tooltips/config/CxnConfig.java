package de.laparudi.tooltips.config;

import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import lombok.Getter;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

@Getter
public class CxnConfig {

    public static ConfigClassHandler<CxnConfig> HANDLER = ConfigClassHandler.createBuilder(CxnConfig.class)
            .id(Identifier.fromNamespaceAndPath("cytooxien_tooltips", "config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(FabricLoader.getInstance().getConfigDir().resolve("cytooxien_tooltips.json5"))
                    .setJson5(true)
                    .build())
            .build();

    @SerialEntry @Getter public boolean debug = false;
    @SerialEntry @Getter public boolean junkChestReminder = false;
    @SerialEntry @Getter public int junkChestDelay = 45;
    @SerialEntry @Getter public boolean hideAds = false;
    @SerialEntry @Getter public boolean hideAuctions = false;
    @SerialEntry @Getter public boolean emojiList = true;
    @SerialEntry @Getter public boolean flyingGifts = true;
    @SerialEntry @Getter public boolean showItemCount = false;

    @SerialEntry @Getter public int emojiButtonX = 4;
    @SerialEntry @Getter public int emojiButtonY = 40;

    public static boolean debug() { return HANDLER.instance().debug; }
    public static boolean junkChestReminder() { return HANDLER.instance().junkChestReminder; }
    public static int junkChestDelay() { return HANDLER.instance().junkChestDelay; }
    public static boolean hideAds() { return HANDLER.instance().hideAds; }
    public static boolean hideAuctions() { return HANDLER.instance().hideAuctions; }
    public static boolean emojiList() { return HANDLER.instance().emojiList; }
    public static boolean flyingGifts() { return HANDLER.instance().flyingGifts; }
    public static boolean showItemCount() { return HANDLER.instance().showItemCount; }

    public void save() {
        HANDLER.save();
    }

    public static CxnConfig get() {
        return HANDLER.instance();
    }
}
