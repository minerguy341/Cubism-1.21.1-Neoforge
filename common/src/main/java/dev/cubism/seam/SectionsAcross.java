package dev.cubism.seam;

import dev.cubism.cube.SeamLayout;
import net.minecraft.core.SectionPos;

/**
 * The sections across the seam of a section, which mesh against its blocks and light and must be built again when it
 * changes. This is {@code rangesAcross} of the upstream {@code SeamRenderer}.
 */
public final class SectionsAcross {
	private static final int[][] NONE = new int[0][];

	private SectionsAcross() {}

	/**
	 * Per owner face, the min and max section coordinates on each axis or null, or no ranges for a section with none. Only
	 * a section that its wedge boundary passes through has such sections. The part of the section outside its wedge, grown
	 * by one block, maps to a box in each owner face. That box can span three sections per axis, so the range holds every
	 * one. The diagonal planes cut the part outside the wedge, so its extent comes from all blocks on the surface of the
	 * grown section, not from the corners alone: a part that holds only one corner still reaches along the edges from it,
	 * into other sections of the owner face.
	 */
	public static int[][] of(SeamLayout layout, int sectionX, int sectionY, int sectionZ) {
		int minX = SectionPos.sectionToBlockCoord(sectionX) - 1;
		int minY = SectionPos.sectionToBlockCoord(sectionY) - 1;
		int minZ = SectionPos.sectionToBlockCoord(sectionZ) - 1;
		int[] owner = new int[3];
		int outsideCorners = 0;
		for (int corner = 0; corner < 8; corner++) {
			if (outside(layout, minX + ((corner & 1) != 0 ? 17 : 0), minY + ((corner & 2) != 0 ? 17 : 0), minZ + ((corner & 4) != 0 ? 17 : 0), owner)) {
				outsideCorners++;
			}
		}
		// The wedge and the box are convex, so with all corners inside the wedge the whole box is. With all corners
		// and the center outside, the whole section is outside its wedge and draws nothing.
		if (outsideCorners == 0 || outsideCorners == 8 && outside(layout, minX + 9, minY + 9, minZ + 9, owner)) {
			return NONE;
		}
		int[][] ranges = new int[SeamLayout.FACES.length][];
		for (int dx = 0; dx <= 17; dx++) {
			for (int dy = 0; dy <= 17; dy++) {
				boolean side = dx == 0 || dx == 17 || dy == 0 || dy == 17;
				for (int dz = 0; dz <= 17; dz += side ? 1 : 17) {
					if (!outside(layout, minX + dx, minY + dy, minZ + dz, owner)) {
						continue;
					}
					int face = layout.faceIndexAt(owner[0]);
					int[] range = ranges[face];
					if (range == null) {
						range = ranges[face] = new int[] {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
					}
					for (int axis = 0; axis < 3; axis++) {
						int section = SectionPos.blockToSectionCoord(owner[axis]);
						range[axis] = Math.min(range[axis], section);
						range[axis + 3] = Math.max(range[axis + 3], section);
					}
				}
			}
		}
		return ranges;
	}

	/** True when a storage position is outside its wedge, with the position of the real block in {@code owner}. */
	private static boolean outside(SeamLayout layout, int x, int y, int z, int[] owner) {
		return layout.ownerStorage(x, y, z, owner) && (owner[0] != x || owner[1] != y || owner[2] != z);
	}
}
