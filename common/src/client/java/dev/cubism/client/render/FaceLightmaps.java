package dev.cubism.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.cubism.client.CubeFlight;
import dev.cubism.client.SeamClient;
import dev.cubism.cube.SeamLayout;
import dev.cubism.time.CubeTime;
import dev.cubism.time.CubeTimeLevel;
import java.nio.ByteBuffer;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;

/**
 * A lightmap for each face of the cube, by the local time of the middle of the face: the terrain of a face that has
 * night is dark also while the camera stands in the day of the next one. All of them are in one texture, which takes
 * the place of the lightmap of vanilla. A vertex says in the free bits of its light which rows it reads, see
 * light.glsl, and the light of the camera is in the first rows, for everything that says nothing.
 */
public final class FaceLightmaps {
	private static final int FACES = SeamLayout.FACES.length;
	private static final int SIZE = 16;
	/** Over this many blocks before a diagonal the light of a face blends toward the one across it, as the local time does. */
	private static final double WIDTH = CubeTime.EDGE_BLEND;
	/** The weight of the face across an edge, from 0 to a half, in the 5 bits that light.glsl reads. */
	private static final int WEIGHT_STEPS = 31;
	/** Near an edge an entity this close to the camera takes the light of the camera, which is blended as the terrain is. */
	private static final double CAMERA_REACH = 48.0;
	private static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath("cubism", "face_light_map");
	private static @Nullable DynamicTexture stacked;
	private static boolean ready;

	private FaceLightmaps() {}

	/**
	 * Draws the lightmaps of all faces and then the one of the camera. {@code draw} fills {@code pixels} at the time of
	 * day that the level holds. Returns false off the cube, where only the lightmap of vanilla is drawn.
	 */
	public static boolean update(@Nullable ClientLevel level, NativeImage pixels, Runnable draw) {
		SeamLayout layout = level == null ? null : SeamLayout.of(level);
		CubeTime.State time = level == null ? null : ((CubeTimeLevel) level).cubism$cubeTime();
		ready = false;
		if (layout == null || time == null) {
			return false;
		}
		DynamicTexture texture = stacked;
		if (texture == null) {
			texture = new DynamicTexture(SIZE, SIZE * slot(FACES, 0), false);
			stacked = texture;
			Minecraft.getInstance().getTextureManager().register(LOCATION, texture);
		}
		NativeImage rows = texture.getPixels();
		long clock = CubeTime.clockTicks(level);
		for (int face = 0; face < FACES; face++) {
			// The middle of the top of the face: the surface there has the local time of the face.
			int offset = CubeTime.offsetTicks(layout, clock, layout.offsetX(face) + 0.5, layout.centerY + layout.radius, 0.5);
			time.sampleAt(clock + offset, () -> {
				draw.run();
				return null;
			});
			copy(pixels, rows, slot(face, 0));
			for (int other = 0; other < FACES; other++) {
				for (int side = 0; side < 4; side++) {
					if (neighbor(layout, other, side) == face) {
						copy(pixels, rows, slot(other, side + 1));
					}
				}
			}
		}
		draw.run();
		if (!blendCamera(layout, rows)) {
			copy(pixels, rows, 0);
		}
		texture.upload();
		ready = true;
		return true;
	}

	/**
	 * Fills the rows of the camera as light.glsl lights the terrain under it. The local time near an edge is no blend of
	 * the light of the two faces: at dusk the light falls fast, and the held arm was dark over ground that was still
	 * bright. Returns false where the camera is in no face region, as in space.
	 */
	private static boolean blendCamera(SeamLayout layout, NativeImage rows) {
		Entity body = Minecraft.getInstance().getCameraEntity();
		if (body == null) {
			return false;
		}
		Vec3 focus = CubeFlight.timeFocus(body, 1.0F);
		if (!layout.inRegion(Mth.floor(focus.x), Mth.floor(focus.z))) {
			return false;
		}
		int face = layout.faceIndexAt(Mth.floor(focus.x));
		double x = focus.x - layout.offsetX(face), y = focus.y - layout.centerY, z = focus.z;
		int xSide = x >= 0 ? 0 : 1, zSide = z >= 0 ? 0 : 1;
		float wx = weight(layout, face, xSide, y - Math.abs(x)) / (2.0F * WEIGHT_STEPS);
		float wz = weight(layout, face, 2 + zSide, y - Math.abs(z)) / (2.0F * WEIGHT_STEPS);
		float own = 1.0F - Math.max(wx, wz), sum = own + wx + wz;
		int ownRow = slot(face, 0) * SIZE, xRow = slot(face, 1 + xSide) * SIZE, zRow = slot(face, 3 + zSide) * SIZE;
		for (int v = 0; v < SIZE; v++) {
			for (int u = 0; u < SIZE; u++) {
				int a = rows.getPixelRGBA(u, ownRow + v), b = rows.getPixelRGBA(u, xRow + v), c = rows.getPixelRGBA(u, zRow + v);
				int color = 0xFF000000;
				for (int shift = 0; shift < 24; shift += 8) {
					float channel = (a >> shift & 0xFF) * own + (b >> shift & 0xFF) * wx + (c >> shift & 0xFF) * wz;
					color |= Math.round(channel / sum) << shift;
				}
				rows.setPixelRGBA(u, v, color);
			}
		}
		return true;
	}

