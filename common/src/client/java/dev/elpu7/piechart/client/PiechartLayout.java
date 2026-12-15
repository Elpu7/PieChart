package dev.elpu7.piechart.client;

/** The viewport and vanilla profiler background, in unscaled GUI units. */
record PiechartLayout(int screenWidth, int screenHeight, int width, int height) {
    // Existing configs measure offsets from the old 260 x 170 content anchor.
    private static final int ANCHOR_WIDTH = 260;
    private static final int ANCHOR_HEIGHT = 170;
    private static final int RIGHT_MARGIN = 10;

    record Placement(double scale, double x, double y) {
    }

    double maxScale() {
        return Math.min(PiechartConfig.MAX_SCALE,
            Math.min((double) screenWidth / width, (double) screenHeight / height));
    }

    private double originX(double scale) {
        return screenWidth - ANCHOR_WIDTH - RIGHT_MARGIN - (width - ANCHOR_WIDTH) * scale / 2;
    }

    private double originY(double scale) {
        return screenHeight - ANCHOR_HEIGHT - (height - ANCHOR_HEIGHT) * scale;
    }

    private Placement constrain(double scale, double x, double y) {
        return new Placement(scale,
            Math.clamp(x, 0.0, Math.max(0.0, screenWidth - width * scale)),
            Math.clamp(y, 0.0, Math.max(0.0, screenHeight - height * scale)));
    }

    Placement placement(PiechartConfig config) {
        double scale = Math.min(config.getScale(), maxScale());
        return constrain(scale, originX(scale) + config.getOffsetX(), originY(scale) + config.getOffsetY());
    }

    void move(PiechartConfig config, double dx, double dy) {
        Placement before = placement(config);
        position(config, before.scale(), before.x() + dx, before.y() + dy);
    }

    void zoom(PiechartConfig config, double requested, double anchorX, double anchorY) {
        Placement before = placement(config);
        double scale = Math.min(maxScale(), Math.max(PiechartConfig.MIN_SCALE, requested));
        if (scale == before.scale()) {
            return;
        }
        double ratio = scale / before.scale();
        config.setScale(scale);
        position(config, scale, anchorX - (anchorX - before.x()) * ratio,
            anchorY - (anchorY - before.y()) * ratio);
    }

    private void position(PiechartConfig config, double scale, double x, double y) {
        Placement bounded = constrain(scale, x, y);
        config.setOffsetX(bounded.x() - originX(scale));
        config.setOffsetY(bounded.y() - originY(scale));
    }
}
