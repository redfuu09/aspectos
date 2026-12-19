package com.redfu.aspectos.client;

import com.redfu.aspectos.AspectosMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;

public class AspectosClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ParticleProviderRegistry.getInstance().register(AspectosMod.BLOOD_ORB,
                sprites -> (options, level, x, y, z, xd, yd, zd, random) ->
                        new BloodOrbParticle(level, x, y, z, xd, yd, zd, sprites));
        ParticleProviderRegistry.getInstance().register(AspectosMod.FLAME_ASPECT,
                sprites -> (options, level, x, y, z, xd, yd, zd, random) ->
                        new AspectParticle(level, x, y, z, xd, yd + 0.03, zd, sprites, 0.06F, 14));
        ParticleProviderRegistry.getInstance().register(AspectosMod.ICE_CRYSTAL,
                sprites -> (options, level, x, y, z, xd, yd, zd, random) ->
                        new AspectParticle(level, x, y, z, xd, yd - 0.01, zd, sprites, 0.055F, 16));
        ParticleProviderRegistry.getInstance().register(AspectosMod.POISON_SKULL,
                sprites -> (options, level, x, y, z, xd, yd, zd, random) ->
                        new AspectParticle(level, x, y, z, xd, yd + 0.025, zd, sprites, 0.045F, 18));
    }
}
