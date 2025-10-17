/*
 * Copyright © 2025 LambdAurora <email@lambdaurora.dev>
 *
 * This file is part of Create x LambDynamicLights.
 *
 * Licensed under the Lambda License. For more information,
 * see the LICENSE file.
 */

package dev.lambdaurora.lambdynamiclights.create;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.foundation.utility.VecHelper;
import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehavior;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

public class CreateDynamicLightBehavior implements DynamicLightBehavior {
	private final AbstractContraptionEntity entity;
	private final Contraption contraption;
	private BoundingBox box;
	private Object2IntMap<Vec3> lights = Object2IntMaps.emptyMap();

	public CreateDynamicLightBehavior(AbstractContraptionEntity entity, Contraption contraption) {
		this.entity = entity;
		this.contraption = contraption;
		this.box = this.getContraptionBox();
	}

	@Override
	public @Range(from = 0L, to = 15L) double lightAtPos(BlockPos pos, double falloffRatio) {
		double light = 0;

		for (var entry : this.lights.object2IntEntrySet()) {
			double dx = pos.getX() - entry.getKey().x();
			double dy = pos.getY() - entry.getKey().y();
			double dz = pos.getZ() - entry.getKey().z();

			double distanceSquared = dx * dx + dy * dy + dz * dz;
			// 7.75 because else we would have to update more chunks and that's not a good idea.
			// 15 (max range for blocks) would be too much and a bit cheaty.
			if (distanceSquared <= 15 * 15) {
				light = Math.max(entry.getIntValue() - Math.sqrt(distanceSquared), light);
			}
		}

		return light;
	}

	@Override
	public @NotNull BoundingBox getBoundingBox() {
		return this.box;
	}

	@Override
	public boolean hasChanged() {
		var lights = this.computeLights();

		if (!lights.equals(this.lights)) {
			this.lights = lights;
			this.recomputeBox();

			return true;
		} else {
			return false;
		}
	}

	@Override
	public boolean isRemoved() {
		return this.contraption.entity == null || this.contraption.entity.isRemoved();
	}

	@NotNull Object2IntMap<Vec3> computeLights() {
		var lights = new Object2IntOpenHashMap<Vec3>();
		for (var candidate : this.contraption.getBlocks().entrySet()) {
			var blockInfo = candidate.getValue();
			int blockLight = blockInfo.state().getLightEmission();

			if (blockLight > 0) {
				lights.put(entity.toGlobalVector(VecHelper.getCenterOf(blockInfo.pos()), 1), blockLight);
			}
		}

		return lights;
	}

	void recomputeBox() {
		if (this.lights.isEmpty()) {
			this.box = this.getContraptionBox();
			return;
		}

		int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
		int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;

		for (var pos : this.lights.keySet()) {
			int localMinX = MathHelper.floor(pos.x() - 8);
			int localMinY = MathHelper.floor(pos.y() - 8);
			int localMinZ = MathHelper.floor(pos.z() - 8);
			int localMaxX = MathHelper.ceil(pos.x() + 8);
			int localMaxY = MathHelper.ceil(pos.y() + 8);
			int localMaxZ = MathHelper.ceil(pos.z() + 8);

			if (localMinX < minX)
				minX = localMinX;
			if (localMaxX > maxX)
				maxX = localMaxX;

			if (localMinY < minY)
				minY = localMinY;
			if (localMaxY > maxY)
				maxY = localMaxY;

			if (localMinZ < minZ)
				minZ = localMinZ;
			if (localMaxZ > maxZ)
				maxZ = localMaxZ;
		}

		this.box = new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
	}

	@NotNull BoundingBox getContraptionBox() {
		var anchor = contraption.anchor;
		var bounds = contraption.bounds;

		return new BoundingBox(
				anchor.getX() + (int) bounds.minX,
				anchor.getY() + (int) bounds.minY,
				anchor.getZ() + (int) bounds.minZ,
				anchor.getX() + (int) bounds.maxX,
				anchor.getY() + (int) bounds.maxY,
				anchor.getZ() + (int) bounds.maxZ
		);
	}
}
