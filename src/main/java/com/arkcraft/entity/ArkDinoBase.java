package com.arkcraft.entity;

import com.arkcraft.block.ArkBerryBushBlock;
import com.arkcraft.item.ArkConsumableItem;
import com.arkcraft.item.DinoSaddleItem;
import com.arkcraft.menu.DinoInventoryMenu;
import com.arkcraft.network.ModNetwork;
import com.arkcraft.registry.ModItems;
import com.arkcraft.survivor.SurvivorCapability;
import com.arkcraft.survivor.WeightSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public abstract class ArkDinoBase extends PathfinderMob implements PlayerRideableJumping, ContainerListener, MenuProvider {
    private static final EntityDataAccessor<Integer> DATA_DINO_LEVEL =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FEMALE =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_COLOR_VARIANT =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_TORPOR =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_MAX_TORPOR =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_UNCONSCIOUS =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_TAMING_PROGRESS =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TAMING_EFFECTIVENESS =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_TAMED =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER_UUID =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> DATA_SADDLED =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_DINO_STAMINA =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_STANCE =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.INT); // 0=Passive, 1=Neutral, 2=Aggressive
    private static final EntityDataAccessor<Integer> DATA_ORDER =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.INT); // 0=Follow, 1=Stay, 2=Wander
    private static final EntityDataAccessor<Integer> DATA_BOLA_TICKS =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ATTACK_ANIM =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ROAR_ANIM =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FLYING =
            SynchedEntityData.defineId(ArkDinoBase.class, EntityDataSerializers.BOOLEAN);

    private static final UUID LEVEL_HP_UUID = UUID.fromString("7d3a9100-44c2-48bc-a101-000000000101");
    private static final UUID LEVEL_DMG_UUID = UUID.fromString("7d3a9100-44c2-48bc-a101-000000000102");

    public static final int INV_SIZE = 13; // Slot 0 = Saddle, Slots 1..12 = Cargo / Taming Food
    protected final SimpleContainer dinoInventory = new SimpleContainer(INV_SIZE);

    // Over-time torpor injection (from Tranq Arrows / Darts / Narcotics)
    private float pendingTorpor = 0.0f;
    private int pendingTorporTicks = 0;
    @Nullable
    private UUID lastTorporAttacker = null;

    // Tamed dino progression
    private int dinoXp = 0;
    private int dinoStatPoints = 0;
    private int bonusHpLevels = 0;
    private int bonusStaminaLevels = 0;
    private int bonusWeightLevels = 0;
    private int bonusMeleeLevels = 0;
    private int tamingEatTimer = 60;
    private int pendingJumpPower = 0;
    private int abilityCooldown = 0;

    protected ArkDinoBase(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.dinoInventory.addListener(this);
        this.setMaxUpStep(1.25F);
    }

    public abstract String getSpeciesId();
    public abstract boolean isHerbivore();
    public abstract boolean canBeRidden();
    public abstract boolean canBeBolaRooted();
    public abstract float getBaseTorpor();
    public abstract float getTorporDecayPerSecond();
    public abstract float getBaseCarryWeight();

    public boolean canFlyMount() {
        return false;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_DINO_LEVEL, 5);
        this.entityData.define(DATA_FEMALE, false);
        this.entityData.define(DATA_COLOR_VARIANT, 0);
        this.entityData.define(DATA_TORPOR, 0.0f);
        this.entityData.define(DATA_MAX_TORPOR, getBaseTorpor());
        this.entityData.define(DATA_UNCONSCIOUS, false);
        this.entityData.define(DATA_TAMING_PROGRESS, 0.0f);
        this.entityData.define(DATA_TAMING_EFFECTIVENESS, 100.0f);
        this.entityData.define(DATA_TAMED, false);
        this.entityData.define(DATA_OWNER_UUID, Optional.empty());
        this.entityData.define(DATA_SADDLED, false);
        this.entityData.define(DATA_DINO_STAMINA, 100.0f);
        this.entityData.define(DATA_STANCE, 1);
        this.entityData.define(DATA_ORDER, 0);
        this.entityData.define(DATA_BOLA_TICKS, 0);
        this.entityData.define(DATA_ATTACK_ANIM, 0);
        this.entityData.define(DATA_ROAR_ANIM, 0);
        this.entityData.define(DATA_FLYING, false);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData spawnData,
                                        @Nullable CompoundTag dataTag) {
        SpawnGroupData group = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        // Authentic ARK level curve: multiples of 5 from 5..150 weighted toward lower-mid levels
        int roll = this.random.nextInt(100);
        int step;
        if (roll < 50) step = 1 + this.random.nextInt(8);         // Lv 5..40
        else if (roll < 82) step = 9 + this.random.nextInt(10);   // Lv 45..90
        else if (roll < 96) step = 19 + this.random.nextInt(8);   // Lv 95..130
        else step = 27 + this.random.nextInt(4);                  // Lv 135..150

        setDinoLevel(step * 5);
        this.entityData.set(DATA_FEMALE, this.random.nextBoolean());
        this.entityData.set(DATA_COLOR_VARIANT, this.random.nextInt(3));
        recalculateScaledStats(true);
        return group;
    }

    public void recalculateScaledStats(boolean healFull) {
        int lvl = getDinoLevel();
        float maxTorp = getBaseTorpor() * (1.0f + (lvl - 1) * 0.055f);
        this.entityData.set(DATA_MAX_TORPOR, maxTorp);

        AttributeInstance hpAttr = this.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.removeModifier(LEVEL_HP_UUID);
            double mult = (lvl - 1) * 0.04D + bonusHpLevels * 0.10D;
            hpAttr.addPermanentModifier(new AttributeModifier(
                    LEVEL_HP_UUID, "ark_dino_level_hp", mult, AttributeModifier.Operation.MULTIPLY_BASE));
            if (healFull) {
                this.setHealth(this.getMaxHealth());
            }
        }

        AttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmgAttr != null) {
            dmgAttr.removeModifier(LEVEL_DMG_UUID);
            double mult = (lvl - 1) * 0.025D + bonusMeleeLevels * 0.08D;
            dmgAttr.addPermanentModifier(new AttributeModifier(
                    LEVEL_DMG_UUID, "ark_dino_level_dmg", mult, AttributeModifier.Operation.MULTIPLY_BASE));
        }

        if (healFull) {
            setDinoStamina(getMaxDinoStamina());
        }
    }

    public int getDinoLevel() { return this.entityData.get(DATA_DINO_LEVEL); }
    public void setDinoLevel(int lvl) { this.entityData.set(DATA_DINO_LEVEL, Math.max(1, lvl)); }

    public boolean isFemale() { return this.entityData.get(DATA_FEMALE); }
    public int getColorVariant() { return this.entityData.get(DATA_COLOR_VARIANT); }

    public float getTorpor() { return this.entityData.get(DATA_TORPOR); }
    public float getMaxTorpor() { return Math.max(10.0f, this.entityData.get(DATA_MAX_TORPOR)); }
    public boolean isUnconscious() { return this.entityData.get(DATA_UNCONSCIOUS); }

    public float getTamingProgress() { return this.entityData.get(DATA_TAMING_PROGRESS); }
    public float getTamingEffectiveness() { return this.entityData.get(DATA_TAMING_EFFECTIVENESS); }
    public boolean isTamed() { return this.entityData.get(DATA_TAMED); }

    @Nullable
    public UUID getOwnerUUID() { return this.entityData.get(DATA_OWNER_UUID).orElse(null); }
    public void setOwnerUUID(@Nullable UUID uuid) { this.entityData.set(DATA_OWNER_UUID, Optional.ofNullable(uuid)); }

    public boolean isOwnedBy(LivingEntity entity) {
        return entity != null && entity.getUUID().equals(getOwnerUUID());
    }

    @Nullable
    public Player getOwnerPlayer() {
        UUID id = getOwnerUUID();
        return id != null ? this.level().getPlayerByUUID(id) : null;
    }

    public boolean hasSaddle() { return this.entityData.get(DATA_SADDLED); }

    public float getDinoStamina() { return this.entityData.get(DATA_DINO_STAMINA); }
    public float getMaxDinoStamina() { return 100.0f + bonusStaminaLevels * 25.0f; }
    public void setDinoStamina(float s) { this.entityData.set(DATA_DINO_STAMINA, Mth.clamp(s, 0.0f, getMaxDinoStamina())); }

    public float getMaxCarryWeight() { return getBaseCarryWeight() + (getDinoLevel() - 1) * 2.5f + bonusWeightLevels * 35.0f; }
    public float getCurrentCargoWeight() {
        float w = 0.0f;
        for (int i = 0; i < dinoInventory.getContainerSize(); i++) {
            w += WeightSystem.getStackWeight(dinoInventory.getItem(i));
        }
        return Math.round(w * 10.0f) / 10.0f;
    }

    public int getStance() { return this.entityData.get(DATA_STANCE); }
    public void setStance(int stance) { this.entityData.set(DATA_STANCE, Mth.clamp(stance, 0, 2)); }

    public int getOrder() { return this.entityData.get(DATA_ORDER); }
    public void setOrder(int order) { this.entityData.set(DATA_ORDER, Mth.clamp(order, 0, 2)); }

    public int getBolaTicks() { return this.entityData.get(DATA_BOLA_TICKS); }
    public boolean isBolaRooted() { return getBolaTicks() > 0; }

    public void applyBolaRoot(int ticks) {
        this.entityData.set(DATA_BOLA_TICKS, Math.max(getBolaTicks(), ticks));
        if (isFlying()) {
            setFlying(false);
        }
        this.getNavigation().stop();
    }

    public int getAttackAnimTicks() { return this.entityData.get(DATA_ATTACK_ANIM); }
    public void triggerAttackAnim(int ticks) { this.entityData.set(DATA_ATTACK_ANIM, ticks); }

    public int getRoarAnimTicks() { return this.entityData.get(DATA_ROAR_ANIM); }
    public void triggerRoarAnim(int ticks) { this.entityData.set(DATA_ROAR_ANIM, ticks); }

    public boolean isFlying() { return this.entityData.get(DATA_FLYING); }
    public void setFlying(boolean flying) {
        this.entityData.set(DATA_FLYING, flying);
        this.setNoGravity(flying);
    }

    public SimpleContainer getDinoInventory() {
        return dinoInventory;
    }

    public int getDinoStatPoints() { return dinoStatPoints; }

    public void addDinoXp(int amount) {
        if (!isTamed() || amount <= 0) return;
        this.dinoXp += amount;
        int req = 50 + bonusTotalLevels() * 45;
        while (this.dinoXp >= req && bonusTotalLevels() < 88) {
            this.dinoXp -= req;
            this.dinoStatPoints++;
            this.setDinoLevel(this.getDinoLevel() + 1);
            req = 50 + bonusTotalLevels() * 45;
        }
    }

    private int bonusTotalLevels() {
        return bonusHpLevels + bonusStaminaLevels + bonusWeightLevels + bonusMeleeLevels;
    }

    public boolean upgradeDinoStat(int statType) {
        if (dinoStatPoints <= 0) return false;
        switch (statType) {
            case 0 -> bonusHpLevels++;
            case 1 -> bonusStaminaLevels++;
            case 2 -> bonusWeightLevels++;
            case 3 -> bonusMeleeLevels++;
            default -> { return false; }
        }
        dinoStatPoints--;
        recalculateScaledStats(false);
        if (statType == 0) this.heal(6.0f);
        return true;
    }

    public void addTorpor(float amount, @Nullable LivingEntity attacker) {
        if (amount <= 0.0f || !this.isAlive()) return;
        if (attacker instanceof Player p) {
            this.lastTorporAttacker = p.getUUID();
        }
        float next = Mth.clamp(getTorpor() + amount, 0.0f, getMaxTorpor());
        this.entityData.set(DATA_TORPOR, next);
        if (!isUnconscious() && next >= getMaxTorpor()) {
            enterUnconsciousState(attacker);
        }
    }

    public void addTorporWithOverTime(float instant, float overTimeTotal, int ticks, @Nullable LivingEntity attacker) {
        addTorpor(instant, attacker);
        this.pendingTorpor += overTimeTotal;
        this.pendingTorporTicks = Math.max(this.pendingTorporTicks, ticks);
    }

    protected void enterUnconsciousState(@Nullable LivingEntity attacker) {
        this.entityData.set(DATA_UNCONSCIOUS, true);
        this.entityData.set(DATA_TAMING_EFFECTIVENESS, 100.0f);
        this.tamingEatTimer = 50;
        if (this.isVehicle()) {
            this.ejectPassengers();
        }
        if (isFlying()) {
            setFlying(false);
        }
        this.setTarget(null);
        this.getNavigation().stop();
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.RAVAGER_STUNNED, SoundSource.NEUTRAL, 1.0F, 0.8F);
        if (attacker instanceof Player p) {
            p.displayClientMessage(Component.translatable("message.arkcraft.dino_knocked_out",
                    this.getType().getDescription(), getDinoLevel()).withStyle(ChatFormatting.LIGHT_PURPLE), true);
        }
    }

    protected void wakeUpFromTorpor() {
        this.entityData.set(DATA_UNCONSCIOUS, false);
        this.entityData.set(DATA_TORPOR, 0.0f);
        if (!isTamed()) {
            this.entityData.set(DATA_TAMING_PROGRESS, 0.0f);
        }
    }

    public boolean forceFeedFromInventory() {
        for (int i = 1; i < dinoInventory.getContainerSize(); i++) {
            ItemStack stack = dinoInventory.getItem(i);
            if (stack.is(ModItems.NARCOTIC.get())) {
                stack.shrink(1);
                addTorporWithOverTime(15.0f, 35.0f, 80, null);
                return true;
            } else if (stack.is(ModItems.NARCOBERRY.get())) {
                stack.shrink(1);
                addTorporWithOverTime(4.0f, 6.0f, 40, null);
                return true;
            } else if (stack.is(ModItems.STIMBERRY.get()) || stack.is(ModItems.STIMULANT.get())) {
                float drop = stack.is(ModItems.STIMULANT.get()) ? 40.0f : 12.0f;
                stack.shrink(1);
                float next = Math.max(0.0f, getTorpor() - drop);
                this.entityData.set(DATA_TORPOR, next);
                if (next <= 0.0f && isUnconscious()) {
                    wakeUpFromTorpor();
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();

        if (getAttackAnimTicks() > 0) {
            this.entityData.set(DATA_ATTACK_ANIM, getAttackAnimTicks() - 1);
        }
        if (getRoarAnimTicks() > 0) {
            this.entityData.set(DATA_ROAR_ANIM, getRoarAnimTicks() - 1);
        }
        if (abilityCooldown > 0) {
            abilityCooldown--;
        }

        if (this.level().isClientSide) {
            if (isUnconscious() && this.tickCount % 18 == 0) {
                this.level().addParticle(ParticleTypes.WITCH,
                        this.getX() + (random.nextDouble() - 0.5D) * getBbWidth(),
                        this.getY() + getBbHeight() * 0.6D,
                        this.getZ() + (random.nextDouble() - 0.5D) * getBbWidth(),
                        0.0D, 0.03D, 0.0D);
            }
            return;
        }

        // Server-side Bola root countdown
        if (getBolaTicks() > 0) {
            this.entityData.set(DATA_BOLA_TICKS, getBolaTicks() - 1);
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, Math.min(0.0D, this.getDeltaMovement().y), 0.0D);
        }

        // Over-time torpor injection
        if (pendingTorporTicks > 0 && pendingTorpor > 0.0f) {
            float step = pendingTorpor / pendingTorporTicks;
            pendingTorpor -= step;
            pendingTorporTicks--;
            addTorpor(step, null);
        } else if (getTorpor() > 0.0f) {
            float decay = getTorporDecayPerSecond() / 20.0f;
            float next = Math.max(0.0f, getTorpor() - decay);
            this.entityData.set(DATA_TORPOR, next);
            if (isUnconscious() && next <= 0.0f) {
                wakeUpFromTorpor();
            }
        }

        // Stamina recovery when not sprinting/flying hard
        if (!this.isVehicle() && getDinoStamina() < getMaxDinoStamina()) {
            setDinoStamina(getDinoStamina() + 0.35f);
        }

        // Unconscious Taming Loop
        if (isUnconscious()) {
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            if (!isTamed()) {
                tickWildTaming();
            }
        }
    }

    private void tickWildTaming() {
        if (--tamingEatTimer > 0) return;
        tamingEatTimer = 70; // Checks food every 3.5 seconds

        for (int i = 1; i < dinoInventory.getContainerSize(); i++) {
            ItemStack stack = dinoInventory.getItem(i);
            if (stack.isEmpty()) continue;
            float foodGain = getTamingGainForItem(stack.getItem());
            if (foodGain > 0.0f) {
                stack.shrink(1);
                float levelDifficulty = 1.0f + (getDinoLevel() - 1) * 0.025f;
                float actualGain = foodGain / levelDifficulty;
                float progress = Math.min(100.0f, getTamingProgress() + actualGain);
                this.entityData.set(DATA_TAMING_PROGRESS, progress);

                this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.9F, 1.0F);
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            this.getX(), this.getY() + getBbHeight() * 0.6D, this.getZ(),
                            5, 0.35D, 0.25D, 0.35D, 0.02D);
                }

                if (progress >= 100.0f) {
                    completeTaming();
                }
                break;
            }
        }
    }

    protected float getTamingGainForItem(Item item) {
        if (isHerbivore()) {
            if (item == ModItems.MEJOBERRY.get()) return 26.0f;
            if (item == ModItems.TINTOBERRY.get() || item == ModItems.STIMBERRY.get()) return 15.0f;
            if (item == Items.SWEET_BERRIES || item == Items.APPLE || item == Items.CARROT || item == Items.WHEAT) return 14.0f;
            return 0.0f;
        } else {
            if (item == ModItems.RAW_PRIME_MEAT.get()) return 38.0f;
            if (item == ModItems.COOKED_PRIME_MEAT.get()) return 24.0f;
            if (item == ModItems.RAW_DINO_MEAT.get() || item == Items.BEEF || item == Items.PORKCHOP
                    || item == Items.MUTTON || item == Items.CHICKEN) return 15.0f;
            if (item == ModItems.COOKED_DINO_MEAT.get() || item == Items.COOKED_BEEF) return 9.0f;
            return 0.0f;
        }
    }

    protected void completeTaming() {
        this.entityData.set(DATA_TAMED, true);
        this.entityData.set(DATA_UNCONSCIOUS, false);
        this.entityData.set(DATA_TORPOR, 0.0f);
        this.entityData.set(DATA_TAMING_PROGRESS, 100.0f);

        int bonusLevels = Math.round(getDinoLevel() * (getTamingEffectiveness() / 100.0f) * 0.5f);
        setDinoLevel(getDinoLevel() + bonusLevels);
        recalculateScaledStats(true);

        Player tamer = null;
        if (lastTorporAttacker != null) {
            tamer = this.level().getPlayerByUUID(lastTorporAttacker);
        }
        if (tamer == null) {
            tamer = this.level().getNearestPlayer(this, 24.0D);
        }

        if (tamer != null) {
            setOwnerUUID(tamer.getUUID());
            final Player finalTamer = tamer;
            SurvivorCapability.get(finalTamer).ifPresent(data -> {
                setStance(data.getDefaultTamedStance());
                boolean lvlUp = data.addXp(45 + getDinoLevel() * 2);
                if (finalTamer instanceof ServerPlayer sp) {
                    ModNetwork.syncSurvivor(sp, data);
                    if (lvlUp) {
                        sp.displayClientMessage(Component.translatable("message.arkcraft.level_up", data.getLevel())
                                .withStyle(ChatFormatting.GOLD), false);
                    }
                }
            });
            tamer.sendSystemMessage(Component.translatable("message.arkcraft.dino_tamed",
                    this.getType().getDescription(), getDinoLevel()).withStyle(ChatFormatting.GREEN));
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HEART,
                    this.getX(), this.getY() + getBbHeight() + 0.3D, this.getZ(),
                    12, 0.5D, 0.4D, 0.5D, 0.04D);
        }
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 1.0F, 1.15F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (hasSaddle() && amount > 0.0f) {
            ItemStack saddle = dinoInventory.getItem(0);
            if (saddle.getItem() instanceof DinoSaddleItem saddleItem) {
                float reduction = 100.0f / (100.0f + saddleItem.getArmorValue() * 2.0f);
                amount *= reduction;
            }
        }
        boolean wasHit = super.hurt(source, amount);
        if (wasHit && !this.level().isClientSide && isUnconscious() && !isTamed() && amount > 0.5f) {
            // Taking direct damage while unconscious lowers Taming Effectiveness just like ARK!
            float eff = Math.max(5.0f, getTamingEffectiveness() - amount * 3.5f);
            this.entityData.set(DATA_TAMING_EFFECTIVENESS, eff);
        }
        return wasHit;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        for (int i = 0; i < dinoInventory.getContainerSize(); i++) {
            ItemStack s = dinoInventory.getItem(i);
            if (!s.isEmpty()) {
                this.spawnAtLocation(s);
            }
        }
        int meatCount = Math.max(1, Math.round(getBbWidth() * 2.5f) + looting);
        this.spawnAtLocation(new ItemStack(ModItems.RAW_DINO_MEAT.get(), meatCount));
        this.spawnAtLocation(new ItemStack(ModItems.HIDE.get(), meatCount + 1));
        if (getBbWidth() >= 1.4F) {
            this.spawnAtLocation(new ItemStack(ModItems.RAW_PRIME_MEAT.get(), 1 + this.random.nextInt(2 + looting)));
        }
    }

    @Override
    public void containerChanged(Container container) {
        ItemStack slot0 = dinoInventory.getItem(0);
        boolean validSaddle = slot0.getItem() instanceof DinoSaddleItem saddle
                && saddle.getDinoSpeciesId().equals(getSpeciesId());
        if (this.entityData != null) {
            this.entityData.set(DATA_SADDLED, validSaddle);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);

        // Unconscious wild or tamed dino -> open ARK Taming & Inventory GUI!
        if (isUnconscious()) {
            if (!this.level().isClientSide && player instanceof ServerPlayer sp) {
                openDinoMenu(sp);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        if (isTamed() && isOwnedBy(player)) {
            // Quick-equip matching saddle
            if (!hasSaddle() && held.getItem() instanceof DinoSaddleItem saddle
                    && saddle.getDinoSpeciesId().equals(getSpeciesId())) {
                if (!this.level().isClientSide) {
                    ItemStack copy = held.copy();
                    copy.setCount(1);
                    dinoInventory.setItem(0, copy);
                    if (!player.getAbilities().instabuild) {
                        held.shrink(1);
                    }
                    this.level().playSound(null, getX(), getY(), getZ(),
                            SoundEvents.HORSE_SADDLE, SoundSource.NEUTRAL, 1.0F, 1.0F);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }

            // Sneak + Right-click OR unsaddled / non-rideable -> open Dino Inventory & Stats GUI
            if (player.isShiftKeyDown() || !canBeRidden() || !hasSaddle()) {
                if (!this.level().isClientSide && player instanceof ServerPlayer sp) {
                    if (!player.isShiftKeyDown() && canBeRidden() && !hasSaddle()) {
                        sp.displayClientMessage(Component.translatable("message.arkcraft.need_saddle",
                                this.getType().getDescription()).withStyle(ChatFormatting.YELLOW), true);
                    }
                    openDinoMenu(sp);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }

            // Ride saddled dinosaur!
            if (!this.level().isClientSide) {
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        return super.mobInteract(player, hand);
    }

    public void openDinoMenu(ServerPlayer player) {
        NetworkHooks.openScreen(player, this, buf -> buf.writeInt(this.getId()));
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("entity.arkcraft.dino_title", super.getDisplayName(), getDinoLevel());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new DinoInventoryMenu(containerId, playerInventory, this);
    }

    // ==================== RIDING, FLIGHT & COMBAT CONTROLS ====================

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        if (isUnconscious() || isBolaRooted()) return null;
        Entity first = this.getFirstPassenger();
        return first instanceof Player p && isOwnedBy(p) && hasSaddle() ? p : null;
    }

    @Override
    protected void tickRidden(Player rider, Vec3 travelVec) {
        super.tickRidden(rider, travelVec);
        this.setRot(rider.getYRot(), rider.getXRot() * 0.5F);
        this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();

        if (!this.level().isClientSide) {
            boolean moving = Math.abs(rider.xxa) > 0.01F || Math.abs(rider.zza) > 0.01F;
            if (canFlyMount() && isFlying()) {
                this.fallDistance = 0.0F;
                double vertical = 0.0D;
                boolean pitchMode = SurvivorCapability.get(rider).map(d -> d.isMousePitchFlight()).orElse(true);
                if (pitchMode && Math.abs(rider.zza) > 0.05F) {
                    vertical = -Math.sin(Math.toRadians(rider.getXRot())) * 0.42D * Math.signum(rider.zza);
                }
                if (pendingJumpPower > 0) {
                    vertical = 0.38D;
                    pendingJumpPower = 0;
                }
                Vec3 look = rider.getLookAngle();
                double speed = getRiddenSpeed(rider) * (rider.isSprinting() && getDinoStamina() > 2.0f ? 2.15D : 1.45D);
                double forward = rider.zza;
                double strafe = rider.xxa * 0.5D;
                Vec3 horiz = new Vec3(look.x, 0, look.z).normalize().scale(forward * speed)
                        .add(new Vec3(-look.z, 0, look.x).normalize().scale(strafe * speed));
                this.setDeltaMovement(horiz.x, vertical, horiz.z);
                this.move(MoverType.SELF, this.getDeltaMovement());

                setDinoStamina(getDinoStamina() - (rider.isSprinting() ? 0.30f : 0.10f));
                if (getDinoStamina() <= 0.0f || (this.onGround() && vertical < -0.05D)) {
                    setFlying(false);
                }
            } else {
                if (pendingJumpPower > 0) {
                    if (canFlyMount() && getDinoStamina() > 10.0f) {
                        setFlying(true);
                        this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.55D, 0.0D));
                    } else if (this.onGround() && getDinoStamina() > 8.0f) {
                        double jumpBoost = 0.46D + (pendingJumpPower / 100.0D) * 0.30D;
                        this.setDeltaMovement(this.getDeltaMovement().x, jumpBoost, this.getDeltaMovement().z);
                        this.hasImpulse = true;
                        setDinoStamina(getDinoStamina() - 8.0f);
                    }
                    pendingJumpPower = 0;
                }

                if (moving && rider.isSprinting() && getDinoStamina() > 1.0f) {
                    setDinoStamina(getDinoStamina() - 0.25f);
                } else if (getDinoStamina() < getMaxDinoStamina()) {
                    setDinoStamina(getDinoStamina() + 0.30f);
                }
            }

            if (this.tickCount % 100 == 0 && moving) {
                addDinoXp(2);
            }
        }
    }

    @Override
    protected Vec3 getRiddenInput(Player rider, Vec3 travelVec) {
        if (isFlying()) {
            return Vec3.ZERO;
        }
        if (getCurrentCargoWeight() >= getMaxCarryWeight()) {
            return Vec3.ZERO;
        }
        return new Vec3(rider.xxa * 0.5F, 0.0D, rider.zza);
    }

    @Override
    protected float getRiddenSpeed(Player rider) {
        float base = (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED);
        boolean autoSprint = SurvivorCapability.get(rider).map(d -> d.isAutoSprintOnMount()).orElse(false);
        if ((rider.isSprinting() || autoSprint) && getDinoStamina() > 2.0f) {
            base *= 1.48F;
        }
        if (getCurrentCargoWeight() > getMaxCarryWeight() * 0.8f) {
            base *= 0.6F;
        }
        return base;
    }

    @Override
    public double getPassengersRidingOffset() {
        return this.getBbHeight() * 0.82D;
    }

    @Override
    public void onPlayerJump(int jumpPower) {
        this.pendingJumpPower = Math.max(10, jumpPower);
    }

    @Override
    public boolean canJump() {
        return hasSaddle() && !isUnconscious() && !isBolaRooted();
    }

    @Override
    public void handleStartJump(int jumpPower) {
        this.pendingJumpPower = Math.max(15, jumpPower);
    }

    @Override
    public void handleStopJump() {}

    public void performPrimaryMountAbility(ServerPlayer rider) {
        if (abilityCooldown > 0 || getDinoStamina() < 10.0f) return;
        abilityCooldown = 16;
        setDinoStamina(getDinoStamina() - 10.0f);
        triggerAttackAnim(12);

        // Melee bite/gore cone in front of dinosaur
        Vec3 look = this.getLookAngle();
        AABB hitBox = this.getBoundingBox().expandTowards(look.scale(2.8D)).inflate(1.25D);
        List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, hitBox,
                e -> e != this && e != rider && !(e instanceof ArkDinoBase d && d.isOwnedBy(rider)));

        float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.25F;
        for (LivingEntity target : targets) {
            if (target.hurt(this.damageSources().mobAttack(this), dmg)) {
                target.knockback(0.65D, -look.x, -look.z);
                addDinoXp(12);
            }
        }

        // Herbivores & large dinos harvest bushes/leaves on attack just like ARK!
        harvestFoliageInFront(rider, isHerbivore() ? 3 : 1);
    }

    public void performSecondaryMountAbility(ServerPlayer rider) {
        if (canFlyMount()) {
            setFlying(!isFlying());
            if (isFlying()) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.45D, 0.0D));
            }
            return;
        }
        if (abilityCooldown > 0) return;
        abilityCooldown = 30;
        triggerRoarAnim(24);
        this.level().playSound(null, getX(), getY(), getZ(),
                SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.2F, 0.85F);
    }

    protected void harvestFoliageInFront(ServerPlayer rider, int multiplier) {
        BlockPos center = this.blockPosition().relative(this.getDirection(), 2);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 2, 1))) {
            BlockState state = this.level().getBlockState(pos);
            if (state.getBlock() instanceof ArkBerryBushBlock && state.getValue(ArkBerryBushBlock.AGE) > 0) {
                this.level().setBlock(pos, state.setValue(ArkBerryBushBlock.AGE, 0), 2);
                addCargoOrDrop(ArkBerryBushBlock.pickRandomBerry(this.random, 3 * multiplier));
                addCargoOrDrop(new ItemStack(ModItems.FIBER.get(), 2 * multiplier));
            } else if (state.getBlock() instanceof LeavesBlock || state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN)) {
                this.level().destroyBlock(pos, false);
                addCargoOrDrop(new ItemStack(ModItems.THATCH.get(), 1 + this.random.nextInt(2 * multiplier)));
                if (isHerbivore() && this.random.nextBoolean()) {
                    addCargoOrDrop(ArkBerryBushBlock.pickRandomBerry(this.random, 2 * multiplier));
                }
            }
        }
    }

    public void addCargoOrDrop(ItemStack stack) {
        ItemStack rem = dinoInventory.addItem(stack);
        if (!rem.isEmpty()) {
            this.spawnAtLocation(rem);
        }
    }

    // ==================== SAVE / LOAD NBT ====================

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DinoLevel", getDinoLevel());
        tag.putBoolean("Female", isFemale());
        tag.putInt("ColorVariant", getColorVariant());
        tag.putFloat("Torpor", getTorpor());
        tag.putBoolean("Unconscious", isUnconscious());
        tag.putFloat("TamingProgress", getTamingProgress());
        tag.putFloat("TamingEffectiveness", getTamingEffectiveness());
        tag.putBoolean("Tamed", isTamed());
        if (getOwnerUUID() != null) {
            tag.putUUID("OwnerUUID", getOwnerUUID());
        }
        tag.putFloat("DinoStamina", getDinoStamina());
        tag.putInt("Stance", getStance());
        tag.putInt("Order", getOrder());
        tag.putInt("DinoXp", dinoXp);
        tag.putInt("DinoStatPoints", dinoStatPoints);
        tag.putInt("BonusHp", bonusHpLevels);
        tag.putInt("BonusStam", bonusStaminaLevels);
        tag.putInt("BonusWeight", bonusWeightLevels);
        tag.putInt("BonusMelee", bonusMeleeLevels);

        ListTag items = new ListTag();
        for (int i = 0; i < dinoInventory.getContainerSize(); i++) {
            ItemStack s = dinoInventory.getItem(i);
            if (!s.isEmpty()) {
                CompoundTag slotTag = new CompoundTag();
                slotTag.putByte("Slot", (byte) i);
                s.save(slotTag);
                items.add(slotTag);
            }
        }
        tag.put("DinoItems", items);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("DinoLevel")) setDinoLevel(tag.getInt("DinoLevel"));
        this.entityData.set(DATA_FEMALE, tag.getBoolean("Female"));
        this.entityData.set(DATA_COLOR_VARIANT, tag.getInt("ColorVariant"));
        this.entityData.set(DATA_TAMED, tag.getBoolean("Tamed"));
        if (tag.hasUUID("OwnerUUID")) {
            setOwnerUUID(tag.getUUID("OwnerUUID"));
        }
        this.bonusHpLevels = tag.getInt("BonusHp");
        this.bonusStaminaLevels = tag.getInt("BonusStam");
        this.bonusWeightLevels = tag.getInt("BonusWeight");
        this.bonusMeleeLevels = tag.getInt("BonusMelee");
        this.dinoXp = tag.getInt("DinoXp");
        this.dinoStatPoints = tag.getInt("DinoStatPoints");
        recalculateScaledStats(false);

        this.entityData.set(DATA_TORPOR, tag.getFloat("Torpor"));
        this.entityData.set(DATA_UNCONSCIOUS, tag.getBoolean("Unconscious"));
        this.entityData.set(DATA_TAMING_PROGRESS, tag.getFloat("TamingProgress"));
        if (tag.contains("TamingEffectiveness")) {
            this.entityData.set(DATA_TAMING_EFFECTIVENESS, tag.getFloat("TamingEffectiveness"));
        }
        if (tag.contains("DinoStamina")) setDinoStamina(tag.getFloat("DinoStamina"));
        setStance(tag.getInt("Stance"));
        setOrder(tag.getInt("Order"));

        for (int i = 0; i < dinoInventory.getContainerSize(); i++) {
            dinoInventory.setItem(i, ItemStack.EMPTY);
        }
        if (tag.contains("DinoItems", Tag.TAG_LIST)) {
            ListTag list = tag.getList("DinoItems", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag slotTag = list.getCompound(i);
                int slot = slotTag.getByte("Slot") & 255;
                if (slot < dinoInventory.getContainerSize()) {
                    dinoInventory.setItem(slot, ItemStack.of(slotTag));
                }
            }
        }
        containerChanged(dinoInventory);
    }

    // ==================== SHARED ARK DINO AI GOALS ====================

    protected static class UnconsciousOrRootedGoal extends Goal {
        private final ArkDinoBase dino;

        public UnconsciousOrRootedGoal(ArkDinoBase dino) {
            this.dino = dino;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK, Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            return dino.isUnconscious() || dino.isBolaRooted();
        }
    }

    protected static class FollowSurvivorOwnerGoal extends Goal {
        private final ArkDinoBase dino;
        private Player owner;
        private final double speedMod;

        public FollowSurvivorOwnerGoal(ArkDinoBase dino, double speedMod) {
            this.dino = dino;
            this.speedMod = speedMod;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!dino.isTamed() || dino.isUnconscious() || dino.isBolaRooted() || dino.getOrder() != 0 || dino.isVehicle()) {
                return false;
            }
            Player p = dino.getOwnerPlayer();
            if (p == null || p.isSpectator() || dino.distanceToSqr(p) < 36.0D) {
                return false;
            }
            this.owner = p;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return owner != null && owner.isAlive() && dino.getOrder() == 0
                    && !dino.isUnconscious() && dino.distanceToSqr(owner) > 16.0D;
        }

        @Override
        public void tick() {
            if (owner == null) return;
            dino.getLookControl().setLookAt(owner, 10.0F, dino.getMaxHeadXRot());
            if (dino.distanceToSqr(owner) > 576.0D) {
                dino.teleportTo(owner.getX() + 1.5D, owner.getY(), owner.getZ() + 1.5D);
            } else {
                dino.getNavigation().moveTo(owner, speedMod);
            }
        }
    }

    protected static class DefendOwnerTargetGoal extends TargetGoal {
        private final ArkDinoBase dino;
        private LivingEntity threat;

        public DefendOwnerTargetGoal(ArkDinoBase dino) {
            super(dino, false);
            this.dino = dino;
            this.setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            if (!dino.isTamed() || dino.isUnconscious() || dino.getStance() == 0) return false;
            Player owner = dino.getOwnerPlayer();
            if (owner == null) return false;
            LivingEntity attacker = owner.getLastHurtByMob();
            if (attacker == null) attacker = owner.getLastHurtMob();
            if (attacker != null && attacker != dino && !(attacker instanceof ArkDinoBase d && d.isOwnedBy(owner))) {
                this.threat = attacker;
                return this.canAttack(attacker, TargetingConditions.DEFAULT);
            }
            return false;
        }

        @Override
        public void start() {
            this.mob.setTarget(this.threat);
            super.start();
        }
    }
}
