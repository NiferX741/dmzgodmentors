package com.niferx.dmzgodmentors.mentor;

import com.dragonminez.common.config.FormConfig;
import com.dragonminez.common.config.GeneralServerConfig;
import com.dragonminez.common.init.MainEffects;
import com.dragonminez.common.init.MainSounds;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.character.Character;
import com.dragonminez.common.stats.character.Cooldowns;
import com.dragonminez.common.util.GodRitualHelper;
import com.niferx.dmzgodmentors.DmzGodMentorsMod;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DmzGodMentorsMod.MOD_ID)
public final class MentorRitualService {
    private static final String CLONE = "dmzgodmentors_clone";
    private static final String OWNER = "dmzgodmentors_owner";
    private static final Map<UUID, Ritual> RITUALS = new HashMap<>();
    private static final Map<UUID, Integer> CHARGE = new HashMap<>();
    private static final Map<UUID, Long> FEEDBACK = new HashMap<>();

    private MentorRitualService() {
    }

    public static boolean isClone(Entity entity) {
        return entity != null && entity.getPersistentData().getBoolean(CLONE);
    }

    public static int neededDonors() {
        GeneralServerConfig.GodRitualConfig cfg = GodRitualHelper.config();
        int configured = cfg == null ? 5 : cfg.getRequiredDonors();
        return Mth.clamp(configured, 1, SaiyanMentors.ORDERED.size());
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        net.minecraft.server.MinecraftServer server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        GodFormMastery.ensure();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            BlueUnlock.tick(player);
            consider(player);
        }
        if (RITUALS.isEmpty()) {
            return;
        }
        GeneralServerConfig.GodRitualConfig cfg = GodRitualHelper.config();
        for (Ritual ritual : new ArrayList<>(RITUALS.values())) {
            tick(server, ritual, cfg);
        }
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (!isClone(entity) || event.getLevel().isClientSide()) {
            return;
        }
        CompoundTag data = entity.getPersistentData();
        if (!data.hasUUID(OWNER)) {
            event.setCanceled(true);
            return;
        }
        Ritual ritual = RITUALS.get(data.getUUID(OWNER));
        if (ritual == null || !ritual.cloneIds.contains(entity.getUUID())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            cancel(player, null);
        }
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            cancel(player, "message.dmzgodmentors.ritual.interrupted");
        }
    }

    @SubscribeEvent
    public static void onStop(ServerStoppedEvent event) {
        for (Ritual ritual : RITUALS.values()) {
            discardClones(ritual);
        }
        RITUALS.clear();
        CHARGE.clear();
        FEEDBACK.clear();
    }

    private static void consider(ServerPlayer player) {
        if (RITUALS.containsKey(player.getUUID())) {
            return;
        }
        if (com.dragonminez.server.events.players.GodRitualService.isParticipant(player)) {
            CHARGE.remove(player.getUUID());
            return;
        }
        boolean solo = RitualProgress.unlocked(player);
        if (!solo && MentorInvites.get(player).isEmpty()) {
            CHARGE.remove(player.getUUID());
            return;
        }
        StatsData data = StatsAccess.get(player);
        GeneralServerConfig.GodRitualConfig cfg = GodRitualHelper.config();
        if (data == null || cfg == null || !cfg.getEnabled()) {
            return;
        }
        if (!data.getStatus().isChargingKi()) {
            CHARGE.remove(player.getUUID());
            return;
        }
        Component problem = problem(player, data, cfg, solo);
        if (problem != null) {
            CHARGE.remove(player.getUUID());
            feedback(player, problem);
            return;
        }
        int ticks = CHARGE.merge(player.getUUID(), 1, Integer::sum);
        if (ticks == 1) {
            player.displayClientMessage(Component.translatable(solo
                    ? "message.dmzgodmentors.ritual.solo_charging"
                    : "message.dmzgodmentors.ritual.charging"), true);
        }
        if (ticks >= 20) {
            CHARGE.remove(player.getUUID());
            start(player, data, cfg, solo);
        }
    }

    private static Component problem(ServerPlayer player, StatsData data, GeneralServerConfig.GodRitualConfig cfg, boolean solo) {
        if (!GodRitualHelper.isSaiyan(data)) {
            return Component.translatable("message.dmzgodmentors.not_saiyan");
        }
        List<Component> forms = FormGate.missing(data);
        if (!forms.isEmpty()) {
            MutableComponent message = Component.translatable("message.dmzgodmentors.need_forms");
            for (Component form : forms) {
                message.append(" ").append(form);
            }
            return message;
        }
        if (GodRitualHelper.isActiveForm(data)) {
            return Component.translatable("message.dmzgodmentors.ritual.already");
        }
        if (!GodRitualHelper.isInAnyForm(data, cfg.getRecipientForms())) {
            return Component.translatable("message.dmzgodmentors.ritual.need_recipient");
        }
        if (!GodRitualHelper.isPureHeart(data)) {
            return Component.translatable("message.dmzgodmentors.ritual.impure");
        }
        if (data.getCooldowns().hasCooldown(Cooldowns.GOD_RITUAL)) {
            return Component.translatable("message.dmzgodmentors.ritual.cooldown");
        }
        if (data.getStatus().isFused() || data.getStatus().getFusionPartnerUUID() != null || !player.isAlive()) {
            return Component.translatable("message.dmzgodmentors.ritual.fused");
        }
        if (solo) {
            return null;
        }
        List<ResourceLocation> missing = MentorInvites.missing(player, neededDonors());
        if (!missing.isEmpty()) {
            MutableComponent names = Component.empty();
            for (int i = 0; i < missing.size(); i++) {
                if (i > 0) {
                    names.append(", ");
                }
                names.append(SaiyanMentors.name(missing.get(i)));
            }
            return Component.translatable("message.dmzgodmentors.ritual.need_mentors", names);
        }
        return null;
    }

    private static void start(ServerPlayer player, StatsData data, GeneralServerConfig.GodRitualConfig cfg, boolean solo) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        List<ResourceLocation> mentors = solo ? List.of() : MentorInvites.chosen(player, neededDonors());
        Vec3 center = player.position();
        Ritual ritual = new Ritual(player.getUUID(), center);
        RITUALS.put(player.getUUID(), ritual);
        double radius = cfg.getRingRadius();
        int count = mentors.size();
        for (int i = 0; i < count; i++) {
            double angle = i * (Math.PI * 2.0D / count);
            double toX = center.x + Math.cos(angle) * radius;
            double toZ = center.z + Math.sin(angle) * radius;
            double fromX = center.x + Math.cos(angle) * (radius + 6.0D);
            double fromZ = center.z + Math.sin(angle) * (radius + 6.0D);
            float yaw = (float) (Mth.atan2(-(center.x - toX), center.z - toZ) * (180.0D / Math.PI));
            Entity clone = spawnClone(level, ritual, mentors.get(i), player.getUUID(), fromX, center.y, fromZ, yaw);
            if (clone == null) {
                cancel(player, "message.dmzgodmentors.ritual.interrupted");
                return;
            }
            ritual.slots.add(new Slot(clone.getUUID(), fromX, center.y, fromZ, toX, center.y, toZ, yaw));
        }
        data.getStatus().setChargingKi(false);
        data.getStatus().setActionCharging(false);
        data.getResources().setActionCharge(0);
        StatsAccess.sync(player);
        level.playSound(null, center.x, center.y, center.z, MainSounds.AURA_START.get(), SoundSource.PLAYERS, 1.5F, 0.8F);
        player.displayClientMessage(Component.translatable(solo
                ? "message.dmzgodmentors.ritual.solo_begin"
                : "message.dmzgodmentors.ritual.begin"), true);
    }

    private static Entity spawnClone(ServerLevel level, Ritual ritual, ResourceLocation id, UUID owner, double x, double y, double z, float yaw) {
        EntityType<?> type = SaiyanMentors.type(id);
        if (type == null) {
            return null;
        }
        Entity entity = type.create(level);
        if (entity == null) {
            return null;
        }
        entity.moveTo(x, y, z, yaw, 0.0F);
        entity.setYHeadRot(yaw);
        entity.setInvulnerable(true);
        entity.setSilent(true);
        entity.setNoGravity(true);
        entity.noPhysics = true;
        if (entity instanceof Mob mob) {
            mob.setNoAi(true);
        }
        entity.setCustomName(SaiyanMentors.name(id));
        entity.setCustomNameVisible(true);
        entity.setGlowingTag(true);
        CompoundTag tag = entity.getPersistentData();
        tag.putBoolean(CLONE, true);
        tag.putUUID(OWNER, owner);
        ritual.cloneIds.add(entity.getUUID());
        if (!level.addFreshEntity(entity)) {
            ritual.cloneIds.remove(entity.getUUID());
            return null;
        }
        return entity;
    }

    private static void tick(net.minecraft.server.MinecraftServer server, Ritual ritual, GeneralServerConfig.GodRitualConfig cfg) {
        ServerPlayer player = server.getPlayerList().getPlayer(ritual.player);
        StatsData data = player == null ? null : StatsAccess.get(player);
        if (cfg == null || data == null || !player.isAlive() || !GodRitualHelper.isInAnyForm(data, cfg.getRecipientForms())) {
            if (player != null) {
                cancel(player, "message.dmzgodmentors.ritual.interrupted");
            } else {
                discardClones(ritual);
                RITUALS.remove(ritual.player);
            }
            return;
        }
        ServerLevel level = player.serverLevel();
        for (UUID id : ritual.cloneIds) {
            if (level.getEntity(id) == null) {
                cancel(player, "message.dmzgodmentors.ritual.interrupted");
                return;
            }
        }
        ritual.ticks++;
        switch (ritual.phase) {
            case GATHER -> gather(level, ritual);
            case CHANNEL -> channel(level, player, data, ritual, cfg);
            case ASCEND -> ascend(player, ritual, cfg);
            case SHELL -> shell(level, player, data, ritual, cfg);
        }
    }

    private static void gather(ServerLevel level, Ritual ritual) {
        float t = Math.min(1.0F, ritual.ticks / 20.0F);
        float eased = t * t * (3.0F - 2.0F * t);
        for (Slot slot : ritual.slots) {
            Entity entity = level.getEntity(slot.id);
            if (entity == null) {
                continue;
            }
            double x = Mth.lerp(eased, slot.fromX, slot.toX);
            double y = Mth.lerp(eased, slot.fromY, slot.toY);
            double z = Mth.lerp(eased, slot.fromZ, slot.toZ);
            place(entity, x, y, z, slot.yaw);
        }
        if (ritual.ticks >= 20) {
            ritual.phase = Phase.CHANNEL;
            ritual.ticks = 0;
        }
    }

    private static void channel(ServerLevel level, ServerPlayer player, StatsData data, Ritual ritual, GeneralServerConfig.GodRitualConfig cfg) {
        pin(level, ritual);
        pinPlayer(player, ritual.center.x, player.getY(), ritual.center.z);
        int channel = Math.max(1, cfg.getChannelTicks());
        if (ritual.ticks % 20 == 0 || ritual.ticks >= channel) {
            data.getResources().setActionCharge(Math.min(100, (int) Math.round(100.0D * ritual.ticks / channel)));
            StatsAccess.sync(player);
        }
        if (ritual.ticks % 5 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0D, player.getZ(), 4, 0.4D, 0.6D, 0.4D, 0.01D);
        }
        if (ritual.ticks >= channel) {
            ritual.phase = Phase.ASCEND;
            ritual.ticks = 0;
            ritual.liftFromY = player.getY();
            ritual.liftToY = player.getY() + clearance(player, cfg.getLiftHeight());
            level.playSound(null, player.getX(), player.getY(), player.getZ(), MainSounds.KI_EXPLOSION_CHARGE.get(), SoundSource.PLAYERS, 1.0F, 1.2F);
        }
    }

    private static void ascend(ServerPlayer player, Ritual ritual, GeneralServerConfig.GodRitualConfig cfg) {
        pin(player.serverLevel(), ritual);
        int lift = Math.max(1, cfg.getLiftTicks());
        float t = Math.min(1.0F, ritual.ticks / (float) lift);
        float eased = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
        double y = Mth.lerp(eased, ritual.liftFromY, ritual.liftToY);
        pinPlayer(player, ritual.center.x, y, ritual.center.z);
        if (ritual.ticks >= lift) {
            ritual.phase = Phase.SHELL;
            ritual.ticks = 0;
            StatsData data = StatsAccess.get(player);
            if (data != null) {
                data.getStatus().setGodRitualGlowStart(player.level().getGameTime());
                StatsAccess.sync(player);
            }
        }
    }

    private static void shell(ServerLevel level, ServerPlayer player, StatsData data, Ritual ritual, GeneralServerConfig.GodRitualConfig cfg) {
        pin(level, ritual);
        pinPlayer(player, ritual.center.x, ritual.liftToY, ritual.center.z);
        if (ritual.ticks < cfg.getGlowInTicks()) {
            return;
        }
        complete(player, data, ritual, cfg);
    }

    private static void complete(ServerPlayer player, StatsData data, Ritual ritual, GeneralServerConfig.GodRitualConfig cfg) {
        FormConfig.FormData form = GodRitualHelper.formData();
        RITUALS.remove(ritual.player);
        discardClones(ritual);
        if (form == null) {
            player.displayClientMessage(Component.translatable("message.dmzgodmentors.ritual.interrupted"), true);
            return;
        }
        Character character = data.getCharacter();
        if (!character.getFormsUsedBefore().getFormGroup(cfg.getGroupName()).contains(form.getName())) {
            character.getFormsUsedBefore().putForm(cfg.getGroupName(), form.getName());
        }
        float[] snapshot = data.snapshotMultiplierResources();
        character.clearPreviousFormRecord();
        character.setActiveForm(cfg.getGroupName(), form.getName());
        data.restoreMultiplierGains(player, snapshot);
        data.getStatus().setGodRitualTicks(cfg.getDurationTicks());
        data.getResources().setActionCharge(0);
        if (!player.hasEffect(MainEffects.TRANSFORMED.get())) {
            player.addEffect(new MobEffectInstance(MainEffects.TRANSFORMED.get(), -1, 0, false, false, true));
        }
        player.refreshDimensions();
        player.resetFallDistance();
        if (!data.getSkills().isSkillActive("fly")) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0, false, false, false));
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), MainSounds.FUSION.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), MainSounds.TRANSFORM_ON.get(), SoundSource.PLAYERS, 1.0F, 0.9F);
        player.displayClientMessage(Component.translatable("message.dmzgodmentors.ritual.transformed"), true);
        if (RitualProgress.get(player) < RitualProgress.REQUIRED) {
            int count = RitualProgress.increment(player);
            String key = count >= RitualProgress.REQUIRED
                    ? "message.dmzgodmentors.ritual.unlocked"
                    : "message.dmzgodmentors.ritual.progress";
            player.displayClientMessage(Component.translatable(key, count, RitualProgress.REQUIRED), false);
        }
        StatsAccess.sync(player);
    }

    private static void cancel(ServerPlayer player, String message) {
        CHARGE.remove(player.getUUID());
        Ritual ritual = RITUALS.remove(player.getUUID());
        if (ritual == null) {
            return;
        }
        discardClones(ritual);
        StatsData data = StatsAccess.get(player);
        if (data != null) {
            data.getResources().setActionCharge(0);
            data.getStatus().setGodRitualGlowStart(0L);
            StatsAccess.sync(player);
        }
        if (message != null) {
            player.displayClientMessage(Component.translatable(message), true);
        }
    }

    private static void discardClones(Ritual ritual) {
        net.minecraft.server.MinecraftServer server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        for (ServerLevel level : server.getAllLevels()) {
            Iterator<UUID> ids = ritual.cloneIds.iterator();
            while (ids.hasNext()) {
                Entity entity = level.getEntity(ids.next());
                if (entity != null) {
                    entity.discard();
                }
            }
        }
    }

    private static void pin(ServerLevel level, Ritual ritual) {
        for (Slot slot : ritual.slots) {
            Entity entity = level.getEntity(slot.id);
            if (entity != null) {
                place(entity, slot.toX, slot.toY, slot.toZ, slot.yaw);
            }
        }
    }

    private static void place(Entity entity, double x, double y, double z, float yaw) {
        entity.teleportTo(x, y, z);
        entity.setYRot(yaw);
        entity.setYHeadRot(yaw);
        entity.setDeltaMovement(Vec3.ZERO);
    }

    private static void pinPlayer(ServerPlayer player, double x, double y, double z) {
        player.connection.teleport(x, y, z, player.getYRot(), player.getXRot());
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0.0F;
    }

    private static double clearance(ServerPlayer player, double height) {
        double free = 0.0D;
        AABB box = player.getBoundingBox();
        for (double step = 0.25D; step <= height + 1.0E-4D; step += 0.25D) {
            if (!player.level().noCollision(player, box.move(0.0D, step, 0.0D))) {
                break;
            }
            free = step;
        }
        return free;
    }

    private static void feedback(ServerPlayer player, Component message) {
        long now = player.level().getGameTime();
        Long last = FEEDBACK.get(player.getUUID());
        if (last != null && now - last < 40L) {
            return;
        }
        FEEDBACK.put(player.getUUID(), now);
        player.displayClientMessage(message, true);
    }

    private enum Phase {
        GATHER, CHANNEL, ASCEND, SHELL
    }

    private static final class Ritual {
        private final UUID player;
        private final Vec3 center;
        private final List<UUID> cloneIds = new ArrayList<>();
        private final List<Slot> slots = new ArrayList<>();
        private Phase phase = Phase.GATHER;
        private int ticks;
        private double liftFromY;
        private double liftToY;

        private Ritual(UUID player, Vec3 center) {
            this.player = player;
            this.center = center;
        }
    }

    private record Slot(UUID id, double fromX, double fromY, double fromZ, double toX, double toY, double toZ, float yaw) {
    }
}
