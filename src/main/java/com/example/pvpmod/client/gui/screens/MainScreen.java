package com.example.pvpmod.client.gui.screens;

import com.example.pvpmod.technique.TechniqueRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class MainScreen extends Screen {

    private static final int CARD_WIDTH = 160;
    private static final int CARD_HEIGHT = 48;
    private static final int CARD_SPACING = 8;

    private final List<String> modes = new ArrayList<>();
    private final int columns = 3;

    public MainScreen() {
        super(Component.translatable("pvp_training.main.title"));
        modes.addAll(TechniqueRegistry.getModes());
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int startX = (width -
                (columns * (CARD_WIDTH + CARD_SPACING) - CARD_SPACING)) / 2;

        int startY = 60;

        for (int i = 0; i < modes.size(); i++) {

            int col = i % columns;
            int row = i / columns;

            int x = startX + col * (CARD_WIDTH + CARD_SPACING);
            int y = startY + row * (CARD_HEIGHT + CARD_SPACING);

            String mode = modes.get(i);

            int count = TechniqueRegistry
                    .getTechniquesByMode(mode).size();

            graphics.fill(
                    x, y,
                    x + CARD_WIDTH,
                    y + CARD_HEIGHT,
                    0x80000000
            );

            graphics.fill(
                    x + 1, y + 1,
                    x + CARD_WIDTH - 1,
                    y + CARD_HEIGHT - 1,
                    0x40000000
            );

            graphics.text(
                    font,
                    mode,
                    x + 8,
                    y + 6,
                    0xFFFFFFFF
            );

            graphics.text(
                    font,
                    count + " techniques",
                    x + 8,
                    y + 22,
                    0xFFAAAAAA
            );
        }
    }

    @Override
    public boolean mouseClicked(
            MouseButtonEvent event,
            boolean doubleClick
    ) {
        double mouseX = event.x();
        double mouseY = event.y();

        int startX = (width -
                (columns * (CARD_WIDTH + CARD_SPACING) - CARD_SPACING)) / 2;

        int startY = 60;

        for (int i = 0; i < modes.size(); i++) {

            int col = i % columns;
            int row = i / columns;

            int x = startX + col * (CARD_WIDTH + CARD_SPACING);
            int y = startY + row * (CARD_HEIGHT + CARD_SPACING);

            if (mouseX >= x && mouseX <= x + CARD_WIDTH
                    && mouseY >= y && mouseY <= y + CARD_HEIGHT) {

                String mode = modes.get(i);

                minecraft.gui.setScreen(new ModeScreen(mode));

                return true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
