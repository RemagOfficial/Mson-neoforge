package com.minelittlepony.mson.impl.mixin;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.server.packs.resources.ResourceManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.minelittlepony.mson.api.export.VanillaModelSerializer;
import com.minelittlepony.mson.impl.MsonImpl;

import java.util.Map;

@Mixin(EntityModelSet.class)
abstract class MixinEntityModelLoader implements VanillaModelSerializer.ModelList {
    @Override
    @Accessor("roots")
    public abstract Map<ModelLayerLocation, LayerDefinition> getModelParts();

    @Inject(method = "onResourceManagerReload(Lnet/minecraft/server/packs/resources/ResourceManager;)V", at = @At("RETURN"))
    public void onReload(ResourceManager resourceManager, CallbackInfo info) {
        MsonImpl.INSTANCE.registerVanillaModels(getModelParts());
    }
}
