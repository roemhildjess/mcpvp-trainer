package com.example.pvpmod.client.gui.screens;

import com.example.pvpmod.technique.Technique;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Detail view for a single technique with "Üben"-button.
 */
public class TechniqueDetailScreen extends Screen {

    private final Technique technique;

    public TechniqueDetailScreen(Technique technique) {
        super(Component.literal(technique.getName()));
        this.technique = technique;
    }

    @Override
    protected void init() {
        super.init();
        // Back button
        addRenderableWidget(new net.minecraft.client.gui.components.Button.Builder(
                Component.literal("← Back"),
                button -> minecraft.setScreen(new ModeScreen(technique.getMode())))
                .bounds(10, 10, 60, 20).build());

        // "Üben" button
        addRenderableWidget(new net.minecraft.client.gui.components.Button.Builder(
                Component.literal("Üben"),
                button -> {
                    // Trigger training start on server side
                    // Client sends a packet; server responds by spawning arena + bot
                    minecraft.setScreen(null);
                })
                .bounds(width / 2 - 60, height - 40, 120, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        int y = 35;
        int left = 10;
        int right = width - 10;

        graphics.drawString(font, technique.getName(), left, y, 0xFFFFFF, true);
        y += 14;
        graphics.drawString(font, "Type: " + technique.getType() + " | Difficulty: " + (technique.getCooldownTicks() / 20) + "s cooldown", left, y, 0xAAAAAA, true);
        y += 14;
        graphics.drawString(font, "Cooldown: " + technique.getCooldownTicks() + " ticks | Range: " + technique.getMinRangeBlocks() + "-" + technique.getMaxRangeBlocks() + " blocks", left, y, 0xAAAAAA, true);
        y += 20;

        graphics.drawString(font, "Description:", left, y, 0xFFFFFF, true);
        y += 12;
        for (String line : wrapText(technique.getDescription(), right - left)) {
            graphics.drawString(font, line, left, y, 0xDDDDDD, true);
            y += 12;
        }
        y += 6;

        graphics.drawString(font, "When useful:", left, y, 0xFFFFFF, true);
        y += 12;
        for (String line : wrapText(technique.getWhenUseful(), right - left)) {
            graphics.drawString(font, line, left, y, 0xDDDDDD, true);
            y += 12;
        }
        y += 6;

        graphics.drawString(font, "When NOT useful:", left, y, 0xFFFFFF, true);
        y += 12;
        for (String line : wrapText(technique.getWhenNotUseful(), right - left)) {
            graphics.drawString(font, line, left, y, 0xDDDDDD, true);
            y += 12;
        }
        y += 6;

        graphics.drawString(font, "Counters:", left, y, 0xFFFFFF, true);
        y += 12;
        for (String line : wrapText(technique.getTypicalCounters(), right - left)) {
            graphics.drawString(font, line, left, y, 0xDDDDDD, true);
            y += 12;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private List<String> wrapText(String text, int maxWidth) {
        List<String> lines = new java.util.ArrayList<>();
        if (text == null || text.isEmpty()) return lines;
        String[] words = text.split(" ");
        StringBuilder current = new StringBuilder();
        for (String word : words) {
            if (current.length() + word.length() + 1 > maxWidth / 6) {
                lines.add(current.toString());
                current = new StringBuilder(word);
            } else {
                if (current.length() > 0) current.append(" ");
                current.append(word);
            }
        }
        if (current.length() > 0) lines.add(current.toString());
        return lines;
    }
}