package dev.cubism.client.mixin.render;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cubism.client.SeamClient;
import dev.cubism.cube.SeamLayout;
import dev.cubism.seam.SeamInteraction;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/** A block across a seam is stored in another face region. Its outline and its cracks go where the block shows. */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
	@Unique
	private static int @Nullable [] cubism$motion(BlockPos pos, double cameraX, double cameraZ) {
		SeamLayout layout = SeamClient.layout;
		return layout == null ? null : SeamInteraction.regionMotion(layout, pos.getX() + 0.5, pos.getZ() + 0.5, cameraX, cameraZ);
	}

	/** Moves the pose to the corner of a block of another face, in the axes of that face. */
	@Unique
	private static void cubism$toBlock(PoseStack poseStack, int[] motion, BlockPos pos, double cameraX, double cameraY, double cameraZ) {
		Vec3 corner = SeamInteraction.move(motion, Vec3.atLowerCornerOf(pos));
		poseStack.translate(corner.x - cameraX, corner.y - cameraY, corner.z - cameraZ);
		poseStack.mulPose(SeamClient.motionRotation(motion));
	}

	@WrapOperation(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;renderHitOutline(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"))
	private void cubism$outlineAcrossSeam(
		LevelRenderer renderer, PoseStack poseStack, VertexConsumer lines, Entity entity, double cameraX, double cameraY, double cameraZ, BlockPos pos,
		BlockState state, Operation<Void> original
	) {
		int[] motion = cubism$motion(pos, cameraX, cameraZ);
		if (motion == null) {
			original.call(renderer, poseStack, lines, entity, cameraX, cameraY, cameraZ, pos, state);
			return;
		}
		poseStack.pushPose();
		cubism$toBlock(poseStack, motion, pos, cameraX, cameraY, cameraZ);
		original.call(renderer, poseStack, lines, entity, (double) pos.getX(), (double) pos.getY(), (double) pos.getZ(), pos, state);
		poseStack.popPose();
	}

	/** The squared distance up to which cracks show. Vanilla compares it with the distance to where the block is stored. */
	@ModifyExpressionValue(method = "renderLevel", at = @At(value = "CONSTANT", args = "doubleValue=1024.0"))
	private double cubism$crackDistanceAcrossSeam(double reach, @Local(argsOnly = true) Camera camera, @Local Long2ObjectMap.Entry<?> entry) {
		BlockPos pos = BlockPos.of(entry.getLongKey());
		Vec3 from = camera.getPosition();
		int[] motion = cubism$motion(pos, from.x, from.z);
		if (motion == null) {
			return reach;
		}
		return SeamInteraction.move(motion, Vec3.atLowerCornerOf(pos)).distanceToSqr(from) > reach ? -1.0 : Double.MAX_VALUE;
	}

	@WrapOperation(
		method = "renderLevel", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(DDD)V", ordinal = 0),
		slice = @Slice(from = @At(value = "CONSTANT", args = "doubleValue=1024.0"))
	)
	private void cubism$crackAcrossSeam(
		PoseStack poseStack, double x, double y, double z, Operation<Void> original, @Local(argsOnly = true) Camera camera,
		@Local Long2ObjectMap.Entry<?> entry
	) {
		BlockPos pos = BlockPos.of(entry.getLongKey());
		Vec3 from = camera.getPosition();
		int[] motion = cubism$motion(pos, from.x, from.z);
		if (motion == null) {
			original.call(poseStack, x, y, z);
		} else {
			cubism$toBlock(poseStack, motion, pos, from.x, from.y, from.z);
		}
	}
}
