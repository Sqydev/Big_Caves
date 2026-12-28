package net.sqyd.big_caves.mixin;

import com.qanoria.basal.mixin.NoiseGeneratorSettingsAccessor;
import com.qanoria.basal.world.BasalDeepCaves;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.sqyd.big_caves.Config;
import net.sqyd.big_caves.worldgen.BigCavesDepthFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.HashMap;
import java.util.Map;

@Mixin(value = BasalDeepCaves.class, remap = false)
public class BasalDeepCavesMixin {
    @Unique
    private static final Set<NoiseGeneratorSettings> BIG_CAVES_NOISE_SETTINGS = Collections.newSetFromMap(new WeakHashMap<>());

    @Inject(method = "apply", at = @At("TAIL"), remap = false)
    private static void big_caves$renoise(NoiseGeneratorSettings settings, int minY, int height, CallbackInfo ci) {
        if(!BIG_CAVES_NOISE_SETTINGS.add(settings)) {
            return;
        }

        double scale = Config.FEATURE_SCALE.get();
        double stretchY = Config.PILLAR_STRETCH_Y.get();
        double pillarThreshold = Config.PILLAR_THRESHOLD.get();
        double pillarAmount = Config.PILLAR_AMOUNT.get();
        int startY = Config.BOOST_START_Y.get();

        NoiseRouter router = settings.noiseRouter();
        NoiseRouter rewritten = new NoiseRouter(
                router.barrierNoise(),
                router.fluidLevelFloodednessNoise(),
                router.fluidLevelSpreadNoise(),
                router.lavaNoise(),
                router.temperature(),
                router.vegetation(),
                router.continents(),
                router.erosion(),
                router.depth(),
                router.ridges(),
                router.initialDensityWithoutJaggedness(),
                big_caves$build(router.finalDensity(), scale, stretchY, pillarThreshold, pillarAmount, startY),
                router.veinToggle(),
                router.veinRidged(),
                router.veinGap()
        );

        ((NoiseGeneratorSettingsAccessor) (Object)settings).basal$setNoiseRouter(rewritten);
    }

    @Unique
    private static DensityFunction big_caves$build(DensityFunction original, double scale, double stretchY, double pillarThreshold, double pillarAmount, int startY) {
        Map<ResourceKey<NormalNoise.NoiseParameters>, Holder<NormalNoise.NoiseParameters>> noises = new HashMap<>();

        original.mapAll(new DensityFunction.Visitor() {
            @Override
            public DensityFunction apply(DensityFunction densityFunction) {
                return densityFunction;
            }

            @Override
            public DensityFunction.NoiseHolder visitNoise(DensityFunction.NoiseHolder holder) {
                holder.noiseData().unwrapKey().ifPresent(key -> noises.putIfAbsent(key, holder.noiseData()));
                return holder;
            }
        });

        Holder<NormalNoise.NoiseParameters> pillar = noises.get(Noises.PILLAR);
        if(pillar == null) {
            return original;
        }

        double yDiv = scale * stretchY;

        DensityFunction pillarNoise = DensityFunctions.noise(pillar, 25.0D / scale, 0.3D / yDiv);
        DensityFunction pillarMask = DensityFunctions.rangeChoice(pillarNoise, pillarThreshold, 1000000.0D, DensityFunctions.constant(1.0D), DensityFunctions.constant(0.0D));
        DensityFunction carved = DensityFunctions.rangeChoice(
                pillarMask,
                0.5D,
                Double.POSITIVE_INFINITY,
                DensityFunctions.constant(Math.max(1.0D, pillarAmount * 4.0D)),
                DensityFunctions.constant(-1.0D)
        );

        DensityFunction depth = new BigCavesDepthFunction(startY);
        return DensityFunctions.rangeChoice(depth, 0.5D, Double.POSITIVE_INFINITY, carved, original);
    }
}
