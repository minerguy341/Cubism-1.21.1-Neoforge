package dev.cubism.mixin.worldgen;

import net.minecraft.world.level.levelgen.NoiseSettings;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.google.common.base.Suppliers;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cubism.core.CoreCavern;
import dev.cubism.worldgen.FlatLayers;
import dev.cubism.cube.SeamLayout;
import dev.cubism.worldgen.CubeSettings;
import dev.cubism.worldgen.PlanetMap;
import dev.cubism.worldgen.SeamFluidPicker;
import dev.cubism.worldgen.structure.SeamFold;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.EnumSet;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Outside its wedge, a face region is first filled with the real cube terrain, so that surface rules, aquifers and
 * carvers near the wedge wall see the same neighbors as in the cube. After the carvers that space is cleared, because it
 * belongs to other faces.
 */
@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseBasedChunkGeneratorMixin implements CubeSettings.Holder {
	@Shadow
	@Final
	@Mutable
	public static MapCodec<NoiseBasedChunkGenerator> CODEC;

	@Shadow
	@Final
	@Mutable
	private Supplier<Aquifer.FluidPicker> globalFluidPicker;

	@Unique
	private @Nullable CubeSettings cubism$settings;

	@Unique
	private volatile @Nullable SeamLayout cubism$layout;

	/**
	 * The vanilla codec, with the cube settings as an optional field, so that they are saved in {@code level.dat}. The
	 * chunk generator registry takes the codec from this field after the class is initialized.
	 */
	@Inject(method = "<clinit>", at = @At("TAIL"))
	private static void cubism$codecWithSettings(CallbackInfo ci) {
		CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource),
			NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(NoiseBasedChunkGenerator::generatorSettings),
			CubeSettings.CODEC.optionalFieldOf("cubism").forGetter(g -> Optional.ofNullable(((CubeSettings.Holder) (Object) g).cubism$settings()))
		).apply(i, i.stable((biomes, settings, cube) -> {
			NoiseBasedChunkGenerator generator = new NoiseBasedChunkGenerator(biomes, settings);
			((CubeSettings.Holder) (Object) generator).cubism$setSettings(cube.orElse(null));
			return generator;
		})));
	}

	@Override
	public @Nullable CubeSettings cubism$settings() {
		return this.cubism$settings;
	}

	@Override
	public void cubism$setSettings(@Nullable CubeSettings settings) {
		this.cubism$settings = settings;
	}

	@Override
	public @Nullable SeamLayout cubism$layout() {
		return this.cubism$layout;
	}

	@Override
	public void cubism$setLayout(@Nullable SeamLayout layout) {
		this.cubism$layout = layout;
	}

	@Unique
	private @Nullable SeamLayout cubism$cube() {
		return SeamLayout.of((NoiseBasedChunkGenerator) (Object) this);
	}

	/**
	 * The vanilla sea is flat in each face frame. Next to an edge the rounded ground sinks under it, and the flat sea
	 * stops at the diagonal as a wall of water. In a seam world, the sea level of a column follows the rounded cube.
	 * <p>
	 * Vanilla floods everything under storage Y -54 with lava, but the cube has its whole crust over the bedrock, so
	 * that would be the whole deep. In the overworld the deep takes the water rule of the sea instead. Upstream puts a
	 * lava sea over the bedrock cube, which comes back with the core cavern.
	 */
	@Inject(method = "<init>", at = @At("TAIL"))
	private void cubism$roundedSea(CallbackInfo ci) {
		Supplier<Aquifer.FluidPicker> vanilla = this.globalFluidPicker;
		this.globalFluidPicker = Suppliers.memoize(() -> {
			Aquifer.FluidPicker picker = vanilla.get();
			NoiseBasedChunkGenerator generator = (NoiseBasedChunkGenerator) (Object) this;
			SeamLayout layout = SeamLayout.of(generator);
			if (layout == null) {
				return picker;
			}
			int seaLevel = generator.generatorSettings().value().seaLevel();
			int lavaBelow = Math.min(-54, seaLevel);
			Aquifer.FluidStatus lava = layout.nether ? picker.computeFluid(0, lavaBelow - 1, 0) : null;
			return new SeamFluidPicker(layout, lava, lavaBelow, seaLevel, generator.generatorSettings().value().defaultFluid());
		});
	}

	/**
	 * A structure is laid out on the flat plane of its face, and the plane past an edge is folded onto the neighbor
	 * face (see {@link SeamFold}). The ground of that part is the ground of the neighbor face at the folded column.
	 * The planet map asks for the columns of the face itself.
	 */
	@WrapMethod(method = "iterateNoiseColumn")
	private OptionalInt cubism$foldedColumn(
		LevelHeightAccessor heights, RandomState randomState, int x, int z, @Nullable MutableObject<NoiseColumn> column,
		@Nullable Predicate<BlockState> tester, Operation<OptionalInt> original
	) {
		SeamLayout layout = this.cubism$cube();
		SeamFold.Fold fold = layout == null || PlanetMap.SAMPLING.get() ? null : layout.foldOfColumn(x, z);
		return fold == null ? original.call(heights, randomState, x, z, column, tester)
			: original.call(heights, randomState, fold.x(x, z), fold.z(x, z), column, tester);
	}

	/**
	 * Heights for spawn and structures come from this column of the terrain density, before the space outside the wedge
	 * is cleared. Past an edge that space holds the next face, which stands as a wall up to the top of the cube. The
	 * column reads air there, as the generated chunk does.
	 */
	@WrapOperation(
		method = "iterateNoiseColumn",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/NoiseChunk;getInterpolatedState()Lnet/minecraft/world/level/block/state/BlockState;")
	)
	private @Nullable BlockState cubism$airOutsideWedge(NoiseChunk chunk, Operation<BlockState> original) {
		BlockState state = original.call(chunk);
		SeamLayout layout = this.cubism$cube();
		if (layout == null) {
			return state;
		}
		boolean air = !layout.insideWedge(chunk.blockX(), chunk.blockY(), chunk.blockZ())
			|| layout.flat() != null && layout.depthAt(chunk.blockX(), chunk.blockY(), chunk.blockZ()) <= 0.0;
		return air ? Blocks.AIR.defaultBlockState() : state;
	}

	/** Space and the chunks past every face region have no terrain: they are the void biome. */
	@Inject(method = "createBiomes", at = @At("HEAD"), cancellable = true)
	private void cubism$voidInEmptyChunks(
		RandomState randomState, Blender blender, StructureManager structureManager, ChunkAccess chunk,
		CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir
	) {
		SeamLayout layout = this.cubism$cube();
		if (layout != null && layout.emptyChunk(chunk.getPos())) {
			var nothing = structureManager.registryAccess()
				.registryOrThrow(net.minecraft.core.registries.Registries.BIOME).getHolderOrThrow(Biomes.THE_VOID);
			chunk.fillBiomesFromNoise((x, y, z, sampler) -> nothing, randomState.sampler());
			cir.setReturnValue(CompletableFuture.completedFuture(chunk));
		}
	}

	/** The same range as the noise chunk, which the terrain loop indexes into. */
	@ModifyExpressionValue(
		method = "fillFromNoise",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/NoiseSettings;clampToHeightAccessor(Lnet/minecraft/world/level/LevelHeightAccessor;)Lnet/minecraft/world/level/levelgen/NoiseSettings;")
	)
	private NoiseSettings cubism$fillFromWedgeFloor(NoiseSettings column, @Local(argsOnly = true) ChunkAccess chunk) {
		SeamLayout layout = this.cubism$cube();
		return layout == null ? column : layout.fromGenerationFloor(column, chunk.getPos());
	}

	@Inject(method = "fillFromNoise", at = @At("HEAD"), cancellable = true)
	private void cubism$noTerrainInEmptyChunks(
		Blender blender, RandomState randomState, StructureManager structureManager, ChunkAccess chunk,
		CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir
	) {
		SeamLayout layout = this.cubism$cube();
		if (layout != null && layout.emptyChunk(chunk.getPos())) {
			cir.setReturnValue(CompletableFuture.completedFuture(chunk));
		}
	}

	@Inject(
		method = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V",
		at = @At("HEAD"), cancellable = true
	)
	private void cubism$noSurfaceInEmptyChunks(
		WorldGenRegion region, StructureManager structureManager, RandomState randomState, ChunkAccess chunk, CallbackInfo ci
	) {
		SeamLayout layout = this.cubism$cube();
		// A flat cube skips the surface rules: the terrain step sets every block.
		if (layout != null && (layout.emptyChunk(chunk.getPos()) || layout.flat() != null)) {
			ci.cancel();
		}
	}

	@ModifyReturnValue(method = "fillFromNoise", at = @At("RETURN"))
	private CompletableFuture<ChunkAccess> cubism$layFlat(CompletableFuture<ChunkAccess> future) {
		SeamLayout layout = this.cubism$cube();
		if (layout == null || layout.flat() == null) {
			return future;
		}
		return future.thenApply(chunk -> {
			cubism$fillFlat(chunk, layout, layout.flat());
			cubism$clear(chunk, layout);
			return chunk;
		});
	}

	/** Sets every block of a flat cube by its depth, which also removes the water that the aquifer put above the ground. */
	@Unique
	private static void cubism$fillFlat(ChunkAccess chunk, SeamLayout layout, FlatLayers flat) {
		int minX = chunk.getPos().getMinBlockX();
		int minZ = chunk.getPos().getMinBlockZ();
		for (int x = 0; x < 16; x++) {
			for (int z = 0; z < 16; z++) {
				if (!layout.inRegion(minX + x, minZ + z)) {
					continue;
				}
				for (int y = chunk.getMinBuildHeight(); y < chunk.getMaxBuildHeight(); y++) {
					BlockState state = flat.at(layout.depthAt(minX + x, y, minZ + z), layout.deepslateDepth, layout.coreDepth - CoreCavern.BEDROCK_TOP);
					LevelChunkSection section = chunk.getSection(chunk.getSectionIndex(y));
					if (section.getBlockState(x, y & 15, z) != state) {
						section.setBlockState(x, y & 15, z, state, false);
					}
				}
			}
		}
		cubism$primeHeightmaps(chunk);
	}

	@Unique
	private static void cubism$primeHeightmaps(ChunkAccess chunk) {
		EnumSet<Heightmap.Types> types = EnumSet.noneOf(Heightmap.Types.class);
		for (var entry : chunk.getHeightmaps()) {
			types.add(entry.getKey());
			chunk.setHeightmap(entry.getKey(), new long[entry.getValue().getRawData().length]);
		}
		Heightmap.primeHeightmaps(chunk, types);
	}

	@Inject(method = "spawnOriginalMobs", at = @At("HEAD"), cancellable = true)
	private void cubism$noMobsInEmptyChunks(WorldGenRegion region, CallbackInfo ci) {
		SeamLayout layout = this.cubism$cube();
		if (layout != null && layout.emptyChunk(region.getCenter())) {
			ci.cancel();
		}
	}

	@Inject(method = "applyCarvers", at = @At("HEAD"), cancellable = true)
	private void cubism$noCarversInEmptyChunks(
		WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomeManager, StructureManager structureManager,
		ChunkAccess chunk, GenerationStep.Carving step, CallbackInfo ci
	) {
		SeamLayout layout = this.cubism$cube();
		if (layout != null && (layout.emptyChunk(chunk.getPos()) || layout.flat() != null)) {
			ci.cancel();
		}
	}

	/** The carvers are the last step of the terrain. */
	@Inject(method = "applyCarvers", at = @At("TAIL"))
	private void cubism$clearOutsideWedge(
		WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomeManager, StructureManager structureManager,
		ChunkAccess chunk, GenerationStep.Carving step, CallbackInfo ci
	) {
		SeamLayout layout = this.cubism$cube();
		if (layout != null) {
			cubism$clear(chunk, layout);
		}
	}

	/**
	 * The lowest storage Y of a column inside its wedge, or the top of the chunk. The wedge widens upward, so a column
	 * is outside up to some height and inside above it. That height is about the distance from the face middle, and the
	 * wedge test settles the ties of the diagonal.
	 */
	@Unique
	private static int cubism$wedgeBottom(ChunkAccess chunk, SeamLayout layout, int x, int z) {
		int top = chunk.getMaxBuildHeight() - 1;
		if (!layout.inRegion(x, z)) {
			return top + 1;
		}
		int across = Math.max(Math.abs(x - layout.offsetX(layout.faceIndexAt(x))), Math.abs(z));
		int y = Math.clamp(layout.centerY + across, chunk.getMinBuildHeight(), top + 1);
		while (y > chunk.getMinBuildHeight() && layout.insideWedge(x, y - 1, z)) {
			y--;
		}
		while (y <= top && !layout.insideWedge(x, y, z)) {
			y++;
		}
		return y;
	}

	@Unique
	private static void cubism$clear(ChunkAccess chunk, SeamLayout layout) {
		BlockState air = Blocks.AIR.defaultBlockState();
		int minX = chunk.getPos().getMinBlockX();
		int minZ = chunk.getPos().getMinBlockZ();
		boolean changed = false;
		for (int x = 0; x < 16; x++) {
			for (int z = 0; z < 16; z++) {
				int bottom = cubism$wedgeBottom(chunk, layout, minX + x, minZ + z);
				for (int y = chunk.getMinBuildHeight(); y < bottom; y++) {
					LevelChunkSection section = chunk.getSection(chunk.getSectionIndex(y));
					if (section.hasOnlyAir()) {
						y |= 15;
						continue;
					}
					if (!section.getBlockState(x, y & 15, z).isAir()) {
						section.setBlockState(x, y & 15, z, air, false);
						changed = true;
					}
				}
			}
		}
		if (changed) {
			cubism$primeHeightmaps(chunk);
		}
	}
}
