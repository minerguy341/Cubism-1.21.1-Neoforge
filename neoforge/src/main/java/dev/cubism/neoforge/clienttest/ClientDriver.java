package dev.cubism.neoforge.clienttest;

import dev.cubism.CubismMod;
import dev.cubism.cube.SeamLayout;
import dev.cubism.neoforge.client.TurnedFaces;
import dev.cubism.seam.SeamInteraction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A scripted run of the client, only with {@code -Dcubism.clienttest}: it makes a cube world, builds a floor that ends at
 * an edge and a wall below it, walks over the edge and back, saves screenshots, logs what it saw and quits.
 */
@EventBusSubscriber(modid = CubismMod.MOD_ID, value = Dist.CLIENT)
public final class ClientDriver {
	private static final boolean ENABLED = Boolean.getBoolean("cubism.clienttest");
	private static final Logger LOGGER = LoggerFactory.getLogger("cubism-clienttest");

	/** With {@code -Dcubism.clienttest.join=host:port}: the client joins that server and only walks over the edge there. */
	private static final String JOIN = System.getProperty("cubism.clienttest.join");

	/** With {@code -Dcubism.clienttest.edges=true}: only the scenes of {@link EdgeDriver}, without the screens and the walk. */
	private static final boolean EDGES = Boolean.getBoolean("cubism.clienttest.edges");

	private static boolean screens;
	private static boolean created;
	private static int loadingTicks;
	private static int ticks;
	private static int face = -2;
	private static int groundAt;
	private static int walkFrom;

	private ClientDriver() {
	}

