package dev.elpu7.piechart.mixin.client;

import dev.elpu7.piechart.client.PiechartEditScreen;
import dev.elpu7.piechart.client.PiechartRenderer;
import dev.elpu7.piechart.client.PiechartState;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class InGameHudMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void piechart$renderPieChartOnly(
        DeltaTracker deltaTracker,
        boolean renderHud,
        boolean renderScreen,
        CallbackInfo ci
    ) {
        if (renderHud && !(minecraft.gui.screen() instanceof PiechartEditScreen)
            && PiechartState.useCustomChart(minecraft.debugEntries.isOverlayVisible(), false)) {
            PiechartRenderer.renderConfiguredPieChart(minecraft);
        }
    }
}
