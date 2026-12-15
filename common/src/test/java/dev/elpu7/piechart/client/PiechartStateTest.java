package dev.elpu7.piechart.client;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class PiechartStateTest {
    @AfterEach
    void clearState() {
        PiechartState.hide();
    }

    @Test
    void openingEditorRequestsProfilingWithoutChangingToggle() {
        assertTrue(PiechartState.useCustomChart(false, true));
        assertTrue(PiechartState.useCustomChart(true, true));
        assertFalse(PiechartState.useCustomChart(false, false));
        assertFalse(PiechartState.isModKeyPieChartVisible());
    }

    @Test
    void debugOverlayOwnsTheChartUntilClosed() {
        PiechartState.toggleModKeyPieChart();
        assertTrue(PiechartState.useCustomChart(false, false));
        assertFalse(PiechartState.useCustomChart(true, false));
        assertTrue(PiechartState.useCustomChart(true, true));
        assertTrue(PiechartState.useCustomChart(false, false));
    }
}
