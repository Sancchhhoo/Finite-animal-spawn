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

        // Все животные, в том числе из других модов, лежат в категории CREATURE.
        if (mob.getType().getCategory() != MobCategory.CREATURE) {
            return;
        }

        MobSpawnType type = event.getSpawnType();

        // Обычный периодический спавн в загруженных чанках — запрещаем.
        if (type == MobSpawnType.NATURAL) {
            event.setSpawnCancelled(true);
            return;
        }

        // Спавн при генерации нового чанка — единственный разрешённый.
        if (type == MobSpawnType.CHUNK_GENERATION) {
            BlockPos pos = mob.blockPosition();
            Holder<Biome> biome = event.getLevel().getBiome(pos);

            // Никаких животных в пустынях и океанах (кальмары — другая категория, их не трогаем).
            if (biome.is(BiomeTags.IS_OCEAN) || biome.is(Tags.Biomes.IS_DESERT)) {
                event.setSpawnCancelled(true);
                return;
            }

            // Животные не пропадают сами (кроме диких оцелотов).
            if (mob.getType() != EntityType.OCELOT) {
                mob.setPersistenceRequired();
            }
        }
    }
}
```

---

# NEOFORGE 1.21.1

## 6. `neoforge/settings.gradle`

```groovy
pluginManagement {
    repositories {
        gradlePluginPortal()
        maven { url = 'https://maven.neoforged.net/releases' }
    }
}

rootProject.name = 'finitespawn'
```

## 7. `neoforge/build.gradle`

```groovy
plugins {
    id 'java-library'
    id 'net.neoforged.moddev' version '2.0.141'
}

version = '1.0.0'
group = 'com.example.finitespawn'

base {
    archivesName = 'finitespawn-neoforge-1.21.1'
}

java.toolchain.languageVersion = JavaLanguageVersion.of(21)

neoForge {
    version = '21.1.259'

    mods {
        finitespawn {
            sourceSet sourceSets.main
        }
    }
}

tasks.withType(JavaCompile).configureEach {
    options.encoding = 'UTF-8'
}
```

## 8. `neoforge/src/main/resources/META-INF/neoforge.mods.toml`

```toml
modLoader="javafml"
loaderVersion="[1,)"
license="MIT"

[[mods]]
modId="finitespawn"
version="1.0.0"
displayName="Finite Spawn"
description='''Animals spawn only in newly generated chunks and never respawn (Better Than Wolves style).'''

[[dependencies.finitespawn]]
modId="neoforge"
type="required"
versionRange="[21.1,)"
ordering="NONE"
side="BOTH"

[[dependencies.finitespawn]]
modId="minecraft"
type="required"
versionRange="[1.21.1,1.22)"
ordering="NONE"
side="BOTH"
```

## 9. `neoforge/src/main/java/com/example/finitespawn/FiniteSpawn.java`

```java
package com.example.finitespawn;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

@Mod(FiniteSpawn.MODID)
public class FiniteSpawn {
    public static final String MODID = "finitespawn";

    public FiniteSpawn() {
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onFinalizeSpawn(FinalizeSpawnEvent event) {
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
```
