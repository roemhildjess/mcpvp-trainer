package com.example.pvpmod.client.gui.screens;

import com.example.pvpmod.technique.Technique;
import com.example.pvpmod.technique.TechniqueRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Mode overview listing the techniques belonging to the selected mode. */
public class ModeScreen extends Screen {
    private static final int ROW_HEIGHT = 22;
    private static final int VISIBLE_ROWS = 12;

    private final String mode;
    private final List<Technique> techniques;
    private int scrollOffset;

    public ModeScreen(String mode) {
        super(Component.literal(mode));
        this.mode = mode;
        this.techniques = TechniqueRegistry.getTechniquesByMode(mode);
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new Button.Builder(
                Component.literal("← Back"),
                button -> minecraft.gui.setScreen(new MainScreen()))
                .bounds(10, 10, 60, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.text(font, mode + " — " + techniques.size() + " techniques", 10, 35, 0xFFFFFFFF);

        int visible = Math.min(VISIBLE_ROWS, Math.max(0, techniques.size() - scrollOffset));
        for (int i = 0; i < visible; i++) {
            Technique technique = techniques.get(scrollOffset + i);
            int rowY = 55 + i * ROW_HEIGHT;
            boolean hovered = mouseX >= 10 && mouseX <= width - 10
                    && mouseY >= rowY && mouseY <= rowY + ROW_HEIGHT - 2;
            graphics.fill(10, rowY, width - 10, rowY + ROW_HEIGHT - 2,
                    hovered ? 0x60000000 : 0x30000000);
            graphics.text(font, technique.getName(), 14, rowY + 3, 0xFFFFFFFF);
            graphics.text(font, technique.getType(), width - 90, rowY + 3, 0xFFAAAAAA);
        }

        if (techniques.size() > VISIBLE_ROWS) {
            int barHeight = Math.max(1, height - 60);
            int handleHeight = Math.max(20, barHeight * VISIBLE_ROWS / techniques.size());
            int maxScroll = Math.max(1, techniques.size() - VISIBLE_ROWS);
            int handleY = 55 + (barHeight - handleHeight) * scrollOffset / maxScroll;
            graphics.fill(width - 6, 55, width - 2, 55 + barHeight, 0x40000000);
            graphics.fill(width - 6, handleY, width - 2, handleY + handleHeight, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int visible = Math.min(VISIBLE_ROWS, Math.max(0, techniques.size() - scrollOffset));

        for (int i = 0; i < visible; i++) {
            int rowY = 55 + i * ROW_HEIGHT;
            if (mouseX >= 10 && mouseX <= width - 10
                    && mouseY >= rowY && mouseY <= rowY + ROW_HEIGHT - 2) {
                minecraft.gui.setScreen(new TechniqueDetailScreen(techniques.get(scrollOffset + i)));
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int maxScroll = Math.max(0, techniques.size() - VISIBLE_ROWS);
        scrollOffset = Math.max(0, Math.min(maxScroll,
                scrollOffset - (int) Math.signum(verticalAmount)));
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
