package com.arcanum.registry;

import com.arcanum.Arcanum;
import com.arcanum.entity.CrystalGolem;
import com.arcanum.entity.DottedCreeper;
import com.arcanum.entity.GiantSpider;
import com.arcanum.entity.ManaWisp;
import com.arcanum.entity.PinkHeadFox;
import com.arcanum.entity.RedEvoker;
import com.arcanum.entity.RedHound;
import com.arcanum.entity.RedRavager;
import com.arcanum.entity.ThreeHeadedDragon;
import com.arcanum.entity.TwoFormGhast;
import com.arcanum.entity.VoidStalker;
import com.arcanum.entity.WhiteManedCow;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Arcanum.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntityEvents {
    private ModEntityEvents() {
    }

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.MANA_WISP.get(), ManaWisp.createAttributes().build());
        event.put(ModEntities.CRYSTAL_GOLEM.get(), CrystalGolem.createAttributes().build());
        event.put(ModEntities.VOID_STALKER.get(), VoidStalker.createAttributes().build());
        event.put(ModEntities.WHITE_MANED_COW.get(), WhiteManedCow.createAttributes().build());
        event.put(ModEntities.RED_HOUND.get(), RedHound.createAttributes().build());
        event.put(ModEntities.PINK_HEAD_FOX.get(), PinkHeadFox.createAttributes().build());
        event.put(ModEntities.RED_EVOKER.get(), RedEvoker.createAttributes().build());
        event.put(ModEntities.DOTTED_CREEPER.get(), DottedCreeper.createAttributes().build());
        event.put(ModEntities.GIANT_SPIDER.get(), GiantSpider.createAttributes().build());
        event.put(ModEntities.THREE_HEADED_DRAGON.get(), ThreeHeadedDragon.createAttributes().build());
        event.put(ModEntities.RED_RAVAGER.get(), RedRavager.createAttributes().build());
        event.put(ModEntities.TWO_FORM_GHAST.get(), TwoFormGhast.createAttributes().build());
    }

    @SubscribeEvent
    public static void onSpawnPlacement(SpawnPlacementRegisterEvent event) {
        event.register(ModEntities.MANA_WISP.get(), SpawnPlacements.Type.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> true,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.CRYSTAL_GOLEM.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.VOID_STALKER.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);

        // Gentle animals of the trial worlds: any solid surface with enough light.
        event.register(ModEntities.WHITE_MANED_COW.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getRawBrightness(pos, 0) > 8
                        && level.getBlockState(pos.below()).isSolidRender(level, pos.below()),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.PINK_HEAD_FOX.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getRawBrightness(pos, 0) > 8
                        && level.getBlockState(pos.below()).isSolidRender(level, pos.below()),
                SpawnPlacementRegisterEvent.Operation.REPLACE);

        // Hostile mobs.
        event.register(ModEntities.RED_HOUND.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> Monster.isDarkEnoughToSpawn(level, pos, random)
                        && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.RED_EVOKER.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.DOTTED_CREEPER.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.GIANT_SPIDER.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.RED_RAVAGER.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.TWO_FORM_GHAST.get(), SpawnPlacements.Type.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> Monster.isDarkEnoughToSpawn(level, pos, random)
                        && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.THREE_HEADED_DRAGON.get(), SpawnPlacements.Type.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> true,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