	@SubscribeEvent
	public static void onTick(ClientTickEvent.Post event) {
		if (!ENABLED) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (JOIN != null) {
			if (!created && (minecraft.screen instanceof TitleScreen || minecraft.screen instanceof AccessibilityOnboardingScreen)) {
				created = true;
				minecraft.options.onboardAccessibility = false;
				minecraft.options.pauseOnLostFocus = false;
				minecraft.options.renderDistance().set(6);
				net.minecraft.client.gui.screens.ConnectScreen.startConnecting(minecraft.screen, minecraft,
					net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(JOIN),
					new net.minecraft.client.multiplayer.ServerData("clienttest", JOIN, net.minecraft.client.multiplayer.ServerData.Type.OTHER),
					false, null);
			}
			if (minecraft.level != null && minecraft.player != null) {
				joined(minecraft);
			}
			return;
		}
		if (!created) {
			if (minecraft.screen instanceof TitleScreen || minecraft.screen instanceof AccessibilityOnboardingScreen) {
				screens = true;
			}
			if (screens && (EDGES || ScreenDriver.tick(minecraft))) {
				created = true;
				createWorld(minecraft);
			}
			return;
		}
		if (minecraft.level == null || minecraft.player == null) {
			if (minecraft.screen instanceof net.minecraft.client.gui.screens.LevelLoadingScreen && ++loadingTicks % 60 == 40 && loadingTicks < 600) {
				shot(minecraft, "0_loading_" + loadingTicks);
			}
			return;
		}
		if (EDGES) {
			EdgeDriver.tick(minecraft);
			return;
		}
		SeamLayout layout = SeamLayout.of(minecraft.level);
		var player = minecraft.player;
		int now = layout == null ? -1 : SeamInteraction.regionFace(layout, player.getX(), player.getZ());
		if (now != face) {
			face = now;
			LOGGER.info("CLIENT face {} at {} tick {}", face < 0 ? "none" : face == SeamLayout.SPACE ? "space" : SeamLayout.FACES[face], player.position(), ticks);
		}
		ticks++;
		// Hover while the floor is made, so the player does not fall off before there is one.
		if (ticks > 10 && ticks < 390) {
			player.getAbilities().flying = player.getAbilities().mayfly;
			player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
			player.onUpdateAbilities();
		} else if (ticks == 390) {
			player.getAbilities().flying = false;
			player.onUpdateAbilities();
		}
		// The edge between UP and EAST is at x = 328 for y = 200. The floor ends there, and the wall goes down from it.
		if (ticks == 20) {
			minecraft.options.hideGui = true;
			command(minecraft, "gamemode creative");
			command(minecraft, "time set noon");
			command(minecraft, "gamerule doDaylightCycle false");
			command(minecraft, "tp @s 310 205 0.5 -90 20");
		} else if (ticks == 200) {
			var server = minecraft.getSingleplayerServer();
			server.execute(() -> build(server.overworld()));
			command(minecraft, "tp @s 327.6 200 0.5 -90 62");
		} else if (ticks == 400) {
			shot(minecraft, "1_before");
			LOGGER.info("CLIENT before {}", TurnedFaces.describe());
		} else if (ticks > 400 && ticks <= 470) {
			minecraft.options.keyUp.setDown(true);
			if (ticks == 406 || ticks == 411 || ticks == 413 || ticks == 415 || ticks == 418 || ticks == 424) {
				shot(minecraft, "1_walk_" + ticks);
			}
			if (ticks % 5 == 0) {
				LOGGER.info("CLIENT walk {} pos {} yaw {} pitch {} ground {} tilt {}", ticks, player.position(), player.getYRot(), player.getXRot(), player.onGround(),
					Math.toDegrees(dev.cubism.client.CubeFlight.viewFrame(player, 1.0F).angle()));
			}
		} else if (ticks == 471) {
			minecraft.options.keyUp.setDown(false);
		} else if (ticks == 500) {
			// Facing away from the edge, a little down.
			player.setYRot(-90.0F);
			player.setXRot(35.0F);
		} else if (ticks == 560) {
			shot(minecraft, "2_after");
			LOGGER.info("CLIENT at {} {}", player.position(), TurnedFaces.describe());
		} else if (ticks == 570) {
			player.setYRot(90.0F);
			player.setXRot(40.0F);
		} else if (ticks == 640) {
			shot(minecraft, "3_looking_back");
			LOGGER.info("CLIENT looking back {}", TurnedFaces.describe());
		} else if (ticks > 640 && ticks <= 710) {
			minecraft.options.keyUp.setDown(true);
		} else if (ticks == 711) {
			minecraft.options.keyUp.setDown(false);
		} else if (ticks == 780) {
			shot(minecraft, "4_back");
			LOGGER.info("CLIENT done at {} {}", player.position(), TurnedFaces.describe());
		} else if (ticks == 800) {
			// From beyond the edge: the up face on top, the east face going down.
			command(minecraft, "tp @s 345 222 14 110 45");
		} else if (ticks > 801 && ticks < 1000) {
			player.getAbilities().flying = true;
			player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
			player.onUpdateAbilities();
		} else if (ticks == 1000) {
			shot(minecraft, "5_edge");
			LOGGER.info("CLIENT edge view at {} {}", player.position(), TurnedFaces.describe());
		} else if (ticks == 1020) {
			// Natural terrain at the edge, where the sea of one face meets the other.
			minecraft.options.renderDistance().set(10);
			command(minecraft, "tp @s 235 130 40 115 38");
		} else if (ticks > 1021 && ticks < 1600) {
			player.getAbilities().flying = true;
			player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
			player.onUpdateAbilities();
		} else if (ticks == 1600) {
			shot(minecraft, "6_terrain");
			LOGGER.info("CLIENT terrain view {}", TurnedFaces.describe());
		} else if (ticks == 1620) {
			// The border on the up face: 150 blocks around its center.
			minecraft.options.renderDistance().set(6);
			command(minecraft, "worldborder set 300");
			command(minecraft, "tp @s 125 120 0.5 -70 15");
		} else if (ticks > 1621 && ticks < 2000) {
			player.getAbilities().flying = true;
			player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
			player.onUpdateAbilities();
			if (ticks == 1850) {
				shot(minecraft, "7_border");
				// Now the line lies 38 blocks down the side faces, seen across the edge.
				command(minecraft, "worldborder set 460");
				minecraft.options.renderDistance().set(10);
				command(minecraft, "tp @s 250 140 0.5 90 55");
			} else if (ticks == 1999) {
				shot(minecraft, "8_border_side");
			}
		} else if (ticks == 2010) {
			command(minecraft, "worldborder set 59999968");
			minecraft.options.renderDistance().set(6);
			minecraft.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
			command(minecraft, "tp @s 326 200 0.5 -90 10");
			player.getAbilities().flying = false;
			player.onUpdateAbilities();
		} else if (ticks == 2100) {
			shot(minecraft, "9_third_person");
			minecraft.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
			command(minecraft, "tp @s 300 206 0.5 -90 10");
		} else if (ticks > 2100 && ticks < 2200) {
			player.getAbilities().flying = true;
			player.onUpdateAbilities();
			minecraft.options.keyUp.setDown(ticks > 2110);
			if (ticks % 10 == 0) {
				LOGGER.info("CLIENT fly {} pos {} yaw {} pitch {} flying {} tilt {}", ticks, player.position(), player.getYRot(), player.getXRot(), player.getAbilities().flying,
					Math.toDegrees(dev.cubism.client.CubeFlight.viewFrame(player, 1.0F).angle()));
			}
			if (ticks == 2160) {
				shot(minecraft, "10_fly");
			}
		} else if (ticks == 2200) {
			minecraft.options.keyUp.setDown(false);
			shot(minecraft, "11_flown");
		} else if (ticks == 2205) {
			command(minecraft, "gamemode spectator");
			command(minecraft, "time set 23500");
			command(minecraft, "tp @s 0.5 230 0.5 -90 -5");
		} else if (ticks == 2260) {
			shot(minecraft, "12_morning");
			command(minecraft, "time set 6000");
			command(minecraft, "tp @s 200.5 260 0.5 -90 -40");
		} else if (ticks == 2300) {
			shot(minecraft, "13_noon");
			command(minecraft, "time set 16000");
		} else if (ticks == 2330) {
			shot(minecraft, "14_night");
			command(minecraft, "time set 6000");
			command(minecraft, "tp @s 0.5 420 0.5 -90 60");
		} else if (ticks == 2400) {
			LOGGER.info("CLIENT high at {} orbit {}", player.position(), dev.cubism.client.render.CubeSky.orbit());
			shot(minecraft, "15_high");
			command(minecraft, "tp @s 0.5 900 0.5 -90 60");
		} else if (ticks == 2480) {
			LOGGER.info("CLIENT orbit at {} orbit {}", player.position(), dev.cubism.client.render.CubeSky.orbit());
			shot(minecraft, "16_orbit");
			command(minecraft, "gamemode creative");
			command(minecraft, "weather rain");
			command(minecraft, "tp @s 326 201 0.5 -90 10");
		} else if (ticks == 2640) {
			shot(minecraft, "17_rain");
			command(minecraft, "weather clear");
			minecraft.options.cloudStatus().set(net.minecraft.client.CloudStatus.FANCY);
			command(minecraft, "time set 6000");
			command(minecraft, "tp @s 200.5 250 0.5 -90 35");
		} else if (ticks == 2760) {
			shot(minecraft, "18_clouds");
			// Clear of the test build, over the terrain at the edge.
			command(minecraft, "tp @s 290 180 60 -90 20");
			command(minecraft, "time set 13500");
		} else if (ticks == 2800) {
			shot(minecraft, "19_dusk_edge");
			command(minecraft, "time set 18000");
			minecraft.options.hideGui = false;
			minecraft.gui.getDebugOverlay().toggleOverlay();
		} else if (ticks == 2840) {
			shot(minecraft, "20_night_edge_f3");
			minecraft.gui.getDebugOverlay().toggleOverlay();
			minecraft.options.hideGui = true;
			command(minecraft, "time set 6000");
			command(minecraft, "tp @s 322.5 201 6 -132 20");
		} else if (ticks == 2900) {
			minecraft.getSingleplayerServer().execute(() -> cart(minecraft));
		} else if (ticks > 2904 && ticks < 2950) {
			for (var entity : minecraft.level.entitiesForRendering()) {
				if (entity instanceof net.minecraft.world.entity.vehicle.AbstractMinecart cart) {
					LOGGER.info("CLIENT cart {} at {} yaw {} pitch {}", ticks, cart.position(), cart.getYRot(), cart.getXRot());
				}
			}
			if (ticks % 3 == 0) {
				shot(minecraft, "21_cart_" + ticks);
			}
		} else if (ticks == 2960) {
			LOGGER.info("CLIENT stops");
			minecraft.stop();
		}
	}

