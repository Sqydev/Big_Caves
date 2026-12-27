package net.sqyd.big_caves.mixin;

import com.qanoria.basal.mixin.NoiseGeneratorSettingsAccessor;
import com.qanoria.basal.world.BasalDeepCaves;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.sqyd.big_caves.Config;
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
        double openness = Config.OPENNESS.get();
        double pillarThreshold = Config.PILLAR_THRESHOLD.get();
        double pillarAmount = Config.PILLAR_AMOUNT.get();
        int startY = Config.BOOST_START_Y.get();
        int fullY = Config.BOOST_FULL_Y.get();
        if(fullY >= startY) {
            fullY = startY - 64;
        }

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
                big_caves$build(router.finalDensity(), scale, stretchY, openness, pillarThreshold, pillarAmount, startY, fullY),
                router.veinToggle(),
                router.veinRidged(),
                router.veinGap()
        );

        ((NoiseGeneratorSettingsAccessor) (Object)settings).basal$setNoiseRouter(rewritten);
    }

    @Unique
    private static DensityFunction big_caves$build(DensityFunction original, double scale, double stretchY, double openness, double pillarThreshold, double pillarAmount, int startY, int fullY) {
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

        Holder<NormalNoise.NoiseParameters> fallback = noises.values().stream().findFirst().orElse(null);
        Holder<NormalNoise.NoiseParameters> cheese = noises.getOrDefault(Noises.CAVE_CHEESE, fallback);
        Holder<NormalNoise.NoiseParameters> layer = noises.getOrDefault(Noises.CAVE_LAYER, fallback);
        Holder<NormalNoise.NoiseParameters> pillar = noises.getOrDefault(Noises.PILLAR, fallback);
        if(cheese == null || layer == null || pillar == null) {
            return original;
        }

        double yDiv = scale * stretchY;

        DensityFunction chamber = DensityFunctions.noise(cheese, 0.6666666666666666D / scale, 0.6666666666666666D / yDiv);
        DensityFunction detail = DensityFunctions.noise(layer, 8.0D / scale, 8.0D / yDiv);
        DensityFunction shape = DensityFunctions.add(chamber, DensityFunctions.mul(detail, DensityFunctions.constant(0.25D)));
        DensityFunction air = DensityFunctions.mul(DensityFunctions.add(shape, DensityFunctions.constant(openness)), DensityFunctions.constant(-1.0D));
        DensityFunction pillarNoise = DensityFunctions.noise(pillar, 25.0D / scale, 0.3D / yDiv);
        DensityFunction pillarMask = DensityFunctions.rangeChoice(pillarNoise, pillarThreshold, 1000000.0D, DensityFunctions.constant(1.0D), DensityFunctions.constant(0.0D));
        DensityFunction pillars = DensityFunctions.mul(pillarMask, DensityFunctions.constant(pillarAmount * 4.0D));
        DensityFunction carved = DensityFunctions.add(air, pillars);
        DensityFunction depth = DensityFunctions.yClampedGradient(startY, fullY, 0.0D, 1.0D);
        DensityFunction smooth = DensityFunctions.mul(
                DensityFunctions.mul(depth, depth),
                DensityFunctions.add(
                        DensityFunctions.constant(3.0D),
                        DensityFunctions.mul(depth, DensityFunctions.constant(-2.0D))
                )
        );

        DensityFunction transition = DensityFunctions.lerp(smooth, original, carved);
        DensityFunction above = DensityFunctions.rangeChoice(depth, Double.NEGATIVE_INFINITY, 1.0E-7D, original, transition);
        return DensityFunctions.rangeChoice(depth, 1.0D, Double.POSITIVE_INFINITY, carved, above);
    }
}