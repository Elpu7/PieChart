package dev.elpu7.piechart.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.elpu7.elib.client.gui.DoubleSliderWidget;
import dev.elpu7.elib.client.ElibConfigNotifications;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class PiechartEditScreen extends Screen {
    private static final int BUTTON_WIDTH = 150;
    private static final int BUTTON_GAP = 8;
    private static final int HEADER_HEIGHT = 33;
    private static final int FOOTER_HEIGHT = 33;
    private static final int PANEL_X = 18;
    private static final int PANEL_PADDING = 12;
    private static final int PANEL_VERTICAL_MARGIN = 6;
    private static final int PANEL_WIDTH = BUTTON_WIDTH + PANEL_PADDING * 2;
    private static final int PREVIEW_SIDE_PADDING = 30;
    private static final int PREVIEW_HEADER_HEIGHT = 22;
    private static final int SLIDER_Y = 63;
    private static final int BORDER_COLOR = 0x77FFFFFF;

    private final Screen parent;
    private final PiechartConfig config;
    private DoubleSliderWidget scaleSlider;

    private PiechartLayout layout;
    private boolean dirty;
    private boolean draggingChart;
    private double dragLastX;
    private double dragLastY;

    public PiechartEditScreen(Screen parent) {
        super(Component.translatable("screen.piechart.edit_mode"));
        this.parent = parent;
        this.config = PiechartConfigManager.getConfig();
    }

    @Override
    protected void init() {
        // Until the first profiling sample, use the usual seven-row preview.
        layout = new PiechartLayout(width, height, 270, 202);
        draggingChart = false;
        int footerX = footerLeftX();

        scaleSlider = addRenderableWidget(new DoubleSliderWidget(
            PANEL_X + PANEL_PADDING,
            sliderY(),
            BUTTON_WIDTH,
            20,
            PiechartConfig.MIN_SCALE,
            PiechartConfig.MAX_SCALE,
            0.01D,
            layout.placement(config).scale(),
            value -> Component.translatable("screen.piechart.scale_slider", formatScale(value)),
            null,
            this::scaleAroundChartCenter
        ));
        int buttonY = footerButtonY();

        addRenderableWidget(Button.builder(Component.translatable("screen.piechart.reset"), button -> {
            config.reset();
            dirty = true;
            scaleSlider.syncFromValue(layout.placement(config).scale());
            ElibConfigNotifications.reset();
        }).bounds(footerX, buttonY, BUTTON_WIDTH, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("screen.piechart.done"), button -> onClose())
            .bounds(footerX + BUTTON_WIDTH + BUTTON_GAP, buttonY, BUTTON_WIDTH, 20)
            .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        boolean rendered = PiechartRenderer.renderConfiguredPieChart(minecraft, measured -> {
            if (!layout.equals(measured)) {
                layout = measured;
                scaleSlider.syncFromValue(layout.placement(config).scale());
            }
            renderPreviewSurface(graphics);
        });
        if (!rendered) {
            renderPreviewSurface(graphics);
        }
        renderPreviewHeader(graphics);
        renderControlsText(graphics);
        super.extractRenderState(graphics);
    }

    private void renderControlsText(GuiGraphicsExtractor graphics) {
        int x = PANEL_X + PANEL_PADDING;
        Component instructions = Component.translatable("screen.piechart.instructions");
        int instructionsY = sliderY() + 32;
        int readoutY = instructionsY + this.font.split(instructions, BUTTON_WIDTH).size() * 9 + 12;
        int panelTop = HEADER_HEIGHT + PANEL_VERTICAL_MARGIN;
        int panelBottom = this.height - FOOTER_HEIGHT - PANEL_VERTICAL_MARGIN;

        graphics.fill(PANEL_X, panelTop, PANEL_X + PANEL_WIDTH, panelBottom, 0x88000000);
        graphics.outline(PANEL_X, panelTop, PANEL_WIDTH, panelBottom - panelTop, BORDER_COLOR);
        graphics.centeredText(this.font, this.title, this.width / 2, 10, 0xFFFFFFFF);
        graphics.textWithWordWrap(this.font, instructions, x, instructionsY, BUTTON_WIDTH, 0xFFE0E0E0);

        graphics.text(this.font, Component.translatable("screen.piechart.offset_x",
            (int)Math.round(config.getOffsetX())), x, readoutY, 0xFFFFFFFF);
        graphics.text(this.font, Component.translatable("screen.piechart.offset_y",
            (int)Math.round(config.getOffsetY())), x, readoutY + 16, 0xFFFFFFFF);
    }

    private void renderPreviewSurface(GuiGraphicsExtractor graphics) {
        PreviewBounds bounds = previewBounds();
        int x = bounds.x();
        int y = bounds.y();
        int width = bounds.right() - x;
        int height = bounds.bottom() - y;

        graphics.fill(x, y, x + width, y + height, 0x88000000);

        int centerX = x + width / 2;
        int centerY = y + height / 2;
        graphics.verticalLine(centerX, y + PREVIEW_HEADER_HEIGHT + 14,
            y + height - 14, 0x44FFFFFF);
        graphics.horizontalLine(x + 14, x + width - 14, centerY, 0x44FFFFFF);
    }

    private void renderPreviewHeader(GuiGraphicsExtractor graphics) {
        PreviewBounds bounds = previewBounds();
        graphics.outline(bounds.x(), bounds.y(),
            bounds.right() - bounds.x(), bounds.bottom() - bounds.y(),
            draggingChart ? 0xFFFFFFFF : BORDER_COLOR);
        var placement = layout.placement(config);
        int headerY = bounds.y();
        if (placement.y() - headerY < PREVIEW_HEADER_HEIGHT) {
            // Move the label below the chart at the top edge. A full-height chart has no spare row.
            headerY = bounds.bottom() - PREVIEW_HEADER_HEIGHT;
            if (headerY < placement.y() + layout.height() * placement.scale()) {
                return;
            }
        }
        graphics.text(font, Component.translatable("screen.piechart.preview"),
            bounds.x() + 10, headerY + 7, 0xFFFFFFFF);
    }

    private int footerLeftX() {
        return (this.width - BUTTON_WIDTH * 2 - BUTTON_GAP) / 2;
    }

    private int sliderY() {
        return Math.min(SLIDER_Y, Math.max(38, this.height - 160));
    }

    private int footerButtonY() {
        return this.height - (FOOTER_HEIGHT + 20) / 2;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }

        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT
            && isInsidePreviewSurface(event.x(), event.y())) {
            draggingChart = true;
            dragLastX = event.x();
            dragLastY = event.y();
            return true;
        }

        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (draggingChart) {
            layout.move(config, event.x() - dragLastX, event.y() - dragLastY);
            dirty = true;
            dragLastX = event.x();
            dragLastY = event.y();
            return true;
        }

        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingChart = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (isInsidePreviewSurface(mouseX, mouseY) && verticalAmount != 0.0D) {
            double newScale = Math.round((layout.placement(config).scale() + verticalAmount * 0.05D) * 100.0D) / 100.0D;
            scaleAround(newScale, mouseX, mouseY);
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    private boolean isInsidePreviewSurface(double mouseX, double mouseY) {
        PreviewBounds bounds = previewBounds();
        return mouseX >= bounds.x() && mouseX < bounds.right()
            && mouseY >= bounds.y() && mouseY < bounds.bottom();
    }

    private PreviewBounds previewBounds() {
        var placement = layout.placement(config);
        int right = (int) Math.ceil(placement.x() + layout.width() * placement.scale());
        int bottom = (int) Math.ceil(placement.y() + layout.height() * placement.scale());
        return new PreviewBounds(
            Math.max(0, (int) placement.x() - PREVIEW_SIDE_PADDING),
            Math.max(0, (int) placement.y() - PREVIEW_HEADER_HEIGHT - PREVIEW_SIDE_PADDING),
            Math.min(width, right + PREVIEW_SIDE_PADDING),
            Math.min(height, bottom + PREVIEW_SIDE_PADDING)
        );
    }

    private void scaleAroundChartCenter(double scale) {
        var placement = layout.placement(config);
        scaleAround(scale, placement.x() + layout.width() * placement.scale() / 2,
            placement.y() + layout.height() * placement.scale() / 2);
    }

    private void scaleAround(double requestedScale, double anchorX, double anchorY) {
        double previous = config.getScale();
        layout.zoom(config, requestedScale, anchorX, anchorY);
        dirty |= config.getScale() != previous;
        scaleSlider.syncFromValue(layout.placement(config).scale());
    }

    private record PreviewBounds(int x, int y, int right, int bottom) {
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreenAndShow(parent);
    }

    @Override
    public void removed() {
        if (dirty && !PiechartConfigManager.save()) {
            Minecraft client = Minecraft.getInstance();
            if (client.player != null) {
                client.player.sendOverlayMessage(Component.translatable("message.piechart.config_save_failed"));
            }
        }
        super.removed();
    }

    private static String formatScale(double scale) {
        return String.format(Locale.ROOT, "%.2fx", scale);
    }
}
