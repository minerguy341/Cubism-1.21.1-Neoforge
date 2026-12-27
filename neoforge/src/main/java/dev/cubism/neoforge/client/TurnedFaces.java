package dev.cubism.neoforge.client;

import org.joml.Quaternionf;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LevelRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import dev.cubism.CubismMod;
import dev.cubism.client.SeamClient;
import dev.cubism.client.render.FaceLightmaps;
import dev.cubism.neoforge.clientmixin.LevelRendererAccessor;
import dev.cubism.neoforge.clientmixin.ViewAreaInvoker;
import dev.cubism.cube.SeamLayout;
import dev.cubism.seam.SeamInteraction;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Draws the chunks of the other faces than the one the camera is on: the faces next to it, turned down the sides of the
 * cube, the opposite face near the core, and every face from space. The sections are vanilla render sections outside the
 * view area, built by the vanilla compiler.
 */
@EventBusSubscriber(modid = CubismMod.MOD_ID, value = Dist.CLIENT)
public final class TurnedFaces {
	/** Time that building sections may take in one frame, in nanoseconds. At least one is built. */
	private static final long BUILD_BUDGET = 4_000_000L;

	/**
	 * This close to a diagonal the sections of the face of the camera are built here too. At a crossing the view area of
	 * vanilla starts over on the new face, and the old face becomes a neighbor. Both then show from here at once.
	 */
	private static final double CROSSING_REACH = 40.0;

	/** A changed section this close to the camera is built again before the sections that were never built. */
	private static final double AT_ONCE = 32.0;

	/** Translucent sections that may sort again in one frame, as in vanilla. */
	private static final int SORTS = 15;

	private static final Long2ObjectMap<SectionRenderDispatcher.RenderSection> SECTIONS = new Long2ObjectOpenHashMap<>();
	private static final LongSet DIRTY = new LongOpenHashSet();
	private static ClientLevel level;
	private static SeamLayout layout;
	private static SectionRenderDispatcher dispatcher;
	private static @Nullable ViewArea viewArea;
	/** The region of the camera: a face, {@link SeamLayout#SPACE}, or -1 where nothing is turned. */
	private static int home = -1;
	/** The sections of each face that this frame draws, the nearest first. */
	@SuppressWarnings("unchecked")
	private static final List<SectionRenderDispatcher.RenderSection>[] VISIBLE = new List[SeamLayout.FACES.length];
	private static Vec3 lastSort = Vec3.ZERO;
	public static int drawn;
	private static int drawnBodies;
	private static int built;
	private static long buildTime;

	static {
		for (int face = 0; face < VISIBLE.length; face++) {
			VISIBLE[face] = new ArrayList<>();
		}
	}

	private TurnedFaces() {
	}

	/** For the scripted client run. */
	public static String describe() {
		var faces = new java.util.TreeMap<String, Integer>();
		if (level != null && layout != null) {
			for (LevelChunk chunk : ((SeamChunks) level.getChunkSource()).cubism$chunks()) {
				int face = SeamInteraction.regionFace(layout, chunk.getPos().getMiddleBlockX(), chunk.getPos().getMiddleBlockZ());
				faces.merge(face < 0 || face >= SeamLayout.FACES.length ? "other" : SeamLayout.FACES[face].getName(), 1, Integer::sum);
			}
		}
		return "home " + home + " chunks " + faces + " sections " + SECTIONS.size() + " dirty " + DIRTY.size() + " drawn " + drawn + " bodies " + drawnBodies
			+ " built " + built + " in " + buildTime / 1_000_000L + " ms";
	}

	public static void setDirty(int x, int y, int z) {
		long key = SectionPos.asLong(x, y, z);
		if (SECTIONS.containsKey(key)) {
			DIRTY.add(key);
		}
	}

	private static void clear() {
		SECTIONS.values().forEach(SectionRenderDispatcher.RenderSection::releaseBuffers);
		SECTIONS.clear();
		DIRTY.clear();
		for (var visible : VISIBLE) {
			visible.clear();
		}
		home = -1;
	}

