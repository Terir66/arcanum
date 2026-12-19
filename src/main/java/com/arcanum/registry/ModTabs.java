package com.arcanum.registry;

import com.arcanum.Arcanum;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Arcanum.MOD_ID);

    public static final RegistryObject<CreativeModeTab> ARCANUM = TABS.register("arcanum", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.arcanum"))
            .icon(() -> new ItemStack(ModItems.ARCANIC_CRYSTAL.get()))
            .displayItems((params, output) -> ModItems.TAB_ITEMS.forEach(ro -> output.accept(ro.get())))
            .build());

    private ModTabs() {
    }
}