	/** A cart on a rail that goes over the edge of the test build, as in SeamTests.minecartCrosses. */
	private static void cart(Minecraft minecraft) {
		var level = minecraft.getSingleplayerServer().overworld();
		SeamLayout layout = SeamLayout.of(level);
		var rail = net.minecraft.world.level.block.Blocks.RAIL.defaultBlockState();
		var shape = net.minecraft.world.level.block.RailBlock.SHAPE;
		var last = new net.minecraft.core.BlockPos(328, 200, 0);
		for (int i = 1; i <= 8; i++) {
			level.setBlock(last.west(i), rail.setValue(shape, net.minecraft.world.level.block.state.properties.RailShape.EAST_WEST), 3);
		}
		var far = SeamInteraction.owner(layout, last.offset(1, -2, 0));
		var toEdge = dev.cubism.seam.SeamRails.towardEdge(layout, last, far);
		for (int i = 0; i < 8; i++) {
			level.setBlock(far.relative(toEdge.getOpposite(), i), rail.setValue(shape, toEdge.getAxis() == net.minecraft.core.Direction.Axis.X
				? net.minecraft.world.level.block.state.properties.RailShape.EAST_WEST
				: net.minecraft.world.level.block.state.properties.RailShape.NORTH_SOUTH), 3);
		}
		var cart = new net.minecraft.world.entity.vehicle.Minecart(level, 324.5, 200.0, 0.5);
		level.addFreshEntity(cart);
		cart.setDeltaMovement(0.4, 0.0, 0.0);
	}