	private static void copy(NativeImage from, NativeImage to, int slot) {
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				to.setPixelRGBA(x, slot * SIZE + y, from.getPixelRGBA(x, y));
			}
		}
	}

	/** Binds the lightmaps of the faces in place of the one of vanilla. */
	public static void bind() {
		if (!ready) {
			return;
		}
		RenderSystem.setShaderTexture(2, LOCATION);
		Minecraft.getInstance().getTextureManager().bindForSetup(LOCATION);
		RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
		RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
	}

	/**
	 * The light of an entity, a block entity or a particle at a position. Their shaders read one texel of the lightmap,
	 * so the row of the face goes over the sky light, without a blend.
	 */
	public static int tag(int light, double x, double y, double z) {
		SeamLayout layout = SeamClient.layout;
		int bx = Mth.floor(x), bz = Mth.floor(z);
		// A light that is tagged already keeps its row.
		if (!ready || layout == null || (light & 0xFF00FF00) != 0 || !layout.inRegion(bx, bz)) {
			return light;
		}
		int face = layout.faceIndexAt(bx);
		Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
		double depth = y - layout.centerY - Math.max(Math.abs(x - layout.offsetX(face)), Math.abs(z));
		if (depth < WIDTH && dev.cubism.seam.SeamInteraction.intoRegionOf(layout, camera, x, z).distanceToSqr(x, y, z) < CAMERA_REACH * CAMERA_REACH) {
			return light;
		}
		return light | slot(face, 0) << 24;
	}

	public static int tag(int light, BlockPos pos) {
		return tag(light, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
	}

	/**
	 * Tags the light of each vertex of a section of the terrain with its face, whether the nearer edge in x and in z is the
	 * one at -x or -z, and the weights of the faces across those two edges. The mesh keeps it from frame to frame, and a
	 * lightmap with one row reads only the light bits.
	 */
	public static void tagTerrain(MeshData mesh, BlockPos origin) {
		SeamLayout layout = SeamClient.layout;
		if (layout == null || !layout.inRegion(origin.getX(), origin.getZ())) {
			return;
		}
		int stride = mesh.drawState().format().getVertexSize();
		int light = mesh.drawState().format().getOffset(VertexFormatElement.UV2);
		int face = layout.faceIndexAt(origin.getX());
		ByteBuffer vertices = mesh.vertexBuffer();
		int start = vertices.position();
		for (int i = 0; i < mesh.drawState().vertexCount(); i++) {
			int vertex = start + i * stride;
			double x = origin.getX() + vertices.getFloat(vertex) - layout.offsetX(face);
			double y = origin.getY() + vertices.getFloat(vertex + 4) - layout.centerY;
			double z = origin.getZ() + vertices.getFloat(vertex + 8);
			int xSide = x >= 0 ? 0 : 1, zSide = z >= 0 ? 0 : 1;
			int wx = weight(layout, face, xSide, y - Math.abs(x)), wz = weight(layout, face, 2 + zSide, y - Math.abs(z));
			int block = vertices.getShort(vertex + light) & 0xFF, sky = vertices.getShort(vertex + light + 2) & 0xFF;
			vertices.putShort(vertex + light, (short) (block | wx << 8 | (wz & 7) << 13));
			vertices.putShort(vertex + light + 2, (short) (sky | face + 1 << 8 | xSide << 11 | zSide << 12 | (wz >> 3) << 13 | 0x8000));
		}
	}

	/** The weight of the face across a side at {@code height} over the diagonal: {@link #WEIGHT_STEPS} for a half. */
	private static int weight(SeamLayout layout, int face, int side, double height) {
		if (height >= WIDTH || neighbor(layout, face, side) < 0) {
			return 0;
		}
		return (int) Math.round((1.0 - Mth.clamp(height / WIDTH, 0.0, 1.0)) * WEIGHT_STEPS);
	}

	/** Slot 0 is the lightmap of the camera; then for each face its own and the ones across +X, -X, +Z and -Z. */
	private static int slot(int face, int part) {
		return 1 + face * 5 + part;
	}

	/** The face across the +X, -X, +Z or -Z edge of a face in its storage frame, or -1. */
	private static int neighbor(SeamLayout layout, int face, int side) {
		int[] m = layout.rotation(face);
		int sign = side % 2 == 0 ? 1 : -1, column = side < 2 ? 0 : 2;
		for (int other = 0; other < FACES; other++) {
			int[] n = layout.rotation(other);
			if (n[1] == sign * m[column] && n[4] == sign * m[3 + column] && n[7] == sign * m[6 + column]) {
				return other;
			}
		}
		return -1;
	}
}
