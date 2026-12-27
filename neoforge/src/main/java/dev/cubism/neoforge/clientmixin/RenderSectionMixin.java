package dev.cubism.neoforge.clientmixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cubism.client.SeamClient;
import dev.cubism.cube.SeamLayout;
import dev.cubism.seam.SeamInteraction;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Translucent quads sort by the distance to the camera. A section of another face sorts for the camera as that face sees
 * it: from the camera in storage its ice and water drew in the wrong order. Workers sort too.
 */
@Mixin(SectionRenderDispatcher.RenderSection.class)
public abstract class RenderSectionMixin {
	@Shadow @Final BlockPos.MutableBlockPos origin;

	@WrapOperation(method = "createVertexSorting", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/SectionRenderDispatcher;getCameraPosition()Lnet/minecraft/world/phys/Vec3;"))
	private Vec3 cubism$sortInFace(SectionRenderDispatcher dispatcher, Operation<Vec3> original) {
		Vec3 camera = original.call(dispatcher);
		SeamLayout layout = SeamClient.layout;
		return layout == null ? camera : SeamInteraction.intoRegionOf(layout, camera, this.origin.getX() + 8, this.origin.getZ() + 8);
	}
}