	/**
	 * Sprints over the edge and back twice on a server, which needs the player to be an operator. It hovers until the
	 * ground at the edge arrived, and logs how long that took: in a cube world the server can be slow to send it.
	 */
	private static void joined(Minecraft minecraft) {
		var player = minecraft.player;
		SeamLayout layout = SeamLayout.of(minecraft.level);
		int now = layout == null ? -1 : SeamInteraction.regionFace(layout, player.getX(), player.getZ());
		if (now != face) {
			face = now;
			LOGGER.info("CLIENT face {} at {} tick {}", face < 0 ? "none" : SeamLayout.FACES[face], player.position(), ticks);
		}
		ticks++;
		if (ticks > 10 && walkFrom == 0) {
			player.getAbilities().flying = player.getAbilities().mayfly;
			player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
			player.onUpdateAbilities();
		}
		if (ticks == 20) {
			command(minecraft, "gamemode creative");
			command(minecraft, "tp @s 320 205 0.5 -90 20");
		} else if (ticks > 20 && groundAt == 0 && minecraft.level.getChunkSource().hasChunk(20, 0) && minecraft.level.getChunkSource().hasChunk(21, 0)) {
			groundAt = ticks;
			LOGGER.info("CLIENT ground arrived {} ticks after the teleport", ticks - 20);
		} else if (groundAt != 0 && ticks == groundAt + 100) {
			command(minecraft, "fill 300 199 -3 328 199 3 minecraft:white_concrete");
			// The wall is the ground of the next face. Its writes need the chunks of that face, loaded by now.
			command(minecraft, "fill 328 170 -3 328 198 3 minecraft:orange_concrete");
		} else if (groundAt != 0 && ticks == groundAt + 160) {
			command(minecraft, "tp @s 318 200 0.5 -90 35");
		} else if (groundAt != 0 && ticks == groundAt + 240) {
			walkFrom = ticks;
			player.getAbilities().flying = false;
			player.onUpdateAbilities();
		}
		int step = walkFrom == 0 ? -1 : ticks - walkFrom;
		if (step >= 0 && step < 640) {
			boolean walking = step % 160 >= 20 && step % 160 < 60;
			minecraft.options.keyUp.setDown(walking);
			player.setSprinting(walking);
			minecraft.options.keyJump.setDown(walking && step >= 320);
			if (step % 160 == 100) {
				player.setYRot(player.getYRot() + 180.0F);
				player.setXRot(20.0F);
			}
			if (step % 160 == 90) {
				LOGGER.info("CLIENT rest {} on ground {}", player.position(), player.onGround());
			}
		} else if (step == 640) {
			LOGGER.info("CLIENT done {}", TurnedFaces.describe());
			shot(minecraft, "server");
			minecraft.stop();
		} else if (ticks > 2400) {
			LOGGER.info("CLIENT gave up, the ground never arrived");
			minecraft.stop();
		}
	}

