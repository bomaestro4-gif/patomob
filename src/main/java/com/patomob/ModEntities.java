package com.patomob;

import com.patomob.entity.DuckEntity;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;

public class ModEntities {
    public static final EntityType<DuckEntity> DUCK = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(PatoMob.MOD_ID, "duck"),
            EntityType.Builder.create(DuckEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.8f, 1.2f)
                    .maxTrackingRange(8)
                    .build("duck"));

    public static final Item DUCK_SPAWN_EGG = Registry.register(
            Registries.ITEM,
            Identifier.of(PatoMob.MOD_ID, "duck_spawn_egg"),
            new SpawnEggItem(DUCK, 0x1F7A4D, 0xE8A21E, new Item.Settings()));

    public static void register() {
        FabricDefaultAttributeRegistry.register(DUCK, DuckEntity.createDuckAttributes());

        SpawnRestriction.register(DUCK, SpawnLocationTypes.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark);

        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(),
                SpawnGroup.MONSTER, DUCK, 15, 1, 2);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS)
                .register(entries -> entries.add(DUCK_SPAWN_EGG));
    }
}
