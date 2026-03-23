package com.minelittlepony.mson.api;

import net.minecraft.resources.ResourceLocation;

public interface CommonLocals {
    /**
     * Gets the current model's id.
     * This corresponds to the id of the key used to register that model.
     */
    ResourceLocation getModelId();
}
