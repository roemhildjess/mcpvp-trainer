package com.example.pvpmod.client.gui.screens;

import com.example.pvpmod.technique.TechniqueRegistry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Main entry screen. Shows mode cards; clicking one opens the ModeScreen.
 */
public class MainScreen extends Screen {

    private static final int CARD_WIDTH = 160;
    private static final int CARD_HEIGHT = 48;
    private static final int CARD_SPACING = 8;

    private final List<String> modes = new java.util.ArrayList<>();
    private final int columns = 3;

    public MainScreen() {
        super(Component.translatable("pvp_training.main.title"));
        modes.addAll(TechniqueRegistry.getModes());
    }

    @Override
    protected void init() {
        super.init();
        // Mode cards are rendered as buttons in the render pass
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        int startX = (width - (columns * (CARD_WIDTH + CARD_SPACING) - CARD_SPACING)) / 2;
        int startY = 60;

        for (int i = 0; i < modes.size(); i++) {
            int col = i % columns;
            int row = i / columns;
            int x = startX + col * (CARD_WIDTH + CARD_SPACING);
            int y = startY + row * (CARD_HEIGHT + CARD_SPACING);

            String mode = modes.get(i);
            int count = TechniqueRegistry.getTechniquesByMode(mode).size();

            // Card background
            graphics.fill(x, y, x + CARD_WIDTH, y + CARD_HEIGHT, 0x80000000);
            graphics.fill(x + 1, y + 1, x + CARD_WIDTH - 1, y + CARD_HEIGHT - 1, 0x40000000);

            // Mode name
            graphics.drawString(font, mode, x + 8, y + 6, 0xFFFFFF, true);
            // Technique count
            graphics.drawString(font, count + " techniques", x + 8, y + 22, 0xAAAAAA, true);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int startX = (width - (columns * (CARD_WIDTH + CARD_SPACING) - CARD_SPACING)) / 2;
        int startY = 60;

        for (int i = 0; i < modes.size(); i++) {
            int col = i % columns;
            int row = i / columns;
            int x = startX + col * (CARD_WIDTH + CARD_SPACING);
            int y = startY + row * (CARD_HEIGHT + CARD_SPACING);

            if (mouseX >= x && mouseX <= x + CARD_WIDTH && mouseY >= y && mouseY <= y + CARD_HEIGHT) {
                String mode = modes.get(i);
                // Open mode screen
                minecraft.setScreen(new ModeScreen(mode));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}