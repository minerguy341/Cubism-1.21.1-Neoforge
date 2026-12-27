package dev.cubism.neoforge.clientmixin;

import dev.cubism.client.SeamClient;
import dev.cubism.cube.SeamLayout;
import dev.cubism.neoforge.client.TurnedFaces;
import dev.cubism.seam.SectionsAcross;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
	@Shadow private @Nullable ViewArea viewArea;

	@Unique private boolean cubism$markingAcross;
	/**
	 * Light updates mark the same sections many times while chunks load, and the ranges depend only on the position of
	 * the section, so each section works them out once.
	 */
	@Unique private final Long2ObjectMap<int[][]> cubism$across = new Long2ObjectOpenHashMap<>();
	@Unique private @Nullable SeamLayout cubism$acrossOf;

	@Shadow
	private void setSectionDirty(int sectionX, int sectionY, int sectionZ, boolean reRenderOnMainThread) {
	}

	/**
	 * Block and light changes mark sections of the view area only. The turned faces hear of them here, and so do the
	 * sections across the seam, which are built against the blocks and the light of this one.
	 */
	@Inject(method = "setSectionDirty(IIIZ)V", at = @At("HEAD"), cancellable = true)
	private void cubism$dirtyTurned(int x, int y, int z, boolean onMainThread, CallbackInfo ci) {
		TurnedFaces.setDirty(x, y, z);
		SeamLayout layout = SeamClient.layout;
		if (layout == null) {
			return;
		}
		// The guard stops the marks from bouncing back across the seam.
		if (!this.cubism$markingAcross) {
			this.cubism$markingAcross = true;
			try {
				this.cubism$markAcross(layout, x, y, z, onMainThread);
			} finally {
				this.cubism$markingAcross = false;
			}
		}
		// The view area takes any position modulo its size, so each change on another face built a section of this one again.
		var section = this.viewArea == null ? null : ((ViewAreaInvoker) this.viewArea).cubism$sectionAt(SectionPos.of(x, y, z).origin());
		BlockPos origin = section == null ? null : section.getOrigin();
		if (origin == null || origin.getX() != x << 4 || origin.getY() != y << 4 || origin.getZ() != z << 4) {
			ci.cancel();
		}
	}

	@Unique
	private void cubism$markAcross(SeamLayout layout, int sectionX, int sectionY, int sectionZ, boolean onMainThread) {
		if (layout != this.cubism$acrossOf) {
			this.cubism$across.clear();
			this.cubism$acrossOf = layout;
		}
		for (int[] range : this.cubism$across.computeIfAbsent(SectionPos.asLong(sectionX, sectionY, sectionZ), key -> SectionsAcross.of(layout, sectionX, sectionY, sectionZ))) {
			if (range == null) {
				continue;
			}
			for (int x = range[0]; x <= range[3]; x++) {
				for (int y = range[1]; y <= range[4]; y++) {
					for (int z = range[2]; z <= range[5]; z++) {
						this.setSectionDirty(x, y, z, onMainThread);
					}
				}
			}
		}
	}

	/** The other faces draw their water before the camera face, which is nearest, so that its water does not hide theirs. */
	@Inject(method = "renderSectionLayer", at = @At("HEAD"))
	private void cubism$waterOfOtherFaces(RenderType type, double x, double y, double z, Matrix4f modelView, Matrix4f projection, CallbackInfo ci) {
		if (type == RenderType.translucent()) {
			TurnedFaces.drawTranslucent(modelView, projection);
		}
	}
}
