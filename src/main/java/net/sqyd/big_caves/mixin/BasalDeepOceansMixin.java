package net.sqyd.big_caves.mixin;

import com.qanoria.basal.world.BasalDeepOceans;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.sqyd.big_caves.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BasalDeepOceans.class, remap = false)
public class BasalDeepOceansMixin {
    @Inject(method = "wrapFluidPicker", at = @At("HEAD"), cancellable = true, require = 1)
    private static void big_caves$noDeepFluids(Aquifer.FluidPicker vanilla, NoiseGeneratorSettings settings, CallbackInfoReturnable<Aquifer.FluidPicker> cir) {
        if(!Config.DISABLE_LAKES.get()) {
            return;
        }

        cir.setReturnValue((x, y, z) -> new Aquifer.FluidStatus(Integer.MIN_VALUE, Blocks.AIR.defaultBlockState()));
    }

    @Inject(method = "lavaSeaLevel", at = @At("HEAD"), cancellable = true, require = 1)
    private static void big_caves$noDeepLavaSea(CallbackInfoReturnable<Integer> cir) {
        if(!Config.DISABLE_LAKES.get()) {
            return;
        }

        cir.setReturnValue(Integer.MIN_VALUE);
    }
}
