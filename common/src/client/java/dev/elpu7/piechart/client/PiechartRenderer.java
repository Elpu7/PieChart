package dev.elpu7.piechart.client;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class PiechartRenderer {
    private PiechartRenderer() {
    }

    public static void renderConfiguredPieChart(Minecraft client) {
        renderConfiguredPieChart(client, null);
    }

    static boolean renderConfiguredPieChart(Minecraft client, Consumer<PiechartLayout> preview) {
        ChartGraphics graphics = new ChartGraphics(client, preview);
        client.getDebugOverlay().getProfilerPieChart().extractRenderState(
            graphics, graphics.guiWidth(), graphics.guiHeight());
        return graphics.positioned;
    }

    // Only the profiler draws into this extractor. Its first fill is the background,
    // already sized by vanilla for the current number of rows and wrapped title.
    private static final class ChartGraphics extends GuiGraphicsExtractor {
        private final Consumer<PiechartLayout> preview;
        private boolean positioned;

        ChartGraphics(Minecraft client, Consumer<PiechartLayout> preview) {
            super(client, client.gameRenderer.gameRenderState().guiRenderState, 0, 0);
            this.preview = preview;
        }

        @Override
        public void fill(int left, int top, int right, int bottom, int color) {
            if (!positioned) {
                positioned = true;
                var layout = new PiechartLayout(guiWidth(), guiHeight(), right - left, bottom - top);
                if (preview != null) {
                    preview.accept(layout);
                }
                var placement = layout.placement(PiechartConfigManager.getConfig());
                pose().translate((float) placement.x(), (float) placement.y());
                pose().scale((float) placement.scale(), (float) placement.scale());
                pose().translate(-left, -top);
            }
            super.fill(left, top, right, bottom, color);
        }
    }
}
