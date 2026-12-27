package dev.cubism.neoforge.clienttest;

import dev.cubism.cube.SeamLayout;
import dev.cubism.neoforge.client.SeamChunks;
import dev.cubism.neoforge.client.TurnedFaces;
import dev.cubism.seam.SeamInteraction;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The part of the scripted run that looks at what crosses an edge: water and glass, the outline and the cracks of a block
 * of the next face, a name tag there, a horse near the edge, and the terrain of the planet from space. Positions are
 * those of the up face; its edge with the east face is at x = 328 for y = 200.
 */
final class EdgeDriver {
	private static final Logger LOGGER = LoggerFactory.getLogger("cubism-clienttest");

	private static int ticks;
	/** Where the player was sent, in cube coordinates: a position past an edge or in space is stored elsewhere. A new world answers late, and the scenes wait for it. */
	private static Vec3 target;
	private static int toBuild;
	private static final int WALK = 470;
	/** Enough chunks to tell the real terrain from the coarse planet. */
	private static final int GROUND_CHUNKS = 200;
	private static int waited;

	private EdgeDriver() {
	}

	private static void go(Minecraft minecraft, double x, double y, double z, double yaw, double pitch) {
		target = SeamLayout.of(minecraft.level).storageToCube(new Vec3(x, y, z));
		ClientDriver.command(minecraft, "tp @s " + x + " " + y + " " + z + " " + yaw + " " + pitch);
	}

	private static void onServer(Minecraft minecraft, java.util.function.Consumer<ServerLevel> change) {
		toBuild++;
		minecraft.getSingleplayerServer().execute(() -> {
			change.accept(minecraft.getSingleplayerServer().overworld());
			minecraft.execute(() -> toBuild--);
		});
	}

	static void tick(Minecraft minecraft) {
		var player = minecraft.player;
		if (toBuild > 0 || target != null && SeamLayout.of(minecraft.level).storageToCube(player.position()).distanceTo(target) > 3.0) {
			return;
		}
		target = null;
		ticks++;
		boolean walking = ticks >= WALK && ticks < WALK + 80;
		if (ticks > 10 && !player.isPassenger() && !walking) {
			player.getAbilities().flying = player.getAbilities().mayfly;
			player.setDeltaMovement(Vec3.ZERO);
			player.onUpdateAbilities();
		}
		if (walking) {
			// Over the edge, and on over the wall, which is the ground of the next face.
			player.getAbilities().flying = false;
			minecraft.options.keyUp.setDown(ticks >= WALK + 10 && ticks < WALK + 60);
			if ((ticks - WALK) % 12 == 0) {
				LOGGER.info("EDGE walk {} at {} on ground {} {}", SeamInteraction.regionFace(SeamLayout.of(minecraft.level), player.getX(), player.getZ()),
					player.position(), player.onGround(), TurnedFaces.describe());
				ClientDriver.shot(minecraft, "e7_walk_" + (ticks - WALK));
			}
		}
		switch (ticks) {
			case 20 -> {
				minecraft.getTutorial().setStep(TutorialSteps.NONE);
				minecraft.options.chatVisibility().set(ChatVisiblity.HIDDEN);
				ClientDriver.command(minecraft, "gamemode creative");
				ClientDriver.command(minecraft, "time set noon");
				ClientDriver.command(minecraft, "gamerule doDaylightCycle false");
				go(minecraft, 333, 206, 6, 144, 59);
			}
			case 160 -> onServer(minecraft, EdgeDriver::build);
			case 200 -> {
				if (!arrived(minecraft)) {
					ticks--;
				}
			}
			case 260 -> {
				LOGGER.info("EDGE hit {} {}", minecraft.hitResult.getType(), minecraft.hitResult.getLocation());
				ClientDriver.shot(minecraft, "e1_name_tag");
				// Down past the edge, at the glowstone in the wall, which is the ground of the next face.
				go(minecraft, 329.3, 202, 3.5, 90, 80.5);
			}
			case 300 -> {
				LOGGER.info("EDGE hit {} {}", minecraft.hitResult.getType(), minecraft.hitResult.getLocation());
				ClientDriver.shot(minecraft, "e2_outline");
				go(minecraft, 331, 204, 7, 156, 57);
			}
			case 320 -> crack(minecraft, 5);
			case 345 -> {
				ClientDriver.shot(minecraft, "e3_cracks");
				crack(minecraft, -1);
				go(minecraft, 334, 208, 16, 143, 51);
			}
			case 385 -> {
				ClientDriver.shot(minecraft, "e4_water");
				go(minecraft, 331, 206, -4, 40, 49);
				// Taking away blocks of one face opens faces of the blocks of the other.
				onServer(minecraft, EdgeDriver::dig);
			}
			case 415 -> {
				ClientDriver.shot(minecraft, "e5_dug");
				go(minecraft, 334, 208, -17, 37, 51);
			}
			case 455 -> {
				ClientDriver.shot(minecraft, "e6_glass");
				go(minecraft, 325, 200, -4, -90, 40);
			}
			case WALK + 80 -> {
				minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
				go(minecraft, 327, 200, -4, 0, 10);
			}
			case 580 -> onServer(minecraft, level -> {
				var rider = minecraft.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
				var horse = EntityType.HORSE.create(level);
				horse.setTamed(true);
				horse.setNoAi(true);
				horse.setPos(327.0, 200.0, -4.0);
				level.addFreshEntity(horse);
				rider.startRiding(horse, true);
			});
			case 620 -> {
				LOGGER.info("EDGE riding {} at {} {}", player.getVehicle(), player.position(), TurnedFaces.describe());
				ClientDriver.shot(minecraft, "e8_horse");
				minecraft.options.setCameraType(CameraType.FIRST_PERSON);
				player.connection.sendCommand("ride @s dismount");
				minecraft.options.renderDistance().set(10);
				minecraft.options.hideGui = true;
				ClientDriver.command(minecraft, "gamemode spectator");
				go(minecraft, 100.5, 352, 0.5, -90, 85);
			}
			case 622, 624, 626, 630 -> LOGGER.info("EDGE leaves {} {}", player.position(), TurnedFaces.describe());
			case 660 -> {
				if (groundChunks(minecraft) < GROUND_CHUNKS && waited++ < 2400) {
					ticks--;
				}
			}
			// The sections of the ground are built a few in each frame.
			case 900 -> {
				LOGGER.info("EDGE space {} {}", player.position(), TurnedFaces.describe());
				ClientDriver.shot(minecraft, "e9_space");
				LOGGER.info("EDGE stops");
				minecraft.stop();
			}
			default -> {
			}
		}
	}

