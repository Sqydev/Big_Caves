package net.sqyd.big_caves.mixin;

import com.qanoria.basal.cube.tile.BasalTiles;
import com.qanoria.basal.cube.tile.TileKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BasalTiles.class, remap = false)
public abstract class BasalTilesMixin {
    @Inject(method = "loadWindow", at = @At("HEAD"), cancellable = true, require = 1)
<<<<<<< HEAD
    private static void big_caves$widenDeepTileWindow(int sectionY, int viewDistance, CallbackInfoReturnable<int[]> cir) {
        int half = Math.max(Config.DEEP_VIEW_MARGIN_SECTIONS.get(), Math.max(viewDistance, 12) + 5);
=======
    private static void big_caves$clampDeepTileWindow(int sectionY, int viewDistance, CallbackInfoReturnable<int[]> cir) {
        int visibleHalf = Math.max(viewDistance, 12) + 5;
        int half = Math.min(Math.max(viewDistance, 12), visibleHalf);

>>>>>>> 8b8f7a1 (Custom skybox, opts, config, and all!)
        cir.setReturnValue(new int[] {
                TileKey.tileOfSection(sectionY - half) - 1,
                TileKey.tileOfSection(sectionY + half) + 1
        });
    }
}