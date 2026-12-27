package net.sqyd.big_caves.mixin;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Aquifer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.level.levelgen.Aquifer$NoiseBasedAquifer")
public class NoiseBasedAquiferMixin {
    @Inject(method = "computeFluid", at = @At("HEAD"), cancellable = true, require = 1)
    private void big_caves$noAquiferFluid(int x, int y, int z, CallbackInfoReturnable<Aquifer.FluidStatus> cir) {
        cir.setReturnValue(new Aquifer.FluidStatus(Integer.MIN_VALUE, Blocks.AIR.defaultBlockState()));
    }
}