	/** Finds the sections to draw: those with blocks, in the loaded chunks of the faces around the camera. */
	@SubscribeEvent
	public static void onTick(ClientTickEvent.Post event) {
		Minecraft minecraft = Minecraft.getInstance();
		SectionRenderDispatcher now = minecraft.level == null ? null : minecraft.levelRenderer.getSectionRenderDispatcher();
		// Vanilla makes a new view area where every section must be built again, as after a reload of the resources.
		ViewArea area = ((LevelRendererAccessor) minecraft.levelRenderer).cubism$viewArea();
		if (minecraft.level != level || now != dispatcher || area != viewArea) {
			clear();
			viewArea = area;
			level = minecraft.level;
			dispatcher = now;
		}
		layout = level == null || now == null ? null : SeamLayout.of(level);
		if (layout == null) {
			return;
		}
		Vec3 camera = minecraft.gameRenderer.getMainCamera().getPosition();
		home = SeamInteraction.regionFace(layout, camera.x, camera.z);
		boolean crossing = home >= 0 && nearEdge(camera);
		LongSet wanted = new LongOpenHashSet();
		if (home >= 0) {
			for (LevelChunk chunk : ((SeamChunks) level.getChunkSource()).cubism$chunks()) {
				ChunkPos pos = chunk.getPos();
				int other = SeamInteraction.regionFace(layout, pos.getMiddleBlockX(), pos.getMiddleBlockZ());
				if (other < 0 || other >= SeamLayout.FACES.length || !(other == home ? crossing : inView(camera, other))) {
					continue;
				}
				for (int i = 0; i < chunk.getSections().length; i++) {
					if (!chunk.getSections()[i].hasOnlyAir()) {
						int y = level.getSectionYFromSectionIndex(i);
						long key = SectionPos.asLong(pos.x, y, pos.z);
						wanted.add(key);
						if (!SECTIONS.containsKey(key)) {
							// Index -1 keeps the section out of the occlusion graph of the view area.
							SECTIONS.put(key, dispatcher.new RenderSection(-1, pos.x << 4, y << 4, pos.z << 4));
							DIRTY.add(key);
						}
					}
				}
			}
		}
		var iterator = SECTIONS.long2ObjectEntrySet().iterator();
		while (iterator.hasNext()) {
			var entry = iterator.next();
			if (!wanted.contains(entry.getLongKey())) {
				entry.getValue().releaseBuffers();
				DIRTY.remove(entry.getLongKey());
				iterator.remove();
			}
		}
	}

	private static boolean nearEdge(Vec3 camera) {
		double up = camera.y - layout.centerY;
		// Space is over the top of a face, and it is a crossing too.
		return up - Math.max(Math.abs(camera.x - layout.offsetX(home)), Math.abs(camera.z)) < CROSSING_REACH
			|| layout.hasSpace() && up > layout.stratosphereTop() - CROSSING_REACH;
	}

	/** The opposite face is within the render distance only near the core. In space every face can be. */
	private static boolean inView(Vec3 camera, int face) {
		return layout.motion(face, home)[4] != -1
			|| SeamClient.seesOpposite(layout, camera, Minecraft.getInstance().options.getEffectiveRenderDistance() * 16.0);
	}

	/** How far a section is from the camera as its face sees it, squared. */
	private static double distance(SectionRenderDispatcher.RenderSection section, Vec3 cameraInFace) {
		BlockPos origin = section.getOrigin();
		return cameraInFace.distanceToSqr(origin.getX() + 8, origin.getY() + 8, origin.getZ() + 8);
	}

	private static void build(Vec3 camera) {
		if (DIRTY.isEmpty()) {
			return;
		}
		record Waiting(double distance, long key) {
		}
		List<Waiting> order = new ArrayList<>();
		// The camera as each face sees it, or null for a face that the planet hides.
		Vec3[] inFace = new Vec3[SeamLayout.FACES.length];
		for (int face = 0; face < SeamLayout.FACES.length; face++) {
			inFace[face] = SeamClient.faceHidden(layout, camera, face) ? null : SeamInteraction.move(layout.motion(home, face), camera);
		}
		for (long key : DIRTY) {
			SectionRenderDispatcher.RenderSection section = SECTIONS.get(key);
			int face = faceOf(section);
			if (inFace[face] != null) {
				double distance = distance(section, inFace[face]);
				if (distance > AT_ONCE * AT_ONCE && section.getCompiled() != SectionRenderDispatcher.CompiledSection.UNCOMPILED) {
					// While chunks load, each one marks the sections around it again. What shows already waits for what does not.
					distance += 1.0E9;
				}
				// The face of the camera shows from the view area for now, so its sections wait for those of the neighbors.
				order.add(new Waiting(face == home ? distance + 1.0E12 : distance, key));
			}
		}
		order.sort(Comparator.comparingDouble(Waiting::distance));
		RenderRegionCache cache = new RenderRegionCache();
		long start = System.nanoTime();
		for (Waiting next : order) {
			DIRTY.remove(next.key);
			SECTIONS.get(next.key).compileSync(cache);
			built++;
			if (System.nanoTime() - start > BUILD_BUDGET) {
				break;
			}
		}
		buildTime += System.nanoTime() - start;
		// A section takes its new mesh at the upload. Sorted again before that, it put the order of its old quads on the new
		// mesh, and quads were missing from its water.
		dispatcher.uploadAllPendingUploads();
	}

