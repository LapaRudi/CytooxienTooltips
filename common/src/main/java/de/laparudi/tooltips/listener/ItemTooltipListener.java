package de.laparudi.tooltips.listener;

import de.laparudi.tooltips.CytooxienTooltips;
import de.laparudi.tooltips.Language;
import de.laparudi.tooltips.config.CxnConfig;
import de.laparudi.tooltips.exclusive.Registry;
import de.laparudi.tooltips.util.LoreUtils;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ItemTooltipListener {
    
    public static void register() {
        ItemTooltipCallback.EVENT.register( (itemStack, context, flag, lines) -> {
            if (!CytooxienTooltips.cxn) return;
            final CustomModelData data = itemStack.get(DataComponents.CUSTOM_MODEL_DATA);

            final int id = (data != null && !data.floats().isEmpty()) ? data.floats().getFirst().intValue() : -1;
            final String idDisplay = id == -1 ? Language.get("model_data.none") : String.valueOf(id);
            
            final Item item = itemStack.getItem();
            final List<Component> vanillaTooltips = flag.isAdvanced() ?
                    new ArrayList<>(lines.subList(lines.size() - 2, lines.size())) : Collections.emptyList();
            
            if (flag.isAdvanced()) {
                lines.removeLast();
                lines.removeLast();
            }

            final CustomData customData = itemStack.get(DataComponents.CUSTOM_DATA);
            final CompoundTag bukkit = customData == null ? null : customData.copyTag().getCompound("PublicBukkitValues").orElse(null);
            final boolean registered = bukkit != null && bukkit.getBooleanOr("treasurechestitems:modelblock_registered", false);

            final int exclusiveLine = registered ? 2 : 1;
            final Component lore = Registry.getLore(id, item);

            if (lore != null && lines.size() > exclusiveLine && lines.get(exclusiveLine).getString().contains("\uE210")) {
                final MutableComponent current = lines.get(exclusiveLine).copy();
                lines.set(exclusiveLine, current.append(Component.literal(" ")).append(lore));
            }

            if (bukkit != null) {
                final long itemStorageCapacity = bukkit.getLong("treasurechestitems:skyblockx.item_storage_storage").orElse(0L);
                final long venditorCapacity = bukkit.getLong("treasurechestitems:skyblockx.venditorplus_storage").orElse(0L);
                final int storageChestPages = bukkit.getInt("treasurechestitems:specialitems.storage_chest_pages").orElse(0);
                final long turnipTimestamp = bukkit.getLong("treasurechestitems:turnip_4_harvesttime").orElse(0L);
                final String specialItem = bukkit.getString("treasurechestitems:special_item").orElse("");

                final int defaultEmptyLine = LoreUtils.findEmptyLine(lines, 2) + 1;
                final int thirdEmptyLine = LoreUtils.findEmptyLine(lines, 3);
                final int secondEmptyLine = LoreUtils.findEmptyLine(lines, 2);

                if (id == 1001340 && itemStorageCapacity > 5000) {
                    lines.add(thirdEmptyLine, LoreUtils.storageFormat(itemStorageCapacity, "item_storage"));

                } else if (id == 1007012 && lines.size() > 4 && venditorCapacity > 5000) {
                    lines.add(thirdEmptyLine, LoreUtils.storageFormat(venditorCapacity, "venditor"));

                } else if (id == 1101034) {
                    final int pagesLine = LoreUtils.findLineByIntValue(lines, storageChestPages);

                    if (pagesLine != -1) {
                        lines.set(pagesLine, LoreUtils.formatStorageChest(lines.get(pagesLine).copy(), storageChestPages));
                    }

                    if (storageChestPages >= 20) {
                        lines.add(thirdEmptyLine, LoreUtils.storageFormat(storageChestPages, "storage_chest"));
                    }

                } else if ((id >= 1100979 && id <= 1100988) || (id >= 1100998 && id <= 1101002)) {
                    final int line = LoreUtils.turnipLoreSize(bukkit);
                    if (line != -1) {
                        lines.addAll(Math.min(line, lines.size()), LoreUtils.turnipFormat(turnipTimestamp));
                    }

                } else if ((id == 1100957 || id == 1100958 || id == 1100959) && lines.stream().anyMatch(line -> line.getString().contains("|"))) {
                    lines.addAll(secondEmptyLine, LoreUtils.generatorFormat(bukkit));

                } else if (specialItem.equals("spawner")) {
                    final int capacity = bukkit.getInt("treasurechestitems:spawner_original_spawns").orElse(-1);
                    final int capacityLine = LoreUtils.findLineByIntValue(lines, capacity);

                    if (capacityLine != -1) {
                        lines.set(capacityLine, LoreUtils.formatSpawner(bukkit));
                    }

                } else if (specialItem.equals("watering_can") || specialItem.equals("golden_watering_can")) {
                    final int durability = bukkit.getInt("treasurechestitems:" + specialItem + "_wateruses").orElse(0);
                    final Component formatted = LoreUtils.formatWateringCan(durability);

                    if (durability != 0 && !flag.isAdvanced()) {
                        lines.add(Component.empty());
                        lines.add(defaultEmptyLine, formatted);
                    }

                } else if (specialItem.startsWith("fishing.fishing_cup_")) {
                    lines.add(thirdEmptyLine, LoreUtils.formatFishingTrophy(bukkit, specialItem));

                } else if (specialItem.equals("money_pouch")) {
                    lines.add(secondEmptyLine, LoreUtils.formatMoneyPouch(bukkit));
                }

                if (CxnConfig.debug()) {
                    lines.add(Component.empty());
                    lines.add(Component.literal(Language.get("model_data.name") + ": ").withColor(0xFF39FF14)
                            .append(Component.literal(idDisplay).withColor(0xFFD81E5B)));
                    lines.add(Component.empty());

                    Arrays.stream(bukkit.toString().split(",")).forEach(tagPart -> lines.add(Component.literal(tagPart)));
                    lines.addAll(vanillaTooltips);
                    return;
                }
            }

            if (CxnConfig.debug()) {
                lines.add(Component.empty());
                lines.add(Component.literal(Language.get("model_data.name") + ": ").withColor(0xFF39FF14).append(Component.literal(idDisplay).withColor(0xFFD81E5B)));
            }

            lines.addAll(vanillaTooltips);
        });
    }
}
