package com.minelittlepony.mson.impl;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.neoforged.fml.loading.FMLPaths;

import com.google.gson.JsonParseException;
import com.minelittlepony.mson.api.ModelKey;
import com.minelittlepony.mson.api.ModelView;
import com.minelittlepony.mson.api.Mson;
import com.minelittlepony.mson.api.MsonModel;
import com.minelittlepony.mson.api.export.VanillaModelSerializer;
import com.minelittlepony.mson.api.model.biped.MsonPlayer;
import com.minelittlepony.mson.api.parser.ModelLoader;
import com.minelittlepony.mson.impl.key.AbstractModelKeyImpl;
import com.minelittlepony.mson.impl.model.bbmodel.BBModelFormat;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

final class Test {
    @SuppressWarnings({"unchecked", "rawtypes"})
    static void init() {
        var ID = MsonImpl.id("planar_cube");
        var RAYMAN = playerRendererFactor(Mson.getInstance().registerModel(ID, MsonPlayer::new));
        //var PLANE = playerRendererFactor(Mson.getInstance().registerModel(MsonImpl.id("plane"), MsonPlayer::new));

        Mson.getInstance().getEntityRendererRegistry().registerPlayerRenderer(ID, p -> true, (Function)RAYMAN);
    }

    static void exportVanillaModels(ModelLoader modelLoader) {
        try (var serializer = new VanillaModelSerializer(modelLoader)) {
            serializer.exportAll(FMLPaths.GAMEDIR.get().resolve("debug_model_export").resolve("vanilla").normalize());
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    static void exportBbModels(Iterable<? extends AbstractModelKeyImpl<?>> keys) {
        Path basePath = FMLPaths.GAMEDIR.get().resolve("debug_model_export").resolve("bbmodels");
        List<Exception> exceptions = new ArrayList<>();
        BBModelFormat.INSTANCE.createSerializer().ifPresent(serializer -> {
            try (serializer) {
                keys.forEach(key -> {
                    key.getModelData().ifPresent(content -> {
                        try {
                            serializer.writeToFile(
                                    basePath.resolve(key.getId().toString().replace(':', '/')).resolve("model.bbmodel").normalize(),
                                    content
                            );
                        } catch (IOException e) {
                            exceptions.add(new JsonParseException("Could not write model " + key.getId(), e));
                        }
                    });
                });
            } catch (Exception ex) {
                exceptions.add(ex);
            } finally {
                if (!exceptions.isEmpty()) {
                    AssertionError error = new AssertionError("Aggregate Exception");
                    exceptions.forEach(error::addSuppressed);
                    throw error;
                }
            }
        });
    }

    @SuppressWarnings("unchecked")
    static Function<EntityRendererProvider.Context, PlayerRenderer> playerRendererFactor(ModelKey<?> key) {
        return r -> new PlayerRenderer(r, false) {{
            this.model = (PlayerModel<AbstractClientPlayer>)key.createModel();
        }};
    }

    public static class Slot implements MsonModel {
        public Slot(ModelPart tree) {
            System.out.println(tree.getChild("test"));
        }

        @Override
        public void init(ModelView context) {
            assert context.getLocalValue("a_local", 0) == 1F;
            System.out.println(context.getLocalValue("a_local", 0));
        }
    }
}
