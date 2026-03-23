package com.minelittlepony.mson.impl.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.google.common.collect.ImmutableMap;
import com.minelittlepony.mson.api.EntityRendererRegistry;
import com.minelittlepony.mson.impl.MsonImpl;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.lang.reflect.Field;

@Mixin(EntityRenderDispatcher.class)
abstract class MixinEntityRenderDispatcher implements EntityRendererRegistry {
    @Shadow
    private Map<EntityType<?>, EntityRenderer<? extends Entity>> renderers;
    private Map<ResourceLocation, Map.Entry<Predicate<AbstractClientPlayer>, PlayerRenderer>> customModelRenderers;
    private EntityRendererProvider.Context context;

    @Inject(method = "onResourceManagerReload(Lnet/minecraft/server/packs/resources/ResourceManager;)V", at = @At("RETURN"))
    private void onRegisterRenderers(ResourceManager manager, CallbackInfo info) {
        MsonImpl.INSTANCE.getEntityRendererRegistry().player.publish(this);
        MsonImpl.INSTANCE.getEntityRendererRegistry().entity.publish(this);
    }

    private EntityRendererProvider.Context createContext() {
        if (context != null) {
            return context;
        }

        Class<?> type = this.getClass();
        while (type != null) {
            for (Field field : type.getDeclaredFields()) {
                if (EntityRendererProvider.Context.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        Object value = field.get(this);
                        if (value instanceof EntityRendererProvider.Context found) {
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

        throw new IllegalStateException("Unable to locate EntityRendererProvider.Context in EntityRenderDispatcher");
    }

    @Override
    public <T extends PlayerRenderer> void registerPlayerRenderer(ResourceLocation skinType, Predicate<AbstractClientPlayer> playerPredicate, Function<EntityRendererProvider.Context, T> constructor) {
        try {
            if (customModelRenderers == null) {
                customModelRenderers = new HashMap<>();
            }
            customModelRenderers.put(skinType, Map.entry(playerPredicate, constructor.apply(createContext())));
        } catch (Exception e) {
            MsonImpl.LOGGER.error("Error whilst updating adding player renderer with id " + skinType + ": " + e.getMessage(), e);
        }
    }

    @Override
    public <T extends Entity, R extends EntityRenderer<?>> void registerEntityRenderer(EntityType<T> type, Function<EntityRendererProvider.Context, R> constructor) {
        try {
            if (renderers instanceof ImmutableMap) {
                renderers = new HashMap<>(renderers);
            }
            EntityRenderer<?> renderer = constructor.apply(createContext());
            renderers.put(type, renderer);
        } catch (Exception e) {
            MsonImpl.LOGGER.error("Error whilst updating entity renderer " + EntityType.getKey(type) + ": " + e.getMessage(), e);
        }
    }

    @Inject(
            method = "getRenderer(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/EntityRenderer;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onGetRenderer(Entity entity, CallbackInfoReturnable<EntityRenderer<?>> info) {
        if (entity instanceof AbstractClientPlayer player && customModelRenderers != null) {
            customModelRenderers.values().stream()
                .filter(entry -> entry.getKey().test(player))
                .findFirst()
                .map(Map.Entry::getValue)
                .ifPresent(info::setReturnValue);
        }
    }
}
