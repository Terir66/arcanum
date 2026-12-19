package com.arcanum.block;

import com.arcanum.registry.ModBlockEntities;
import com.arcanum.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/**
 * Server-side logic of the Iron Magnet block. Every few ticks every dropped item made of iron
 * inside the magnet's range gets a velocity kick towards the block centre.
 */
public class IronMagnetBlockEntity extends BlockEntity {
    private static final int INTERVAL = 4;
    private static final TagKey<Item> FORGE_IRON_INGOTS = TagKey.create(Registries.ITEM, new ResourceLocation("forge", "ingots/iron"));
    private static final TagKey<Item> FORGE_IRON_NUGGETS = TagKey.create(Registries.ITEM, new ResourceLocation("forge", "nuggets/iron"));
    private static final TagKey<Item> FORGE_IRON_BLOCKS = TagKey.create(Registries.ITEM, new ResourceLocation("forge", "storage_blocks/iron"));
    private static final TagKey<Item> FORGE_IRON_ORES = TagKey.create(Registries.ITEM, new ResourceLocation("forge", "ores/iron"));
    private static final TagKey<Item> FORGE_RAW_IRON = TagKey.create(Registries.ITEM, new ResourceLocation("forge", "raw_materials/iron"));
    private static final Set<Item> IRON_ITEMS = Set.of(
            Items.IRON_INGOT, Items.IRON_NUGGET, Items.IRON_BLOCK, Items.RAW_IRON, Items.RAW_IRON_BLOCK,
            Items.IRON_ORE, Items.DEEPSLATE_IRON_ORE, Items.SHEARS, Items.FLINT_AND_STEEL, Items.BUCKET,
            Items.COMPASS, Items.RECOVERY_COMPASS, Items.ANVIL, Items.CHIPPED_ANVIL, Items.DAMAGED_ANVIL,
            Items.IRON_BARS, Items.IRON_DOOR, Items.IRON_TRAPDOOR, Items.HEAVY_WEIGHTED_PRESSURE_PLATE,
            Items.HOPPER, Items.MINECART, Items.CHEST_MINECART, Items.HOPPER_MINECART, Items.FURNACE_MINECART,
            Items.RAIL, Items.DETECTOR_RAIL, Items.ACTIVATOR_RAIL, Items.POWERED_RAIL,
            Items.IRON_HORSE_ARMOR, Items.STONECUTTER, Items.GRINDSTONE, Items.LODESTONE, Items.CROSSBOW,
            Items.SHIELD, Items.SMITHING_TABLE, Items.BLAST_FURNACE, Items.CAULDRON, Items.IRON_CHESTPLATE,
            Items.IRON_LEGGINGS, Items.IRON_BOOTS, Items.IRON_HELMET, Items.IRON_SWORD, Items.IRON_PICKAXE,
            Items.IRON_AXE, Items.IRON_SHOVEL, Items.IRON_HOE
    );

    private int ticker;

    public IronMagnetBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.IRON_MAGNET.get(), pos, state);
    }

    /** Returns true when the stack is made of iron and should be attracted by the magnet. */
    public static boolean isIron(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        if (IRON_ITEMS.contains(item)) {
            return true;
        }
        if (stack.is(FORGE_IRON_INGOTS) || stack.is(FORGE_IRON_NUGGETS) || stack.is(FORGE_IRON_BLOCKS)
                || stack.is(FORGE_IRON_ORES) || stack.is(FORGE_RAW_IRON)) {
            return true;
        }
        if (item instanceof TieredItem tiered && tiered.getTier() == Tiers.IRON) {
            return true;
        }
        return item instanceof ArmorItem armor && armor.getMaterial() == ArmorMaterials.IRON;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, IronMagnetBlockEntity be) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        if (be.ticker++ % INTERVAL != 0) {
            return;
        }
        Vec3 center = Vec3.atCenterOf(pos);
        double range = IronMagnetBlock.RANGE;
        AABB area = new AABB(pos).inflate(range);
        boolean sparkle = false;
        for (ItemEntity item : server.getEntitiesOfClass(ItemEntity.class, area, e -> e.isAlive() && isIron(e.getItem()))) {
            Vec3 delta = center.subtract(item.position());
            double dist = delta.length();
            if (dist > range || dist < 0.05D) {
                continue;
            }
            if (dist < 1.35D) {
                // Close enough: slow down so the item settles against the block instead of orbiting.
                item.setDeltaMovement(item.getDeltaMovement().scale(0.45D));
                continue;
            }
            Vec3 dir = delta.scale(1.0D / dist);
            double speed = 0.14D + 0.07D * (1.0D - dist / range);
            item.setDeltaMovement(item.getDeltaMovement().scale(0.45D).add(dir.scale(speed)));
            item.hurtMarked = true;
            item.hasImpulse = true;
            sparkle = true;
        }
        if (sparkle && server.random.nextInt(3) == 0) {
            server.sendParticles(ModParticles.FROST_SPARK.get(), center.x, center.y + 0.1D, center.z,
                    2, 0.5D, 0.3D, 0.5D, 0.02D);
        }
    }
}
