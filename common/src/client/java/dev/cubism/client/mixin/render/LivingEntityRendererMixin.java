package dev.cubism.client.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.cubism.client.CubeFlight;
import dev.cubism.client.SeamClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Near an edge the model of the local player stands in its view frame (see {@code AvatarRendererMixin}), and the mount
 * under it stood upright in the face frame, so the rider leaned off a level horse. The mount turns into the same frame
 * about its feet, and {@link CubeFlight#seatShift} moves the rider and the camera with the saddle.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
	@WrapOperation(
		method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;setupRotations(Lnet/minecraft/world/entity/LivingEntity;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V")
	)
	private void cubism$turnMount(
		LivingEntityRenderer<?, ?> renderer, LivingEntity entity, PoseStack poseStack, float bob, float bodyRot, float partialTicks, float scale,
		Operation<Void> original
	) {
		LocalPlayer player = Minecraft.getInstance().player;
		// The screen of a horse draws it upright.
		Quaternionf frame = SeamClient.drawsLevel && player != null && player.getVehicle() == entity ? CubeFlight.viewFrame(player, partialTicks) : null;
		if (frame != null && !CubeFlight.isIdentity(frame)) {
			poseStack.mulPose(frame);
			// The yaw of the body is taken in the frame, so that the mount faces the way its rider faces.
			bodyRot = CubeFlight.anglesIn(frame, bodyRot, 0.0F)[0];
		}
		original.call(renderer, entity, poseStack, bob, bodyRot, partialTicks, scale);
	}
}
