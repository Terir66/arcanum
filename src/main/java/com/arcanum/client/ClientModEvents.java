package com.arcanum.client;

import com.arcanum.Arcanum;
import com.arcanum.entity.CrystalGolem;
import com.arcanum.entity.GiantSpider;
import com.arcanum.entity.PinkHeadFox;
import com.arcanum.entity.WhiteManedCow;
import com.arcanum.particle.GlowParticle;
import com.arcanum.registry.ModEntities;
import com.arcanum.registry.ModParticles;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Arcanum.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private static final ResourceLocation GOLEM_TEXTURE =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/crystal_golem.png");
    private static final ResourceLocation COW_TEXTURE =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/white_maned_cow.png");
    private static final ResourceLocation FOX_TEXTURE =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/pink_head_fox.png");
    private static final ResourceLocation SPIDER_TEXTURE =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/giant_spider.png");
    private static final ResourceLocation SPIDER_EYES_TEXTURE =
            new ResourceLocation(Arcanum.MOD_ID, "textures/entity/giant_spider_eyes.png");

    private ClientModEvents() {
    }

    @SubscribeEvent
    public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.EMBER_SPARK.get(), sprites -> new GlowParticle.Provider(sprites, 1.0F, 0.55F, 0.15F));
        event.registerSpriteSet(ModParticles.FROST_SPARK.get(), sprites -> new GlowParticle.Provider(sprites, 0.55F, 0.88F, 1.0F));
        event.registerSpriteSet(ModParticles.ARCANE_SPARK.get(), sprites -> new GlowParticle.Provider(sprites, 0.68F, 0.42F, 1.0F));
        event.registerSpriteSet(ModParticles.VOID_SPARK.get(), sprites -> new GlowParticle.Provider(sprites, 0.80F, 0.25F, 1.0F));
        event.registerSpriteSet(ModParticles.VERDANT_SPARK.get(), sprites -> new GlowParticle.Provider(sprites, 0.45F, 1.0F, 0.55F));
        event.registerSpriteSet(ModParticles.TEMPEST_SPARK.get(), sprites -> new GlowParticle.Provider(sprites, 1.0F, 0.95F, 0.55F));
        event.registerSpriteSet(ModParticles.LUMEN_SPARK.get(), sprites -> new GlowParticle.Provider(sprites, 1.0F, 0.94F, 0.62F));
        event.registerSpriteSet(ModParticles.UMBRA_SPARK.get(), sprites -> new GlowParticle.Provider(sprites, 0.58F, 0.26F, 0.95F));
        event.registerSpriteSet(ModParticles.TERRA_SPARK.get(), sprites -> new GlowParticle.Provider(sprites, 0.86F, 0.66F, 0.36F));
    }

    @SubscribeEvent
    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(Keybinds.CYCLE_SPELL);
        event.register(Keybinds.PREV_SPELL);
        event.register(Keybinds.OPEN_GRIMOIRE);
        event.register(Keybinds.OPEN_TREE);
    }

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "mana_bar", ManaHudOverlay::render);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SPELL_PROJECTILE.get(), context -> new ThrownItemRenderer<>(context));
        event.registerEntityRenderer(ModEntities.MANA_WISP.get(), WispRenderer::new);
        event.registerEntityRenderer(ModEntities.VOID_STALKER.get(), StalkerRenderer::new);

        event.registerEntityRenderer(ModEntities.CRYSTAL_GOLEM.get(), context ->
                new MobRenderer<CrystalGolem, IronGolemModel<CrystalGolem>>(context,
                        new IronGolemModel<>(context.bakeLayer(ModelLayers.IRON_GOLEM)), 1.0F) {
                    @Override
                    public ResourceLocation getTextureLocation(CrystalGolem entity) {
                        return GOLEM_TEXTURE;
                    }
                });

        // --- Trial world mobs & bosses (3.0.0)
        event.registerEntityRenderer(ModEntities.WHITE_MANED_COW.get(), context ->
                new MobRenderer<WhiteManedCow, ManedCowModel>(context,
                        new ManedCowModel(ManedCowModel.createBodyLayer().bakeRoot()), 0.5F) {
                    @Override
                    public ResourceLocation getTextureLocation(WhiteManedCow entity) {
                        return COW_TEXTURE;
                    }
                });

        event.registerEntityRenderer(ModEntities.RED_HOUND.get(), RedHoundRenderer::new);

        event.registerEntityRenderer(ModEntities.PINK_HEAD_FOX.get(), context ->
                new MobRenderer<PinkHeadFox, FoxHeadModel>(context,
                        new FoxHeadModel(FoxHeadModel.createBodyLayer().bakeRoot()), 0.45F) {
                    @Override
                    public ResourceLocation getTextureLocation(PinkHeadFox entity) {
                        return FOX_TEXTURE;
                    }
                });

        event.registerEntityRenderer(ModEntities.RED_EVOKER.get(), RedEvokerRenderer::new);
        event.registerEntityRenderer(ModEntities.DOTTED_CREEPER.get(), DottedCreeperRenderer::new);

        event.registerEntityRenderer(ModEntities.GIANT_SPIDER.get(), context -> {
            SpiderModel<GiantSpider> model = new SpiderModel<>(context.bakeLayer(ModelLayers.SPIDER));
            // Swell the abdomen ("body1") and shift it a little backwards so it does not clip the thorax.
            ModelPart abdomen = model.root().getChild("body1");
            abdomen.xScale = 1.45F;
            abdomen.yScale = 1.35F;
            abdomen.zScale = 1.55F;
            abdomen.z += 2.5F;
            return new MobRenderer<GiantSpider, SpiderModel<GiantSpider>>(context, model, 0.9F) {
                {
                    this.addLayer(new EyesLayer<>(this) {
                        @Override
                        public RenderType renderType() {
                            return RenderType.eyes(SPIDER_EYES_TEXTURE);
                        }
                    });
                }

                @Override
                public ResourceLocation getTextureLocation(GiantSpider entity) {
                    return SPIDER_TEXTURE;
                }
            };
        });

        event.registerEntityRenderer(ModEntities.THREE_HEADED_DRAGON.get(), ThreeHeadedDragonRenderer::new);
        event.registerEntityRenderer(ModEntities.RED_RAVAGER.get(), RedRavagerRenderer::new);
        event.registerEntityRenderer(ModEntities.TWO_FORM_GHAST.get(), TwoFormGhastRenderer::new);
    }
}