	private static int faceOf(SectionRenderDispatcher.RenderSection section) {
		return layout.faceIndexAt(section.getOrigin().getX() + 8);
	}

	/** Lists the sections of each face that show in this frame. */
	private static void collect(Vec3 camera, Frustum frustum) {
		for (var visible : VISIBLE) {
			visible.clear();
		}
		boolean[] shows = new boolean[VISIBLE.length];
		for (int face = 0; face < shows.length; face++) {
			shows[face] = inView(camera, face) && !SeamClient.faceHidden(layout, camera, face);
		}
		for (var section : SECTIONS.values()) {
			int face = faceOf(section);
			if (!shows[face] || section.getCompiled().hasNoRenderableLayers() || face == home && shownByVanilla(section.getOrigin())) {
				continue;
			}
			int[] m = layout.motion(face, home);
			Vec3 corner = Vec3.atLowerCornerOf(section.getOrigin());
			if (frustum.isVisible(new AABB(SeamInteraction.move(m, corner), SeamInteraction.move(m, corner.add(16, 16, 16))))) {
				VISIBLE[face].add(section);
			}
		}
		for (int face = 0; face < VISIBLE.length; face++) {
			Vec3 there = SeamInteraction.move(layout.motion(home, face), camera);
			VISIBLE[face].sort(Comparator.comparingDouble(section -> distance(section, there)));
		}
	}

	@SubscribeEvent
	public static void onStage(RenderLevelStageEvent event) {
		var stage = event.getStage();
		if (stage == RenderLevelStageEvent.Stage.AFTER_ENTITIES && home >= 0 && layout != null && Minecraft.getInstance().level == level) {
			drawBodies(event);
			return;
		}
		RenderType type;
		if (stage == RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS) {
			type = RenderType.solid();
		} else if (stage == RenderLevelStageEvent.Stage.AFTER_CUTOUT_MIPPED_BLOCKS_BLOCKS) {
			type = RenderType.cutoutMipped();
		} else if (stage == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) {
			type = RenderType.cutout();
		} else if (stage == RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS) {
			type = RenderType.tripwire();
		} else {
			return;
		}
		if (home < 0 || layout == null || Minecraft.getInstance().level != level) {
			return;
		}
		Vec3 camera = event.getCamera().getPosition();
		if (type == RenderType.solid()) {
			// A crossing between two ticks: the frame would draw the faces around the face the camera left.
			home = SeamInteraction.regionFace(layout, camera.x, camera.z);
			if (home < 0) {
				return;
			}
			drawn = 0;
			drawnBodies = 0;
			build(camera);
			collect(camera, event.getFrustum());
		}
		for (int face = 0; face < VISIBLE.length; face++) {
			draw(event.getModelViewMatrix(), event.getProjectionMatrix(), type, camera, face);
		}
	}

	/** The water, ice and glass of the other faces, before those of the camera face. */
	public static void drawTranslucent(Matrix4f modelView, Matrix4f projection) {
		if (home < 0 || layout == null || Minecraft.getInstance().level != level) {
			return;
		}
		Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
		List<Integer> faces = new ArrayList<>();
		double[] distance = new double[VISIBLE.length];
		for (int face = 0; face < VISIBLE.length; face++) {
			if (!VISIBLE[face].isEmpty()) {
				faces.add(face);
				Vec3 there = SeamInteraction.move(layout.motion(home, face), camera);
				distance[face] = there.distanceToSqr(layout.offsetX(face), layout.centerY + layout.radius, 0.0);
			}
		}
		faces.sort(Comparator.comparingDouble(face -> distance[face]));
		sortAgain(camera, faces);
		// Water writes depth, so the water of a nearer face drawn first hides the water of a farther face.
		for (int i = faces.size() - 1; i >= 0; i--) {
			draw(modelView, projection, RenderType.translucent(), camera, faces.get(i));
		}
	}

