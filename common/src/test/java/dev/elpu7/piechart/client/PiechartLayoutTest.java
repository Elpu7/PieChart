package dev.elpu7.piechart.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class PiechartLayoutTest {
    private static final double EPSILON = 0.000001;

    @Test
    void fullBackgroundFitsAtEveryCornerEvenWithLongProfilerResults() {
        for (int rows : new int[]{1, 7, 15, 50}) {
            for (int width : new int[]{320, 640, 1920, 3840}) {
                int height = Math.max(240, width * 9 / 16);
                var layout = new PiechartLayout(width, height, 270, 139 + 9 * rows);
                for (double scale : new double[]{0.35, 1.0, 2.0}) {
                    var config = new PiechartConfig();
                    config.setScale(scale);
                    for (int dx : new int[]{-10000, 10000}) {
                        for (int dy : new int[]{-10000, 10000}) {
                            layout.move(config, dx, dy);
                            var position = layout.placement(config);
                            assertTrue(position.scale() <= scale);
                            assertEquals(dx < 0 ? 0 : width - layout.width() * position.scale(), position.x(), EPSILON);
                            assertEquals(dy < 0 ? 0 : height - layout.height() * position.scale(), position.y(), EPSILON);
                            assertEquals(scale, config.getScale());
                        }
                    }
                }
            }
        }
    }

    @Test
    void smallerViewportsDoNotRewritePreferences() {
        var config = new PiechartConfig();
        config.setOffsetX(-1500);
        config.setOffsetY(-850);
        config.setScale(2);
        var large = new PiechartLayout(1920, 1080, 270, 202);
        var before = large.placement(config);
        var small = new PiechartLayout(640, 360, 270, 202).placement(config);
        assertEquals(360.0 / 202, small.scale(), EPSILON);
        assertEquals(0, small.y(), EPSILON);
        assertEquals(before, large.placement(config));
        assertEquals(-1500, config.getOffsetX());
        assertEquals(-850, config.getOffsetY());
        assertEquals(2, config.getScale());
    }

    @Test
    void zoomKeepsThePointUnderThePointerAndRespectsLimits() {
        var layout = new PiechartLayout(1280, 800, 270, 202);
        var config = new PiechartConfig();
        layout.move(config, -420, -320);
        var before = layout.placement(config);
        double x = before.x() + 70;
        double y = before.y() + 55;
        layout.zoom(config, 4, x, y);
        var after = layout.placement(config);
        assertEquals(2, after.scale());
        assertEquals(x, after.x() + 70 * after.scale(), EPSILON);
        assertEquals(y, after.y() + 55 * after.scale(), EPSILON);
        layout.zoom(config, 0, x, y);
        assertEquals(PiechartConfig.MIN_SCALE, config.getScale());
    }

    @Test
    void defaultPositionMatchesVanillaAndInvalidOffsetsAreRejected() {
        var config = new PiechartConfig();
        config.setOffsetX(Double.NaN);
        config.setOffsetY(Double.POSITIVE_INFINITY);
        var position = new PiechartLayout(640, 360, 270, 202).placement(config);
        assertEquals(365, position.x());
        assertEquals(158, position.y());
    }
}
