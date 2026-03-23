package com.minelittlepony.mson.impl.mixin;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

import com.minelittlepony.mson.api.model.BoxBuilder.RenderLayerSetter;
import com.minelittlepony.mson.api.model.traversal.SkeletonisedModel;
import com.minelittlepony.mson.api.model.traversal.Traversable;

import java.util.function.Consumer;
import java.util.function.Function;
import java.lang.reflect.Field;

@Mixin(Model.class)
abstract class MixinModel implements Consumer<ModelPart>, RenderLayerSetter, SkeletonisedModel {
    @Nullable
    private Traversable<ModelPart> mson_skeleton;

    @Nullable
    private Function<ResourceLocation, RenderLayer> mson_layerFactory;

    @SuppressWarnings("unchecked")
    @Override
    public Function<ResourceLocation, RenderLayer> getRenderLayerFactory() {
        if (mson_layerFactory != null) {
            return mson_layerFactory;
        }

        Class<?> type = this.getClass();
        while (type != null) {
            for (Field field : type.getDeclaredFields()) {
                if (Function.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        Object value = field.get(this);
                        if (value instanceof Function<?, ?> fn) {
                            mson_layerFactory = (Function<ResourceLocation, RenderLayer>)fn;
                            return mson_layerFactory;
                        }
                    } catch (IllegalAccessException ignored) {
                        // Continue searching other fields/classes.
                    }
                }
            }
            type = type.getSuperclass();
        }

        throw new IllegalStateException("Unable to locate render layer factory function in Model");
    }

    @Override
    public void setRenderLayerFactory(Function<ResourceLocation, RenderLayer> supplier) {
        mson_layerFactory = supplier;

        Class<?> type = this.getClass();
        while (type != null) {
            for (Field field : type.getDeclaredFields()) {
                if (Function.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        field.set(this, supplier);
                        return;
                    } catch (IllegalAccessException ignored) {
                        // Continue searching other fields/classes.
                    }
                }
            }
            type = type.getSuperclass();
        }

        throw new IllegalStateException("Unable to set render layer factory function in Model");
    }
    @Override
    public Traversable<ModelPart> getSkeleton() {
        return mson_skeleton;
    }
    @Override
    public void setSkeleton(Traversable<ModelPart> skeleton) {
        this.mson_skeleton = skeleton;
    }
}