	/** Vanilla sorts the sections of its view area again as the camera moves. The other faces follow its rule here. */
	private static void sortAgain(Vec3 camera, List<Integer> faces) {
		if (camera.distanceToSqr(lastSort) <= 1.0) {
			return;
		}
		boolean otherSection = !SectionPos.of(camera).equals(SectionPos.of(lastSort));
		lastSort = camera;
		int left = SORTS;
		for (int face : faces) {
			SectionPos there = SectionPos.of(SeamInteraction.move(layout.motion(home, face), camera));
			for (var section : VISIBLE[face]) {
				if (left > 0 && (otherSection || section.isAxisAlignedWith(there.x(), there.y(), there.z()))
					&& section.resortTransparency(RenderType.translucent(), dispatcher)) {
					left--;
				}
			}
		}
	}

	/** The entities and block entities of the other faces, each drawn about the place where it shows. */
	private static void drawBodies(RenderLevelStageEvent event) {
		Minecraft minecraft = Minecraft.getInstance();
		float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
		Vec3 camera = event.getCamera().getPosition();
		PoseStack pose = event.getPoseStack();
		var buffers = minecraft.renderBuffers().bufferSource();
		var entities = minecraft.getEntityRenderDispatcher();
		Quaternionf orientation = entities.cameraOrientation();
		for (Entity entity : level.entitiesForRendering()) {
			int[] m = turn(entity.getX(), entity.getZ());
			if (m == null) {
				continue;
			}
			Vec3 moved = SeamInteraction.move(m, entity.getPosition(partial));
			if (!event.getFrustum().isVisible(new AABB(moved, moved).inflate(4.0))) {
				continue;
			}
			pose.pushPose();
			pose.translate(moved.x - camera.x, moved.y - camera.y, moved.z - camera.z);
			Quaternionf rotation = SeamClient.motionRotation(m);
			pose.mulPose(rotation);
			// Name tags and sprites turn to face the camera inside the moved pose, so they get the camera turned back.
			entities.overrideCameraOrientation(rotation.conjugate(new Quaternionf()).mul(orientation));
			entities.render(entity, 0.0, 0.0, 0.0, Mth.lerp(partial, entity.yRotO, entity.getYRot()), partial, pose, buffers,
				entities.getPackedLightCoords(entity, partial));
			pose.popPose();
			drawnBodies++;
		}
		entities.overrideCameraOrientation(orientation);
		for (LevelChunk chunk : ((SeamChunks) level.getChunkSource()).cubism$chunks()) {
			if (chunk.getBlockEntities().isEmpty()) {
				continue;
			}
			int[] m = turn(chunk.getPos().getMiddleBlockX(), chunk.getPos().getMiddleBlockZ());
			if (m == null) {
				continue;
			}
			for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
				drawBlockEntity(event, m, blockEntity, partial, pose, buffers);
			}
		}
		buffers.endBatch();
	}

	private static <T extends BlockEntity> void drawBlockEntity(RenderLevelStageEvent event, int[] m, T blockEntity, float partial,
			PoseStack pose, MultiBufferSource buffers) {
		var renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(blockEntity);
		BlockPos pos = blockEntity.getBlockPos();
		Vec3 corner = SeamInteraction.move(m, Vec3.atLowerCornerOf(pos));
		if (renderer == null || !blockEntity.getType().isValid(blockEntity.getBlockState())
			|| !event.getFrustum().isVisible(new AABB(corner, corner).inflate(2.0))) {
			return;
		}
		Vec3 camera = event.getCamera().getPosition();
		pose.pushPose();
		pose.translate(corner.x - camera.x, corner.y - camera.y, corner.z - camera.z);
		pose.mulPose(SeamClient.motionRotation(m));
		renderer.render(blockEntity, partial, pose, cracked(pos, pose, buffers), FaceLightmaps.tag(LevelRenderer.getLightColor(level, pos), pos), OverlayTexture.NO_OVERLAY);
		pose.popPose();
		drawnBodies++;
	}

	/** The buffers with the cracks of a block that breaks drawn over it, as vanilla draws them over its block entities. */
	private static MultiBufferSource cracked(BlockPos pos, PoseStack pose, MultiBufferSource buffers) {
		Minecraft minecraft = Minecraft.getInstance();
		var progress = ((LevelRendererAccessor) minecraft.levelRenderer).cubism$destructionProgress().get(pos.asLong());
		if (progress == null || progress.isEmpty() || progress.last().getProgress() < 0) {
			return buffers;
		}
		VertexConsumer cracks = new SheetedDecalTextureGenerator(
			minecraft.renderBuffers().crumblingBufferSource().getBuffer(ModelBakery.DESTROY_TYPES.get(progress.last().getProgress())), pose.last(), 1.0F);
		return type -> type.affectsCrumbling() ? VertexMultiConsumer.create(cracks, buffers.getBuffer(type)) : buffers.getBuffer(type);
	}

	/** The motion from the region at a storage position into the region of the camera, or null if nothing there is turned. */
	private static int @Nullable [] turn(double x, double z) {
		int region = SeamInteraction.regionFace(layout, x, z);
		Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
		return region < 0 || SeamClient.faceHidden(layout, camera, region) ? null : SeamClient.motionToCamera(x, z);
	}

	/** Whether the view area of vanilla has built the section at a position of the camera face. */
	private static boolean shownByVanilla(BlockPos origin) {
		if (viewArea == null) {
			return false;
		}
		var section = ((ViewAreaInvoker) viewArea).cubism$sectionAt(origin);
		// A section past the view area shows nowhere in vanilla, and it should not show here only near an edge.
		return section == null || !section.getOrigin().equals(origin)
			|| section.getCompiled() != SectionRenderDispatcher.CompiledSection.UNCOMPILED;
	}

	private static void draw(Matrix4f frame, Matrix4f projection, RenderType type, Vec3 camera, int face) {
		if (VISIBLE[face].isEmpty()) {
			return;
		}
		int[] m = layout.motion(face, home);
		Matrix4f rotation = new Matrix4f(
			m[0], m[3], m[6], 0,
			m[1], m[4], m[7], 0,
			m[2], m[5], m[8], 0,
			0, 0, 0, 1
		);
		Matrix4f modelView = new Matrix4f(frame).mul(rotation);
		// Vanilla fog is a cylinder in the axes of the section, which lies on its side on a turned face. A sphere does not.
		FogShape shape = RenderSystem.getShaderFogShape();
		RenderSystem.setShaderFogShape(FogShape.SPHERE);
		type.setupRenderState();
		ShaderInstance shader = RenderSystem.getShader();
		shader.setDefaultUniforms(VertexFormat.Mode.QUADS, modelView, projection, Minecraft.getInstance().getWindow());
		shader.apply();
		Uniform offset = shader.CHUNK_OFFSET;
		List<SectionRenderDispatcher.RenderSection> sections = type == RenderType.translucent() ? VISIBLE[face].reversed() : VISIBLE[face];
		for (var section : sections) {
			if (section.getCompiled().isEmpty(type)) {
				continue;
			}
			Vec3 moved = SeamInteraction.move(m, Vec3.atLowerCornerOf(section.getOrigin()));
			// The shader adds the offset before the model view matrix, so the offset is turned back into section axes.
			Vec3 rel = moved.subtract(camera);
			offset.set(
				(float) (m[0] * rel.x + m[3] * rel.y + m[6] * rel.z),
				(float) (m[1] * rel.x + m[4] * rel.y + m[7] * rel.z),
				(float) (m[2] * rel.x + m[5] * rel.y + m[8] * rel.z)
			);
			offset.upload();
			VertexBuffer buffer = section.getBuffer(type);
			buffer.bind();
			buffer.draw();
			drawn++;
		}
		offset.set(0.0F, 0.0F, 0.0F);
		shader.clear();
		VertexBuffer.unbind();
		type.clearRenderState();
		RenderSystem.setShaderFogShape(shape);
	}
}
