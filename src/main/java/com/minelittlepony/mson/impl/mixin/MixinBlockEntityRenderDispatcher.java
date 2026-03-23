package com.minelittlepony.mson.impl.mixin;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.google.common.collect.ImmutableMap;
import com.minelittlepony.mson.api.EntityRendererRegistry;
import com.minelittlepony.mson.impl.MsonImpl;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.lang.reflect.Field;

@Mixin(BlockEntityRenderDispatcher.class)
abstract class MixinBlockEntityRenderDispatcher implements EntityRendererRegistry {
    @Shadow
    private Map<BlockEntityType<?>, BlockEntityRenderer<?>> renderers;
    private BlockEntityRendererProvider.Context context;

    @Inject(method = "onResourceManagerReload(Lnet/minecraft/server/packs/resources/ResourceManager;)V", at = @At("RETURN"))
    private void onInit(ResourceManager manager, CallbackInfo info) {
        MsonImpl.INSTANCE.getEntityRendererRegistry().block.publish(this);
    }

    @Override
    public <P extends BlockEntity, R extends BlockEntityRenderer<?>> void registerBlockRenderer(BlockEntityType<P> type, Function<BlockEntityRendererProvider.Context, R> constructor) {
        try {
            if (renderers instanceof ImmutableMap) {
                renderers = new HashMap<>(renderers);
            }
            BlockEntityRenderer<?> renderer = constructor.apply(getContext());
            renderers.put(type, renderer);
        } catch (Exception e) {
            MsonImpl.LOGGER.error("Error whilst updating entity renderer " + BlockEntityType.getKey(type) + ": " + e.getMessage(), e);
        }
    }

    private BlockEntityRendererProvider.Context getContext() {
        if (context != null) {
            return context;
        }

        Class<?> type = this.getClass();
        while (type != null) {
            for (Field field : type.getDeclaredFields()) {
                if (BlockEntityRendererProvider.Context.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        Object value = field.get(this);
                        if (value instanceof BlockEntityRendererProvider.Context found) {
                            context = found;
                            return found;
                        }
                    } catch (IllegalAccessException ignored) {
                        // Continue searching other fields/classes.
                    }
                }
            }
            type = type.getSuperclass();
        }

        throw new IllegalStateException("Unable to locate BlockEntityRendererProvider.Context in BlockEntityRenderDispatcher");
    }

}
