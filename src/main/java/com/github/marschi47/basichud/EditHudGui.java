package com.github.marschi47.basichud;

import com.github.marschi47.basichud.elements.HudElement;
import com.github.marschi47.basichud.elements.HudElementRegistry;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.Gui;

import java.io.IOException;

public class EditHudGui extends GuiScreen {
    private HudElement draggingElement = null;
    private int dragOffsetActualX = 0;
    private int dragOffsetActualY = 0;

    // decoupled drag state
    private int tempX = 0;
    private int tempY = 0;

    private static final int GRID_SIZE = 4;

    @Override
    public void initGui() {
        super.initGui();
        this.draggingElement = null;
        this.buttonList.add(new GuiButton(0, this.width / 2 - 75, this.height / 2 - 10, 150, 20, "Open more Settings"));
    }

    @Override
    public void onGuiClosed() {
        this.draggingElement = null;
        super.onGuiClosed();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();

        for (HudElement element : HudElementRegistry.getElements()) {
            if (element.enabled) {
                int w = element.getWidth();
                int h = element.getHeight();
                int actualX, actualY;
                if (draggingElement == element) {
                    actualX = tempX;
                    actualY = tempY;
                } else {
                    actualX = element.resolveX(this.width);
                    actualY = element.resolveY(this.height);
                }
                drawBox(actualX, actualY, w, h, mouseX, mouseY);
                element.renderPreview(mc.fontRendererObj, actualX, actualY);
            }
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawBox(int x, int y, int w, int h, int mouseX, int mouseY) {
        if (mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h) {
            Gui.drawRect(x - 2, y - 2, x + w + 2, y + h + 2, 0x55FFFFFF);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);

        if (mc.currentScreen != this) {
            return;
        }

        if (mouseButton == 0) {
            for (GuiButton button : this.buttonList) {
                if (button.visible && mouseX >= button.xPosition && mouseY >= button.yPosition
                        && mouseX < button.xPosition + button.width && mouseY < button.yPosition + button.height) {
                    return;
                }
            }
            for (HudElement element : HudElementRegistry.getElements()) {
                if (element.enabled) {
                    int w = element.getWidth();
                    int h = element.getHeight();
                    int actualX = element.resolveX(this.width);
                    int actualY = element.resolveY(this.height);
                    if (isHovered(actualX, actualY, w, h, mouseX, mouseY)) {
                        draggingElement = element;
                        dragOffsetActualX = mouseX - actualX;
                        dragOffsetActualY = mouseY - actualY;
                        tempX = actualX;
                        tempY = actualY;
                        return;
                    }
                }
            }
        }
    }

    private boolean isHovered(int x, int y, int w, int h, int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (clickedMouseButton == 0 && draggingElement != null) {
            // Grid snapping: snap to GRID_SIZE pixel grid and clamp to screen bounds
            int rawX = mouseX - dragOffsetActualX;
            int rawY = mouseY - dragOffsetActualY;
            int snappedX = Math.round((float) rawX / GRID_SIZE) * GRID_SIZE;
            int snappedY = Math.round((float) rawY / GRID_SIZE) * GRID_SIZE;

            int maxX = Math.max(0, this.width - draggingElement.getWidth());
            int maxY = Math.max(0, this.height - draggingElement.getHeight());
            tempX = Math.max(0, Math.min(snappedX, maxX));
            tempY = Math.max(0, Math.min(snappedY, maxY));
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        if (state == 0 && draggingElement != null) {
            int w = draggingElement.getWidth();
            int h = draggingElement.getHeight();

            int maxX = Math.max(0, this.width - w);
            int maxY = Math.max(0, this.height - h);
            int clampedX = Math.max(0, Math.min(tempX, maxX));
            int clampedY = Math.max(0, Math.min(tempY, maxY));

            int centerX = clampedX + w / 2;
            int centerY = clampedY + h / 2;
            boolean anchorRight = centerX > this.width / 2;
            boolean anchorBottom = centerY > this.height / 2;

            int configX = Math.max(0, anchorRight ? (this.width - clampedX - w) : clampedX);
            int configY = Math.max(0, anchorBottom ? (this.height - clampedY - h) : clampedY);

            draggingElement.rightAlign = anchorRight;
            draggingElement.bottomAlign = anchorBottom;
            draggingElement.x = configX;
            draggingElement.y = configY;

            draggingElement.savePositionToConfig(MyModConfig.config);
            draggingElement = null;

            MyModConfig.config.save();
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) {
            mc.displayGuiScreen(new SettingsGui(this));
        }
    }
}