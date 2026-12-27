package dev.cubism.seam;

import dev.cubism.cube.CubePlanetMath;
import dev.cubism.cube.SeamLayout;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A block is built against the 26 blocks around it. Where one of those lies across a seam, a change of it must reach the
 * section of the first block.
 */
class SectionsAcrossTest {
	private final SeamLayout layout = new SeamLayout(CubePlanetMath.TINY_DIAMETER_CHUNKS);

	@Test
	void everyReaderIsFound() {
		int r = this.layout.radius;
		Set<List<Integer>> checked = new HashSet<>();
		int[] owner = new int[3];
		for (int face = 0; face < SeamLayout.FACES.length; face++) {
			// Along the four diagonals of the face, from deep in the cube to above its surface, the corners included.
			for (int up = r - 40; up <= r + 24; up++) {
				for (int along = -up; along <= up; along++) {
					for (int edge = 0; edge < 4; edge++) {
						int side = edge % 2 == 0 ? up - 1 : -up + 1;
						int x = this.layout.offsetX(face) + (edge < 2 ? side : along);
						int z = edge < 2 ? along : side;
						int y = this.layout.centerY + up;
						if (this.layout.insideWedge(x, y, z)) {
							this.check(x, y, z, owner, checked);
						}
					}
				}
			}
		}
		assertTrue(checked.size() > 100, "only " + checked.size() + " pairs of sections checked");
	}

	private void check(int x, int y, int z, int[] owner, Set<List<Integer>> checked) {
		for (int n = 0; n < 27; n++) {
			int nx = x + n % 3 - 1;
			int ny = y + n / 3 % 3 - 1;
			int nz = z + n / 9 - 1;
			if (this.layout.insideWedge(nx, ny, nz) || !this.layout.ownerStorage(nx, ny, nz, owner)) {
				continue;
			}
			List<Integer> pair = new ArrayList<>(List.of(owner[0] >> 4, owner[1] >> 4, owner[2] >> 4, x >> 4, y >> 4, z >> 4));
			if (checked.add(pair)) {
				int[] range = SectionsAcross.of(this.layout, pair.get(0), pair.get(1), pair.get(2)) instanceof int[][] all && all.length > 0
					? all[this.layout.faceIndexAt(x)] : null;
				assertTrue(range != null, () -> "no sections of the face across " + pair);
				for (int axis = 0; axis < 3; axis++) {
					int at = pair.get(axis + 3);
					assertTrue(range[axis] <= at && at <= range[axis + 3], () -> "the range across misses a section: " + pair);
				}
			}
		}
	}
}