	private static void build(net.minecraft.server.level.ServerLevel level) {
		var white = net.minecraft.world.level.block.Blocks.WHITE_CONCRETE.defaultBlockState();
		var orange = net.minecraft.world.level.block.Blocks.ORANGE_CONCRETE.defaultBlockState();
		for (int z = -6; z <= 6; z++) {
			for (int x = 300; x <= 328; x++) {
				level.setBlock(new net.minecraft.core.BlockPos(x, 199, z), white, 3);
			}
			// Past the wedge of the up face: these reach the east face, turned.
			for (int y = 170; y <= 198; y++) {
				// A write across the seam is dropped while the chunk of the owner is not loaded.
				level.getChunk(SeamInteraction.owner(SeamLayout.of(level), new net.minecraft.core.BlockPos(328, y, z)));
				level.setBlock(new net.minecraft.core.BlockPos(328, y, z), orange, 3);
			}
		}
		for (int y = 200; y <= 204; y++) {
			level.setBlock(new net.minecraft.core.BlockPos(322, y, 4), net.minecraft.world.level.block.Blocks.BLUE_CONCRETE.defaultBlockState(), 3);
		}
		level.setBlock(new net.minecraft.core.BlockPos(328, 190, 3), net.minecraft.world.level.block.Blocks.GLOWSTONE.defaultBlockState(), 3);
		// A chest and an armor stand on the front of the wall, which is the ground of the east face.
		level.setBlock(new net.minecraft.core.BlockPos(329, 186, -2), net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), 3);
		var layout = SeamLayout.of(level);
		int up = layout.faceIndexAt(0);
		int east = layout.faceIndexAt(SeamInteraction.owner(layout, new net.minecraft.core.BlockPos(328, 180, 0)).getX());
		var at = SeamInteraction.move(layout.motion(up, east), new net.minecraft.world.phys.Vec3(329.5, 182.5, -3.5));
		var stand = new net.minecraft.world.entity.decoration.ArmorStand(level, at.x, at.y, at.z);
		stand.setNoGravity(true);
		level.addFreshEntity(stand);
		LOGGER.info("CLIENT built, the wall reads {}", level.getBlockState(new net.minecraft.core.BlockPos(328, 180, 0)));
	}

	static void shot(Minecraft minecraft, String name) {
		Screenshot.grab(minecraft.gameDirectory, name + ".png", minecraft.getMainRenderTarget(), message -> {});
	}

	/** Commands take cube coordinates. The driver counts in the storage of the up and east faces, so it turns each position. */
	static void command(Minecraft minecraft, String command) {
		SeamLayout layout = SeamLayout.of(minecraft.level);
		if (layout != null && (command.startsWith("tp @s ") || command.startsWith("fill "))) {
			boolean block = command.startsWith("fill ");
			String[] words = command.split(" ");
			for (int at = block ? 1 : 2; at + 2 < words.length && at <= (block ? 4 : 2); at += 3) {
				double half = block ? 0.5 : 0.0;
				var cube = layout.storageToCube(new net.minecraft.world.phys.Vec3(
					Double.parseDouble(words[at]) + half, Double.parseDouble(words[at + 1]) + half, Double.parseDouble(words[at + 2]) + half));
				for (int i = 0; i < 3; i++) {
					double value = i == 0 ? cube.x : i == 1 ? cube.y : cube.z;
					words[at + i] = block ? Integer.toString(net.minecraft.util.Mth.floor(value)) : Double.toString(value);
				}
			}
			command = String.join(" ", words);
		}
		minecraft.player.connection.sendCommand(command);
	}

	private static void createWorld(Minecraft minecraft) {
		minecraft.options.onboardAccessibility = false;
		minecraft.options.renderDistance().set(6);
		minecraft.options.pauseOnLostFocus = false;
		// The clouds lie between the camera and the test build.
		minecraft.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF);
		var settings = new LevelSettings("clienttest" + System.currentTimeMillis(), GameType.CREATIVE, false, Difficulty.PEACEFUL, true,
			new GameRules(), WorldDataConfiguration.DEFAULT);
		minecraft.createWorldOpenFlows().createFreshLevel(settings.levelName(), settings, new WorldOptions(8675309L, true, false),
			registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(CubismMod.CUBE_PRESET).value()
				.createWorldDimensions(), minecraft.screen);
	}
}
