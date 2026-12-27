package dev.cubism.client.mixin.render;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cubism.client.SeamClient;
import dev.cubism.client.render.FaceLightmaps;
import dev.cubism.cube.SeamLayout;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The light of the terrain says which face it is on, so that each face shows its own time of day.
 *
 * <p>A section draws only the blocks inside its wedge. The blocks outside it belong to another face, which draws them
 * itself. {@link RenderSectionRegionMixin} reads them for the faces and the light of the blocks beside them.
 */
@Mixin(SectionCompiler.class)
public abstract class SectionCompilerMixin {
	// NeoForge adds the overload with the additional renderers, and the one of vanilla calls it.
	@ModifyReturnValue(
		method = "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Ljava/util/List;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;",
		at = @At("RETURN")
	)
	private SectionCompiler.Results cubism$tagLight(SectionCompiler.Results results, @Local(argsOnly = true) SectionPos section) {
		results.renderedLayers.values().forEach(mesh -> FaceLightmaps.tagTerrain(mesh, section.origin()));
		return results;
	}

	@WrapOperation(
		method = "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Ljava/util/List;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;")
	)
	private BlockState cubism$skipOutsideWedge(RenderChunkRegion region, BlockPos pos, Operation<BlockState> original) {
		SeamLayout layout = SeamClient.layout;
		return layout != null && !layout.drawsBlock(pos.getX(), pos.getY(), pos.getZ()) ? Blocks.AIR.defaultBlockState() : original.call(region, pos);
	}
}
