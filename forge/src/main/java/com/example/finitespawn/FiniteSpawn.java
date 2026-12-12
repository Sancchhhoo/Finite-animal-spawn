package com.example.finitespawn;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod(FiniteSpawn.MODID)
public class FiniteSpawn {
    public static final String MODID = "finitespawn";

    public FiniteSpawn() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        Mob mob = event.getEntity();

        if (mob.getType().getCategory() != MobCategory.CREATURE) {
            return;
        }

        MobSpawnType type = event.getSpawnType();

        if (type == MobSpawnType.NATURAL) {
            event.setSpawnCancelled(true);
            return;
        }

        if (type == MobSpawnType.CHUNK_GENERATION) {
            BlockPos pos = mob.blockPosition();
            Holder<Biome> biome = event.getLevel().getBiome(pos);

            if (biome.is(BiomeTags.IS_OCEAN) || biome.is(Tags.Biomes.IS_DESERT)) {
                event.setSpawnCancelled(true);
                return;
            }

            if (mob.getType() != EntityType.OCELOT) {
                mob.setPersistenceRequired();
            }
        }
    }
}
