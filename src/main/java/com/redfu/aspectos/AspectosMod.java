package com.redfu.aspectos;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.Blocks;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import java.util.Comparator;
import java.util.List;

public class AspectosMod implements ModInitializer {
    public static final String MOD_ID = "aspectos";
    private record Drain(UUID attacker, UUID victim, long expiry) {}
    private record PoisonVisual(UUID victim, long expiry) {}
    private static final Map<UUID, Drain> DRAINS = new HashMap<>();
    private static final Map<UUID, PoisonVisual> POISONS = new HashMap<>();
    private record PendingStrike(UUID attacker, UUID target, int enchantLevel, int jump, long executeTick) {}
    private static final List<PendingStrike> PENDING_STRIKES = new ArrayList<>();
    public static net.minecraft.sounds.SoundEvent ELECTRIC_JUMP;
    public static final net.minecraft.core.particles.SimpleParticleType BLOOD_ORB =
            net.fabricmc.fabric.api.particle.v1.FabricParticleTypes.simple();
    public static final net.minecraft.core.particles.SimpleParticleType FLAME_ASPECT =
            net.fabricmc.fabric.api.particle.v1.FabricParticleTypes.simple();
    public static final net.minecraft.core.particles.SimpleParticleType ICE_CRYSTAL =
            net.fabricmc.fabric.api.particle.v1.FabricParticleTypes.simple();
    public static final net.minecraft.core.particles.SimpleParticleType POISON_SKULL =
            net.fabricmc.fabric.api.particle.v1.FabricParticleTypes.simple();

