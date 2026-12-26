package com.example.pvpmod.client.gui.screens;

import com.example.pvpmod.technique.Technique;
import com.example.pvpmod.technique.TechniqueRegistry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Mode overview: lists categories and techniques, with search/filter.
 */
public class ModeScreen extends Screen {

    private final String mode;
    private final List<Technique> techniques;
    private int scrollOffset = 0;
    private static final int ROW_HEIGHT = 22;
    private static final int VISIBLE_ROWS = 12;

    public ModeScreen(String mode) {
        super(Component.literal(mode));
        this.mode = mode;
        this.techniques = TechniqueRegistry.getTechniquesByMode(mode);
    }

    @Override
    protected void init() {
        super.init();
        // Back button
        addRenderableWidget(new net.minecraft.client.gui.components.Button.Builder(
                Component.literal("← Back"),
                button -> minecraft.setScreen(new MainScreen()))
                .bounds(10, 10, 60, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        graphics.drawString(font, mode + " — " + techniques.size() + " techniques", 10, 35, 0xFFFFFF, true);

        int y = 55;
        int maxVisible = Math.min(VISIBLE_ROWS, techniques.size() - scrollOffset);
        for (int i = 0; i < maxVisible; i++) {
            int idx = scrollOffset + i;
            if (idx >= techniques.size()) break;
            Technique t = techniques.get(idx);
            int rowY = y + i * ROW_HEIGHT;

            // Background
            boolean hovered = mouseX >= 10 && mouseX <= width - 10 && mouseY >= rowY && mouseY <= rowY + ROW_HEIGHT - 2;
            int bg = hovered ? 0x60FFFFFF : 0x30000000;
            graphics.fill(10, rowY, width - 10, rowY + ROW_HEIGHT - 2, bg);

            // Name and type
            graphics.drawString(font, t.getName(), 14, rowY + 3, 0xFFFFFF, true);
            graphics.drawString(font, t.getType(), width - 90, rowY + 3, 0xAAAAAA, true);
        }

        // Scroll indicator
        if (techniques.size() > VISIBLE_ROWS) {
            int barH = height - 60;
            int barY = 55;
            int handleH = Math.max(20, barH * VISIBLE_ROWS / techniques.size());
            int handleY = barY + (barH - handleH) * scrollOffset / Math.max(1, techniques.size() - VISIBLE_ROWS);
            graphics.fill(width - 6, barY, width - 2, barY + barH, 0x40FFFFFF);
            graphics.fill(width - 6, handleY, width - 2, handleY + handleH, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int y = 55;
        int maxVisible = Math.min(VISIBLE_ROWS, techniques.size() - scrollOffset);
        for (int i = 0; i < maxVisible; i++) {
            int idx = scrollOffset + i;
            if (idx >= techniques.size()) break;
            int rowY = y + i * ROW_HEIGHT;
            if (mouseX >= 10 && mouseX <= width - 10 && mouseY >= rowY && mouseY <= rowY + ROW_HEIGHT - 2) {
                Technique t = techniques.get(idx);
                minecraft.setScreen(new TechniqueDetailScreen(t));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        scrollOffset = Math.max(0, Math.min(techniques.size() - VISIBLE_ROWS, scrollOffset - (int) delta));
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}