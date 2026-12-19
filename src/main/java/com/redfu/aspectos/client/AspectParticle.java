package com.redfu.aspectos.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;

public class AspectParticle extends SimpleAnimatedParticle {
    private final float baseSize;

    public AspectParticle(ClientLevel level, double x, double y, double z,
                          double xd, double yd, double zd, SpriteSet sprites,
                          float size, int lifetime) {
        super(level, x, y, z, sprites, size);
        this.baseSize = size;
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.lifetime = lifetime;
        this.gravity = 0.0F;
        this.friction = 0.92F;
        this.hasPhysics = false;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        float progress = (float) this.age / (float) this.lifetime;
        this.quadSize = this.baseSize * (1.0F + 0.15F * (float) Math.sin(this.age * 0.7));
        this.setAlpha(Math.max(0.0F, 0.85F * (1.0F - progress * progress)));
    }
}
