package dev.cubism.client.mixin.render;

import dev.cubism.client.SeamClient;
import dev.cubism.seam.SeamStates;
import dev.cubism.cube.SeamLayout;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A section next to a seam meshes against the blocks of the neighbor face. Outside its wedge, a face region holds
 * only cleared air and leftover feature blocks, so blocks and light there are read from the owner face instead.
 * Without this, the wedge staircase shows stone side faces lit by the dark cleared air. The blocks turn into the frame
 * of this face by {@link SeamStates}.
 */
@Mixin(RenderChunkRegion.class)
public abstract class RenderSectionRegionMixin implements BlockAndTintGetter {
	@Shadow @Final protected Level level;

	@Inject(method = "getBlockState", at = @At("HEAD"), cancellable = true)
	private void cubism$readBlockAcrossSeam(BlockPos pos, CallbackInfoReturnable<BlockState> cir) {
		BlockState state = this.cubism$across(pos);
		if (state != null) {
			cir.setReturnValue(state);
		}
	}

	@Inject(method = "getFluidState", at = @At("HEAD"), cancellable = true)
	private void cubism$readFluidAcrossSeam(BlockPos pos, CallbackInfoReturnable<FluidState> cir) {
		BlockState state = this.cubism$across(pos);
		if (state != null) {
			cir.setReturnValue(state.getFluidState());
		}
	}

	/** The block across the seam, or null when the position is inside its wedge or in no region. */
	@Unique
	private @Nullable BlockState cubism$across(BlockPos pos) {
		// Read once: a disconnect clears the layout while the workers still build sections.
		SeamLayout layout = SeamClient.layout;
		BlockPos owner = cubism$ownerPos(layout, pos);
		return owner == null ? null : SeamStates.meshStateAcross(layout, this.level, owner, pos.getX(), pos.getY(), pos.getZ());
	}

	@Override
	public int getBrightness(LightLayer layer, BlockPos pos) {
		BlockPos owner = cubism$ownerPos(SeamClient.layout, pos);
		return this.getLightEngine().getLayerListener(layer).getLightValue(owner != null ? owner : pos);
	}

	@Override
	public int getRawBrightness(BlockPos pos, int darkening) {
		BlockPos owner = cubism$ownerPos(SeamClient.layout, pos);
		return this.getLightEngine().getRawBrightness(owner != null ? owner : pos, darkening);
	}

	/** The position of the real block, or null when the position is inside its wedge or in no region. */
	@Unique
	private static @Nullable BlockPos cubism$ownerPos(@Nullable SeamLayout layout, BlockPos pos) {
		if (layout == null || layout.insideWedge(pos.getX(), pos.getY(), pos.getZ())) {
			return null;
		}
		int[] owner = new int[3];
		return layout.ownerStorage(pos.getX(), pos.getY(), pos.getZ(), owner) ? new BlockPos(owner[0], owner[1], owner[2]) : null;
	}
}
