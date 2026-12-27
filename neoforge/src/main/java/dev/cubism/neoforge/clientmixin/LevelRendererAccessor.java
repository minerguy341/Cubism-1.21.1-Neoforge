package dev.cubism.neoforge.clientmixin;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.server.level.BlockDestructionProgress;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.SortedSet;

@Mixin(LevelRenderer.class)
public interface LevelRendererAccessor {
	@Accessor("viewArea")
	@Nullable ViewArea cubism$viewArea();

	@Accessor("destructionProgress")
	Long2ObjectMap<SortedSet<BlockDestructionProgress>> cubism$destructionProgress();
}
