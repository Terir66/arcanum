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
import com.arcanum.spell.SpellProjectile;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Arcanum.MOD_ID);

    public static final RegistryObject<EntityType<SpellProjectile>> SPELL_PROJECTILE = ENTITIES.register("spell_projectile",
            () -> EntityType.Builder.<SpellProjectile>of(SpellProjectile::new, MobCategory.MISC)
                    .sized(0.45F, 0.45F)
                    .clientTrackingRange(6)
                    .updateInterval(5)
                    .build("arcanum:spell_projectile"));

    public static final RegistryObject<EntityType<ManaWisp>> MANA_WISP = ENTITIES.register("mana_wisp",
            () -> EntityType.Builder.of(ManaWisp::new, MobCategory.MONSTER)
                    .sized(0.6F, 0.8F)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build("arcanum:mana_wisp"));

    public static final RegistryObject<EntityType<CrystalGolem>> CRYSTAL_GOLEM = ENTITIES.register("crystal_golem",
            () -> EntityType.Builder.of(CrystalGolem::new, MobCategory.MONSTER)
                    .sized(1.4F, 2.7F)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build("arcanum:crystal_golem"));

    public static final RegistryObject<EntityType<VoidStalker>> VOID_STALKER = ENTITIES.register("void_stalker",
            () -> EntityType.Builder.of(VoidStalker::new, MobCategory.MONSTER)
                    .sized(0.6F, 2.9F)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build("arcanum:void_stalker"));

    // --- Trial world mobs (3.0.0)
    public static final RegistryObject<EntityType<WhiteManedCow>> WHITE_MANED_COW = ENTITIES.register("white_maned_cow",
            () -> EntityType.Builder.of(WhiteManedCow::new, MobCategory.CREATURE)
                    .sized(0.9F, 1.4F)
                    .clientTrackingRange(10)
                    .build("arcanum:white_maned_cow"));

    public static final RegistryObject<EntityType<RedHound>> RED_HOUND = ENTITIES.register("red_hound",
            () -> EntityType.Builder.of(RedHound::new, MobCategory.MONSTER)
                    .sized(0.6F, 0.85F)
                    .clientTrackingRange(8)
                    .build("arcanum:red_hound"));

    public static final RegistryObject<EntityType<PinkHeadFox>> PINK_HEAD_FOX = ENTITIES.register("pink_head_fox",
            () -> EntityType.Builder.of(PinkHeadFox::new, MobCategory.CREATURE)
                    .sized(0.7F, 0.6F)
                    .clientTrackingRange(8)
                    .build("arcanum:pink_head_fox"));

    public static final RegistryObject<EntityType<RedEvoker>> RED_EVOKER = ENTITIES.register("red_evoker",
            () -> EntityType.Builder.of(RedEvoker::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build("arcanum:red_evoker"));

    public static final RegistryObject<EntityType<DottedCreeper>> DOTTED_CREEPER = ENTITIES.register("dotted_creeper",
            () -> EntityType.Builder.of(DottedCreeper::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.7F)
                    .clientTrackingRange(8)
                    .build("arcanum:dotted_creeper"));

    public static final RegistryObject<EntityType<GiantSpider>> GIANT_SPIDER = ENTITIES.register("giant_spider",
            () -> EntityType.Builder.of(GiantSpider::new, MobCategory.MONSTER)
                    .sized(1.4F, 0.9F)
                    .clientTrackingRange(8)
                    .build("arcanum:giant_spider"));

    // --- Trial world bosses (3.0.0)
    public static final RegistryObject<EntityType<ThreeHeadedDragon>> THREE_HEADED_DRAGON = ENTITIES.register("three_headed_dragon",
            () -> EntityType.Builder.of(ThreeHeadedDragon::new, MobCategory.MONSTER)
                    .sized(16.0F, 8.0F)
                    .clientTrackingRange(10)
                    .build("arcanum:three_headed_dragon"));

    public static final RegistryObject<EntityType<RedRavager>> RED_RAVAGER = ENTITIES.register("red_ravager",
            () -> EntityType.Builder.of(RedRavager::new, MobCategory.MONSTER)
                    .sized(1.95F, 2.2F)
                    .clientTrackingRange(10)
                    .build("arcanum:red_ravager"));

    public static final RegistryObject<EntityType<TwoFormGhast>> TWO_FORM_GHAST = ENTITIES.register("two_form_ghast",
            () -> EntityType.Builder.of(TwoFormGhast::new, MobCategory.MONSTER)
                    .sized(4.0F, 4.0F)
                    .clientTrackingRange(10)
                    .build("arcanum:two_form_ghast"));

    private ModEntities() {
    }
}
