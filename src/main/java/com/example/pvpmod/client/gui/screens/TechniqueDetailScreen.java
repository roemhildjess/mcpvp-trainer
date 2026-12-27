package com.example.pvpmod.client.gui.screens;

import com.example.pvpmod.technique.Technique;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Detail view for a single technique. */
public class TechniqueDetailScreen extends Screen {
    private final Technique technique;

    public TechniqueDetailScreen(Technique technique) {
        super(Component.literal(technique.getName()));
        this.technique = technique;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new Button.Builder(
                Component.literal("← Back"),
                button -> minecraft.gui.setScreen(new ModeScreen(technique.getMode())))
                .bounds(10, 10, 60, 20).build());

        // The current project does not register a training-start network payload.
        // Do not display a button that falsely claims to start a server session.
        addRenderableWidget(new Button.Builder(
                Component.literal("Schließen"),
                button -> minecraft.gui.setScreen(null))
                .bounds(width / 2 - 60, height - 40, 120, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int left = 10;
        int y = 35;
        int maxWidth = Math.max(40, width - 20);

        graphics.text(font, technique.getName(), left, y, 0xFFFFFFFF);
        y += 14;
        graphics.text(font, "Type: " + technique.getType()
                + " | Cooldown: " + (technique.getCooldownTicks() / 20) + "s", left, y, 0xFFAAAAAA);
        y += 14;
        graphics.text(font, "Range: " + technique.getMinRangeBlocks() + "-"
                + technique.getMaxRangeBlocks() + " blocks", left, y, 0xFFAAAAAA);
        y += 20;

        y = drawSection(graphics, "Description:", technique.getDescription(), left, y, maxWidth);
        y = drawSection(graphics, "When useful:", technique.getWhenUseful(), left, y + 6, maxWidth);
        y = drawSection(graphics, "When NOT useful:", technique.getWhenNotUseful(), left, y + 6, maxWidth);
        drawSection(graphics, "Counters:", technique.getTypicalCounters(), left, y + 6, maxWidth);
    }

    private int drawSection(GuiGraphicsExtractor graphics, String heading, String body,
                            int x, int y, int maxWidth) {
        graphics.text(font, heading, x, y, 0xFFFFFFFF);
        y += 12;
        for (String line : wrapText(body, maxWidth)) {
            graphics.text(font, line, x, y, 0xFFDDDDDD);
            y += 12;
        }
        return y;
    }

    private List<String> wrapText(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return lines;
        }

        StringBuilder current = new StringBuilder();
        for (String word : text.split("\\s+")) {
            String candidate = current.length() == 0 ? word : current + " " + word;
            if (current.length() > 0 && font.width(candidate) > maxWidth) {
                lines.add(current.toString());
                current = new StringBuilder(word);
            } else {
                current.setLength(0);
                current.append(candidate);
            }
        }
        if (current.length() > 0) {
            lines.add(current.toString());
        }
        return lines;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
