package de.laparudi.tooltips.util;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.platform.InputConstants;
import de.laparudi.tooltips.CytooxienTooltips;
import de.laparudi.tooltips.config.CxnConfig;
import de.laparudi.tooltips.emoji.EmojiRenderer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class EmojiList {

    private static final Map<String, String> emojis = loadEmojis();
    private static final FontDescription FONT = new FontDescription.Resource(Identifier.parse("minecraft:icon"));

    private static final int SIZE = 16, CELL = 16, COLUMNS = 8, ROWS = 6, HEADER = 12;
    private static final int WIDTH = COLUMNS * CELL, HEIGHT = ROWS * CELL + HEADER;

    private static int x, y, scroll;
    private static boolean open, dragging;
    private static double offsetX, offsetY;

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!CytooxienTooltips.cxn || !CxnConfig.emojiList() || !(screen instanceof ChatScreen)) return;
            dragging = false;

            x = CxnConfig.get().emojiButtonX;
            y = CxnConfig.get().emojiButtonY;
            EmojiRenderer.register(screen);

            ScreenMouseEvents.allowMouseClick(screen).register((current, event) ->
                    !click(current, event.x(), event.y(), event.button()));

            ScreenMouseEvents.allowMouseRelease(screen).register((current, event) -> {
                if (dragging && event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
                    dragging = false;
                    CxnConfig.HANDLER.instance().emojiButtonX = x;
                    CxnConfig.HANDLER.instance().emojiButtonY = y;
                    CxnConfig.HANDLER.save();
                }
                return true;
            });

            ScreenMouseEvents.allowMouseScroll(screen).register((current, mouseX, mouseY, horizontal, vertical) -> {
                if (!open || !overPanel(current, mouseX, mouseY)) return true;
                scroll -= (int) Math.signum(vertical);
                return false;
            });
        });
    }

    private static Map<String, String> loadEmojis() {
        final String path = "/assets/cytooxien-tooltips/emojis.json";

        try (InputStream stream = EmojiList.class.getResourceAsStream(path)) {
            if (stream == null) {
                CytooxienTooltips.LOGGER.info("Emoji-Datei nicht gefunden: {}", path);
                return new TreeMap<>();
            }

            final Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
            final Map<String, String> loaded = new Gson().fromJson(reader, new TypeToken<TreeMap<String, String>>() {}.getType());
            return loaded != null ? loaded : new TreeMap<>();

        } catch (final IOException | JsonParseException exception) {
            CytooxienTooltips.LOGGER.info("Emojis konnten nicht geladen werden", exception);
            return new TreeMap<>();
        }
    }

    private static boolean click(final Screen screen, final double mouseX, final double mouseY, final int button) {
        if (inside(mouseX, mouseY, x, y, SIZE, SIZE)) {
            if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
                dragging = true;
                offsetX = mouseX - x;
                offsetY = mouseY - y;

            } else if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                open = !open;
            }

            return true;
        }

        if (!open || !overPanel(screen, mouseX, mouseY)) return false;
        final int gridY = panelY(screen) + HEADER;

        if (button == InputConstants.MOUSE_BUTTON_LEFT && mouseY >= gridY) {
            final int column = (int) (mouseX - panelX(screen)) / CELL;
            final int row = (int) (mouseY - gridY) / CELL;
            final int index = (scroll + row) * COLUMNS + column;
            final List<Map.Entry<String, String>> emojis = List.copyOf(EmojiList.emojis.entrySet());

            if (index < emojis.size()) {
                screen.children().stream()
                        .filter(EditBox.class::isInstance)
                        .map(EditBox.class::cast)
                        .findFirst()
                        .ifPresent(input -> input.insertText(":" + emojis.get(index).getKey() + ": "));
            }
        }
        return true;
    }

    public static void draw(final Screen screen, final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY) {
        final List<Map.Entry<String, String>> emojis = List.copyOf(EmojiList.emojis.entrySet());
        if (emojis.isEmpty()) return;

        if (dragging) {
            x = (int) (mouseX - offsetX);
            y = (int) (mouseY - offsetY);
        }

        x = Math.clamp(x, 0, Math.max(0, screen.width - SIZE));
        y = Math.clamp(y, 0, Math.max(0, screen.height - SIZE));

        TooltipRenderUtil.extractTooltipBackground(graphics, x + 3, y + 3, SIZE - 6, SIZE - 6, null);
        drawEmoji(graphics, EmojiList.emojis.getOrDefault("pepe", "\uE517"), x + 4, y + 4);
        if (!open) return;

        String hovered = "";
        final int px = panelX(screen), py = panelY(screen);
        final int maxScroll = Math.max(0, (emojis.size() + COLUMNS - 1) / COLUMNS - ROWS);
        scroll = Math.clamp(scroll, 0, maxScroll);
        TooltipRenderUtil.extractTooltipBackground(graphics, px, py, WIDTH, HEIGHT, null);

        for (int i = 0; i < COLUMNS * ROWS; i++) {
            final int index = scroll * COLUMNS + i;
            if (index >= emojis.size()) break;

            final int cellX = px + (i % COLUMNS) * CELL;
            final int cellY = py + HEADER + (i / COLUMNS) * CELL;

            if (inside(mouseX, mouseY, cellX, cellY, CELL, CELL)) {
                graphics.fill(cellX, cellY, cellX + CELL, cellY + CELL, 0x40FFFFFF);
                hovered = ":" + emojis.get(index).getKey() + ":";
            }

            drawEmoji(graphics, emojis.get(index).getValue(), cellX + 3, cellY + 4);
        }

        graphics.text(Minecraft.getInstance().font, hovered, px + 3, py + 2, 0xFFFFFFFF);
    }

    private static void drawEmoji(final GuiGraphicsExtractor graphics, final String emoji, final int x, final int y) {
        graphics.text(Minecraft.getInstance().font, Component.literal(emoji).withStyle(style -> style.withFont(FONT)), x, y, 0xFFFFFFFF);
    }

    private static int panelX(final Screen screen) {
        return Math.clamp(x, 4, Math.max(4, screen.width - WIDTH - 4));
    }

    private static int panelY(final Screen screen) {
        final int below = y + SIZE + 4;
        return below + HEIGHT + 4 <= screen.height ? below : Math.max(4, y - HEIGHT - 4);
    }

    private static boolean overPanel(final Screen screen, final double mouseX, final double mouseY) {
        return inside(mouseX, mouseY, panelX(screen), panelY(screen), WIDTH, HEIGHT);
    }

    private static boolean inside(final double mouseX, final double mouseY,
                                  final int left, final int top, final int width, final int height) {
        return mouseX >= left && mouseX < left + width && mouseY >= top && mouseY < top + height;
    }
}