	/** The chunks on both sides of the edge come one by one, and the armor stand after them. */
	private static boolean arrived(Minecraft minecraft) {
		SeamLayout layout = SeamLayout.of(minecraft.level);
		for (int z = -12; z <= 12; z += 12) {
			for (BlockPos pos : new BlockPos[] {new BlockPos(312, 199, z), new BlockPos(327, 199, z), new BlockPos(328, 180, z)}) {
				if (minecraft.level.getBlockState(SeamInteraction.owner(layout, pos)).isAir()) {
					return false;
				}
			}
		}
		for (var entity : minecraft.level.entitiesForRendering()) {
			if (entity instanceof ArmorStand) {
				return true;
			}
		}
		return false;
	}

	private static long groundChunks(Minecraft minecraft) {
		SeamLayout layout = SeamLayout.of(minecraft.level);
		return ((SeamChunks) minecraft.level.getChunkSource()).cubism$chunks().stream()
			.filter(chunk -> layout.inRegion(chunk.getPos().getMiddleBlockX(), chunk.getPos().getMiddleBlockZ())).count();
	}

	/** The blocks of the wall that the crack scene breaks, as the up face counts. */
	private static final BlockPos CRACKED = new BlockPos(328, 198, 3);
	private static final BlockPos CHEST = new BlockPos(329, 196, 4);

	private static void crack(Minecraft minecraft, int progress) {
		SeamLayout layout = SeamLayout.of(minecraft.level);
		minecraft.levelRenderer.destroyBlockProgress(1001, SeamInteraction.owner(layout, CRACKED), progress);
		minecraft.levelRenderer.destroyBlockProgress(1002, SeamInteraction.owner(layout, CHEST), progress);
		minecraft.levelRenderer.destroyBlockProgress(1003, SeamInteraction.owner(layout, new BlockPos(328, 195, 2)), progress);
	}

	private static void set(ServerLevel level, int x, int y, int z, Block block) {
		// A write across the seam is dropped while the chunk of the owner is not loaded.
		BlockPos pos = new BlockPos(x, y, z);
		level.getChunk(SeamInteraction.owner(SeamLayout.of(level), pos));
		level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
	}

	private static void build(ServerLevel level) {
		for (int z = -12; z <= 12; z++) {
			for (int x = 312; x <= 328; x++) {
				set(level, x, 199, z, Blocks.WHITE_CONCRETE);
				set(level, x, 198, z, Blocks.WHITE_CONCRETE);
			}
			for (int y = 180; y <= 198; y++) {
				set(level, 328, y, z, Blocks.ORANGE_CONCRETE);
				set(level, 327, y, z, Blocks.ORANGE_CONCRETE);
			}
		}
		// A pool that lies over the edge, and a slab of glass and ice that does.
		for (int z = 6; z <= 10; z++) {
			for (int x = 322; x <= 328; x++) {
				set(level, x, 199, z, Blocks.WATER);
			}
			for (int y = 192; y <= 198; y++) {
				set(level, 328, y, z, Blocks.WATER);
			}
		}
		for (int z = -10; z <= -7; z++) {
			Block block = z < -8 ? Blocks.BLUE_STAINED_GLASS : Blocks.ICE;
			for (int x = 322; x <= 328; x++) {
				set(level, x, 199, z, block);
			}
			for (int y = 192; y <= 198; y++) {
				set(level, 328, y, z, block);
			}
		}
		set(level, CRACKED.getX(), CRACKED.getY(), CRACKED.getZ(), Blocks.GLOWSTONE);
		SeamLayout layout = SeamLayout.of(level);
		// Written on the east face itself: a chest cannot turn over the edge.
		level.setBlock(SeamInteraction.owner(layout, CHEST), Blocks.CHEST.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		int up = layout.faceIndexAt(0);
		int east = layout.faceIndexAt(SeamInteraction.owner(layout, new BlockPos(328, 180, 0)).getX());
		Vec3 at = SeamInteraction.move(layout.motion(up, east), new Vec3(329.0, 194.5, 0.5));
		var stand = new ArmorStand(level, at.x, at.y, at.z);
		stand.setNoGravity(true);
		stand.setCustomName(Component.literal("East face"));
		stand.setCustomNameVisible(true);
		level.addFreshEntity(stand);
	}

	/** Opens the up face along the edge, down to the blocks that the east face holds under the diagonal. */
	private static void dig(ServerLevel level) {
		for (int x = 324; x <= 328; x++) {
			for (int z = 0; z <= 4; z++) {
				set(level, x, 199, z, Blocks.AIR);
			}
		}
	}
}
