package com.arcanum.registry;

import com.arcanum.Arcanum;
import com.arcanum.block.ArcaneAltarBlockEntity;
import com.arcanum.block.IronMagnetBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Arcanum.MOD_ID);

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<ArcaneAltarBlockEntity>> ARCANE_ALTAR =
            BLOCK_ENTITIES.register("arcane_altar", () -> BlockEntityType.Builder
                    .of(ArcaneAltarBlockEntity::new, ModBlocks.ARCANE_ALTAR.get())
                    .build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<IronMagnetBlockEntity>> IRON_MAGNET =
            BLOCK_ENTITIES.register("iron_magnet", () -> BlockEntityType.Builder
                    .of(IronMagnetBlockEntity::new, ModBlocks.IRON_MAGNET_BLOCK.get())
                    .build(null));

    private ModBlockEntities() {
    }
}
