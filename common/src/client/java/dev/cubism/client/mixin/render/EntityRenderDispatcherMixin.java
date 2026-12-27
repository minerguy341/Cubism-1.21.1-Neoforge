package dev.cubism.client.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cubism.client.SeamClient;
import dev.cubism.cube.SeamLayout;
import dev.cubism.seam.SeamInteraction;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
	// Name tags and shadows show only near the camera. An entity of another face region shows next to it, not where it is stored.
	@WrapOperation(method = "distanceToSqr(Lnet/minecraft/world/entity/Entity;)D", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;distanceToSqr(Lnet/minecraft/world/phys/Vec3;)D"))
	private double cubism$distanceAcrossSeam(Vec3 camera, Vec3 position, Operation<Double> original) {
		SeamLayout layout = SeamClient.layout;
		return original.call(camera, layout == null ? position : SeamInteraction.intoRegionOf(layout, position, camera.x, camera.z));
	}

	@WrapOperation(method = "distanceToSqr(DDD)D", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;distanceToSqr(DDD)D"))
	private double cubism$shadowDistanceAcrossSeam(Vec3 camera, double x, double y, double z, Operation<Double> original) {
		SeamLayout layout = SeamClient.layout;
		if (layout == null) {
			return original.call(camera, x, y, z);
		}
		Vec3 shown = SeamInteraction.intoRegionOf(layout, new Vec3(x, y, z), camera.x, camera.z);
		return original.call(camera, shown.x, shown.y, shown.z);
	}
}
