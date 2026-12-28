package net.sqyd.big_caves.worldgen;

import com.mojang.serialization.MapCodec;
import com.qanoria.basal.world.gen.BasalBandGen;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

public record BigCavesDepthFunction(int startY) implements DensityFunction.SimpleFunction {
    @Override
    public double compute(FunctionContext context) {
        int y = context.blockY();
        if(BasalBandGen.framedBand()) {
            Integer frameOffset = BasalBandGen.FRAME_OFFSET.get();
            if(frameOffset != null) {
                y += frameOffset;
            }
        }

        return y <= startY ? 1.0D : 0.0D;
    }

    @Override
    public double minValue() {
        return 0.0D;
    }

    @Override
    public double maxValue() {
        return 1.0D;
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return KeyDispatchDataCodec.of(MapCodec.unit(this));
    }
}
