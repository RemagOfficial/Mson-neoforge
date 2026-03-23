package com.minelittlepony.mson.impl;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import com.google.common.base.Preconditions;
import com.minelittlepony.mson.api.EntityRendererRegistry;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

public final class PendingEntityRendererRegistry implements EntityRendererRegistry {
    public final PendingRegistrations<
                    ResourceLocation,
                    Map.Entry<Predicate<AbstractClientPlayer>, Function<EntityRendererProvider.Context, ? extends PlayerRenderer>>
                > player = new PendingRegistrations<>(ResourceLocation.fromNamespaceAndPath("mson", "renderers/player"), (registry, key, entry) -> {
                    registry.registerPlayerRenderer(key, entry.getKey(), entry.getValue());
                });
    public final PendingRegistrations<
                    EntityType<?>,
                    Function<EntityRendererProvider.Context, ? extends EntityRenderer<?>>
                > entity = new PendingRegistrations<>(ResourceLocation.fromNamespaceAndPath("mson", "renderers/entity"), (registry, key, entry) -> {
                    registry.registerEntityRenderer(key, entry);
                });
    public final PendingRegistrations<
                    BlockEntityType<?>,
                    Function<BlockEntityRendererProvider.Context, ? extends BlockEntityRenderer<?>>
                > block = new PendingRegistrations<>(ResourceLocation.fromNamespaceAndPath("mson", "renderers/block"), (registry, key, entry) -> {
                    registry.registerBlockRenderer(key, entry);
                });

    @Override
    public <T extends PlayerRenderer> void registerPlayerRenderer(ResourceLocation skinType, Predicate<AbstractClientPlayer> playerPredicate, Function<EntityRendererProvider.Context, T> constructor) {
        player.register(skinType, Map.entry(playerPredicate, constructor));
    }

    @Override
    public <T extends Entity, R extends EntityRenderer<?>> void registerEntityRenderer(EntityType<T> type, Function<EntityRendererProvider.Context, R> constructor) {
        entity.register(type, constructor);
    }

    @Override
    public <P extends BlockEntity, R extends BlockEntityRenderer<?>> void registerBlockRenderer(BlockEntityType<P> type, Function<BlockEntityRendererProvider.Context, R> constructor) {
        block.register(type, constructor);
    }

    void initialize() {
        player.reload();
        entity.reload();
        block.reload();
    }

    public class PendingRegistrations<Key, Entry> {
        private final HashMap<Key, Entry> entries = new HashMap<>();

        private final Registerable<Key, Entry> registerable;

        private boolean waiting;

        @Nullable
        private EntityRendererRegistry runtimeRegistry;

        private final ResourceLocation registryId;

        public PendingRegistrations(ResourceLocation registryId, Registerable<Key, Entry> registerable) {
            this.registryId = registryId;
            this.registerable = registerable;
        }

        public void register(Key key, Entry entry) {
            entries.put(key, entry);
            if (runtimeRegistry != null && !waiting) {
                registerable.register(runtimeRegistry, key, entry);
            }
        }

        void reload() {
            boolean delayed = waiting;
            waiting = false;
            if (runtimeRegistry != null) {
                MsonImpl.LOGGER.info(delayed ? "Running delayed initialization for registry '{}'" : "Initializing registry '{}'", registryId);
                entries.forEach((k, v) -> registerable.register(runtimeRegistry, k, v));
            } else {
                MsonImpl.LOGGER.info("Registry '{}' queued for delayed initialization", registryId);
                waiting = true;
            }
        }

        public void publish(EntityRendererRegistry runtimeRegistry) {
            Preconditions.checkArgument(!(runtimeRegistry instanceof PendingEntityRendererRegistry), "Uh oh");
            this.runtimeRegistry = runtimeRegistry;
            if (waiting) {
                reload();
            }
        }

        interface Registerable<Key, Entry> {
            void register(EntityRendererRegistry registry, Key key, Entry entry);
        }
    }
}
