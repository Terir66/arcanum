package com.arcanum.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * Soft glow mote used by every spell and by the Mana Rain. The 16x16 white sprite is tinted
 * per spell colour, spins gently and fades in over the first few ticks before shrinking away.
 */
public class GlowParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private final float startSize;
    private final float spin;

    protected GlowParticle(ClientLevel level, double x, double y, double z,
                           double vx, double vy, double vz,
                           SpriteSet sprites, float red, float green, float blue) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D);
        this.sprites = sprites;
        this.friction = 0.93F;
        this.gravity = 0.0F;
        this.lifetime = 10 + level.random.nextInt(12);
        this.xd = vx + (level.random.nextDouble() - 0.5D) * 0.035D;
        this.yd = vy + (level.random.nextDouble() - 0.5D) * 0.035D;
        this.zd = vz + (level.random.nextDouble() - 0.5D) * 0.035D;
        this.quadSize = 0.2F + level.random.nextFloat() * 0.22F;
        this.startSize = this.quadSize;
        this.roll = level.random.nextFloat() * ((float) Math.PI * 2.0F);
        this.oRoll = this.roll;
        this.spin = (level.random.nextBoolean() ? 1.0F : -1.0F) * (0.05F + level.random.nextFloat() * 0.09F);
        this.setColor(red, green, blue);
        this.setAlpha(0.0F);
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        this.oRoll = this.roll;
        this.roll += this.spin;
        super.tick();
        this.setSpriteFromAge(sprites);
        float life = 1.0F - (float) this.age / (float) this.lifetime;
        float fadeIn = Math.min(1.0F, (this.age + 1) / 3.0F);
        this.setAlpha(Math.max(0.0F, Math.min(1.0F, life * 1.15F)) * fadeIn);
        this.quadSize = startSize * (0.4F + 0.6F * life);
    }

    @Override
    public int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites, float red, float green, float blue) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double vx, double vy, double vz) {
            return new GlowParticle(level, x, y, z, vx, vy, vz, sprites, red, green, blue);
        }
    }
}