    @Override
    public void onInitialize() {
        Identifier jumpId = Identifier.fromNamespaceAndPath(MOD_ID, "electric_jump");
        net.minecraft.core.Registry.register(
                net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE,
                Identifier.fromNamespaceAndPath(MOD_ID, "blood_orb"), BLOOD_ORB);
        net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE,
                Identifier.fromNamespaceAndPath(MOD_ID, "flame_aspect"), FLAME_ASPECT);
        net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE,
                Identifier.fromNamespaceAndPath(MOD_ID, "ice_crystal"), ICE_CRYSTAL);
        net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE,
                Identifier.fromNamespaceAndPath(MOD_ID, "poison_skull"), POISON_SKULL);
        ELECTRIC_JUMP = net.minecraft.core.Registry.register(
                net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT, jumpId,
                net.minecraft.sounds.SoundEvent.createVariableRangeEvent(jumpId));
        // Animação na espada: partículas do aspecto ao redor da lâmina na mão.
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long now = server.getTickCount();
            // Elétrico: raio pulando de alvo em alvo, com som a cada pulo.
            PENDING_STRIKES.removeIf(strike -> {
                ServerPlayer attacker = server.getPlayerList().getPlayer(strike.attacker());
                if (attacker == null || !(attacker.level() instanceof ServerLevel level)) return true;
                if (level.getGameTime() < strike.executeTick()) return false;
                var entity = level.getEntity(strike.target());
                if (entity instanceof LivingEntity target && target.isAlive()) {
                    target.hurtServer(level, level.damageSources().magic(), 2.0F + strike.enchantLevel());
                    particles(level, target, ParticleTypes.ELECTRIC_SPARK, 20);
                    strikeVisual(level, target);
                    level.playSound(null, target.blockPosition(), ELECTRIC_JUMP,
                            net.minecraft.sounds.SoundSource.PLAYERS, 1.2F, 1.0F + strike.jump() * 0.2F);
                }
                return true;
            });
            // Sangue: dreno vampírico estilo Skyrim — orbes vermelhos espaçados
            // voando do alvo até o jogador + poça vermelha no chão.
            DRAINS.values().removeIf(drain -> {
                if (now > drain.expiry()) return true;
                ServerPlayer attacker = server.getPlayerList().getPlayer(drain.attacker());
                if (attacker == null || !(attacker.level() instanceof ServerLevel level)) return true;
                var victim = level.getEntity(drain.victim());
                if (!(victim instanceof LivingEntity living) || !living.isAlive()) return true;
                if (now % 4 == 0) {
                    Vec3 from = living.position().add(0, living.getBbHeight() * 0.65, 0);
                    Vec3 to = attacker.position().add(0, attacker.getBbHeight() * 0.65, 0);
                    for (int i = 0; i < 2; i++) {
                        double progress = ((now / 32.0) + i / 2.0) % 1.0;
                        Vec3 point = from.lerp(to, progress)
                                .add(0, Math.sin(progress * Math.PI) * 0.3, 0);
                        level.sendParticles(BLOOD_ORB,
                                point.x, point.y, point.z, 1, 0, 0, 0, 0);
                    }
                }
                if (now % 10 == 0) {
                    level.sendParticles(new DustParticleOptions(0xC51428, 1.4F),
                            living.getX(), living.getY() + 0.06, living.getZ(),
                            4, 0.55, 0.02, 0.55, 0);
                }
                return false;
            });
            // Veneno: caveirinhas verdes subindo do alvo.
            POISONS.values().removeIf(poison -> {
                if (now > poison.expiry()) return true;
                boolean alive = false;
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!(player.level() instanceof ServerLevel level)) continue;
                    var entity = level.getEntity(poison.victim());
                    if (entity instanceof LivingEntity living && living.isAlive()) {
                        alive = true;
                        if (now % 6 == 0) {
                            level.sendParticles(POISON_SKULL,
                                    living.getX(), living.getY() + living.getBbHeight() * 0.7, living.getZ(),
                                    3, 0.35, 0.45, 0.35, 0.02);
                        }
                        break;
                    }
                }
                return !alive;
            });
            // Livros de aspecto: capa e símbolo próprios via ITEM_MODEL.
            if (now % 20 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    var inventory = player.getInventory();
                    for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                        ItemStack stack = inventory.getItem(slot);
                        // Espada com aspecto: brilho colorido na própria lâmina.
                        String itemPath = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .getKey(stack.getItem()).getPath();
                        if (itemPath.endsWith("_sword")) {
                            var ench = stack.get(DataComponents.ENCHANTMENTS);
                            String bestAspect = null;
                            int bestLevel = 0;
                            if (ench != null) {
                                for (var holder : ench.keySet()) {
                                    var keyOpt = holder.unwrapKey();
                                    if (keyOpt.isPresent()
                                            && keyOpt.get().identifier().getNamespace().equals(MOD_ID)
                                            && ench.getLevel(holder) > bestLevel) {
                                        bestLevel = ench.getLevel(holder);
                                        bestAspect = keyOpt.get().identifier().getPath();
                                    }
                                }
                            }
                            if (bestAspect != null) {
                                String material = itemPath.substring(0, itemPath.length() - "_sword".length());
                                stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath(
                                        MOD_ID, material + "_" + bestAspect + "_sword_l" + Math.min(5, bestLevel)));
                                stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
                            } else {
                                Identifier current = stack.get(DataComponents.ITEM_MODEL);
                                if (current != null && current.getNamespace().equals(MOD_ID)
                                        && current.getPath().contains("_sword")) {
                                    stack.remove(DataComponents.ITEM_MODEL);
                                    stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
                                }
                            }
                            continue;
                        }
                        if (!stack.is(Items.ENCHANTED_BOOK)) continue;
                        var stored = stack.get(DataComponents.STORED_ENCHANTMENTS);
                        if (stored == null) continue;
                        for (var holder : stored.keySet()) {
                            holder.unwrapKey().ifPresent(key -> {
                                if (key.identifier().getNamespace().equals(MOD_ID)) {
                                    stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath(
                                            MOD_ID, key.identifier().getPath() + "_book"));
                                }
                            });
                        }
                    }
                }
            }
            if (now % 4 != 0) return;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                ItemStack weapon = player.getMainHandItem();
                if (weapon.isEmpty() || !(player.level() instanceof ServerLevel level)) continue;
                bladeParticles(level, player, weapon, "flame_aspect", FLAME_ASPECT);
                bladeParticles(level, player, weapon, "electric_aspect", ParticleTypes.ELECTRIC_SPARK);
                bladeParticles(level, player, weapon, "ice_aspect", ICE_CRYSTAL);
                bladeParticles(level, player, weapon, "blood_aspect", BLOOD_ORB);
                bladeParticles(level, player, weapon, "poison_aspect", POISON_SKULL);
            }
        });
        ServerLivingEntityEvents.AFTER_DAMAGE.register((victim, source, baseDamage, damageTaken, blocked) -> {
            if (blocked || !(victim.level() instanceof ServerLevel level)) return;
            if (!(source.getEntity() instanceof Player attacker) || !source.isDirect()) return;
            ItemStack weapon = source.getWeaponItem();
            if (weapon == null || weapon.isEmpty()) weapon = attacker.getMainHandItem();
            if (weapon.isEmpty()) return;

            int flame = levelOf(level, weapon, "flame_aspect");
            if (flame > 0) {
                victim.igniteForSeconds(4.0F + flame * 4.0F);
                particles(level, victim, FLAME_ASPECT, 14);
            }
            int electric = levelOf(level, weapon, "electric_aspect");
            if (electric > 0) chainLightning(level, attacker, victim, electric);
            int ice = levelOf(level, weapon, "ice_aspect");
            if (ice > 0) {
                victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40 + ice * 20, 10), attacker);
                victim.setTicksFrozen(Math.max(victim.getTicksFrozen(), 200 + ice * 60));
                particles(level, victim, ICE_CRYSTAL, 14);
                particles(level, victim, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), 30);
            }
            int blood = levelOf(level, weapon, "blood_aspect");
            if (blood > 0) {
                victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 60 + blood * 40, blood - 1), attacker);
                attacker.heal(0.5F * blood);
                particles(level, victim, ParticleTypes.DAMAGE_INDICATOR, 12);
                DRAINS.put(victim.getUUID(), new Drain(attacker.getUUID(), victim.getUUID(),
                        level.getGameTime() + 60 + blood * 20));
            }
            int poison = levelOf(level, weapon, "poison_aspect");
            if (poison > 0) {
                victim.addEffect(new MobEffectInstance(MobEffects.POISON, 80 + poison * 40, poison - 1), attacker);
                victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80 + poison * 40,
                        Math.min(poison - 1, 2)), attacker);
                particles(level, victim, ParticleTypes.HAPPY_VILLAGER, 14);
                POISONS.put(victim.getUUID(), new PoisonVisual(victim.getUUID(),
                        level.getGameTime() + 80 + poison * 40));
            }
        });
    }

    private static void bladeParticles(ServerLevel level, ServerPlayer player, ItemStack weapon,
                                       String name, ParticleOptions type) {
        int enchantLevel = levelOf(level, weapon, name);
        if (enchantLevel <= 0) return;
        Vec3 look = player.getLookAngle();
        Vec3 right = new Vec3(-look.z, 0, look.x).normalize();
        Vec3 blade = player.getEyePosition().add(look.scale(0.75)).add(right.scale(0.35)).add(0, -0.35, 0);
        level.sendParticles(type, blade.x, blade.y, blade.z, enchantLevel,
                0.28, 0.28, 0.28, 0.02);
    }

    private static int levelOf(ServerLevel level, ItemStack weapon, String name) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .get(Identifier.fromNamespaceAndPath(MOD_ID, name))
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, weapon))
                .orElse(0);
    }

    private static void chainLightning(ServerLevel level, Player attacker, LivingEntity first, int enchantLevel) {
        particles(level, first, ParticleTypes.ELECTRIC_SPARK, 20);
        strikeVisual(level, first);
        level.playSound(null, first.blockPosition(), ELECTRIC_JUMP,
                net.minecraft.sounds.SoundSource.PLAYERS, 1.2F, 1.0F);
        AABB area = first.getBoundingBox().inflate(6.0);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != first && entity != attacker && entity.isAlive());
        targets.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(first)));
        int extraTargets = enchantLevel;
        int jump = 1;
        for (LivingEntity target : targets) {
            if (extraTargets-- <= 0) break;
            PENDING_STRIKES.add(new PendingStrike(attacker.getUUID(), target.getUUID(),
                    enchantLevel, jump, level.getGameTime() + jump * 4L));
            jump++;
        }
    }

    private static void strikeVisual(ServerLevel level, LivingEntity target) {
        LightningBolt bolt = new LightningBolt(EntityTypes.LIGHTNING_BOLT, level);
        bolt.setVisualOnly(true);
        bolt.setPos(target.getX(), target.getY(), target.getZ());
        level.addFreshEntity(bolt);
    }

    private static void particles(ServerLevel level, LivingEntity entity, ParticleOptions type, int count) {
        level.sendParticles(type, entity.getX(), entity.getY() + entity.getBbHeight() * 0.6,
                entity.getZ(), count, 0.35, 0.5, 0.35, 0.05);
    }
}
