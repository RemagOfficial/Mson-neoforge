package com.minelittlepony.mson.api.model.biped;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;

import com.minelittlepony.mson.api.MsonModel;
import com.minelittlepony.mson.util.PartUtil;
import org.jetbrains.annotations.NotNull;

public class MsonPlayer<T extends LivingEntity>
    extends PlayerModel<T>
    implements MsonModel {

    protected ModelPart cape;
    protected ModelPart deadmsEars;

    private boolean empty;

    public MsonPlayer(ModelPart tree) {
        super(tree, false);
        cape = tree.getChild("cloak");
        deadmsEars = tree.getChild("ear");
        empty = tree.getAllParts().noneMatch(p -> !p.isEmpty());
    }

    @Override
    public @NotNull ModelPart getRandomModelPart(RandomSource random) {
        if (empty) {
            return PartUtil.EMPTY_PART;
        }
        return super.getRandomModelPart(random);
    }
}
