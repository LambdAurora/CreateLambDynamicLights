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
import dev.lambdaurora.lambdynlights.api.DynamicLightsContext;
import dev.lambdaurora.lambdynlights.api.DynamicLightsInitializer;
import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehaviorManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class CreateDynamicLights implements DynamicLightsInitializer {
	static final Logger LOGGER = LoggerFactory.getLogger(CreateDynamicLights.class);
	private final List<AbstractContraptionEntity> pendingContraptions = new ArrayList<>();
	private DynamicLightBehaviorManager behaviorManager;

	@Override
	public void onInitializeDynamicLights(DynamicLightsContext context) {
		LOGGER.info("Initializing integration between Create and LambDynamicLights...");
		this.behaviorManager = context.dynamicLightBehaviorManager();

		ClientEntityEvents.ENTITY_LOAD.register((entity, world) -> this.onEntityLoad(entity));
		ClientEntityEvents.ENTITY_UNLOAD.register((entity, world) -> this.onEntityUnload(entity));
		ClientTickEvents.END_WORLD_TICK.register(world -> this.onTick());
	}

	private void addContraption(AbstractContraptionEntity entity, Contraption contraption) {
		var behavior = new CreateDynamicLightBehavior(entity, contraption);

		if (!behavior.computeLights().isEmpty()) {
			this.behaviorManager.add(behavior);
		}
	}

	private void onEntityLoad(Entity entity) {
		if (entity instanceof AbstractContraptionEntity contraption) {
			if (contraption.getContraption() != null) {
				this.addContraption(contraption, contraption.getContraption());
			} else {
				this.pendingContraptions.add(contraption);
			}
		}
	}

	private void onEntityUnload(Entity entity) {
		if (entity instanceof AbstractContraptionEntity contraption) {
			this.pendingContraptions.remove(contraption);
		}
	}

	private void onTick() {
		var toRemove = new ArrayList<AbstractContraptionEntity>();
		for (var contraption : this.pendingContraptions) {
			if (contraption.getContraption() != null) {
				this.addContraption(contraption, contraption.getContraption());
				toRemove.add(contraption);
			}
		}
		this.pendingContraptions.removeAll(toRemove);
	}

	@SuppressWarnings({"removal", "UnstableApiUsage"})
	@Override
	public void onInitializeDynamicLights() {
		// Legacy.
	}
}
