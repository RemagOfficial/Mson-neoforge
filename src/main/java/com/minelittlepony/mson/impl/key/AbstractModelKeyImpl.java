package com.minelittlepony.mson.impl.key;

import net.minecraft.resources.ResourceLocation;

import com.minelittlepony.mson.api.ModelKey;

public abstract class AbstractModelKeyImpl<T> implements ModelKey<T> {

    protected ResourceLocation id;

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ModelKey && ((ModelKey<?>)other).getId().equals(getId());
    }
}
