package com.arkcraft.survivor;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SurvivorData {
    public static final int STAT_HEALTH = 0;
    public static final int STAT_STAMINA = 1;
    public static final int STAT_OXYGEN = 2;
    public static final int STAT_FOOD = 3;
    public static final int STAT_WATER = 4;
    public static final int STAT_WEIGHT = 5;
    public static final int STAT_MELEE = 6;
    public static final int STAT_SPEED = 7;
    public static final int STAT_COUNT = 8;

    private static final UUID HEALTH_MOD_UUID = UUID.fromString("8a4d2c10-61f1-4a91-9b01-100000000001");
    private static final UUID MELEE_MOD_UUID  = UUID.fromString("8a4d2c10-61f1-4a91-9b01-100000000002");
    private static final UUID SPEED_MOD_UUID  = UUID.fromString("8a4d2c10-61f1-4a91-9b01-100000000003");
    private static final UUID WEIGHT_SLOW_UUID = UUID.fromString("8a4d2c10-61f1-4a91-9b01-100000000004");

    private int level = 1;
    private int xp = 0;
    private int statPoints = 0;
    private int engramPoints = 12;
    private final int[] statLevels = new int[STAT_COUNT];

    // Live survival vitals
    private float stamina = 100.0f;
    private float water = 100.0f;
    private float torpor = 0.0f;
    private boolean unconscious = false;
    private float ambientTemp = 24.0f;
    private float currentWeight = 0.0f;
    private boolean prone = false;

    // Character customization & spawn state
    private boolean characterCreated = false;
    private String survivorName = "Survivor";
    private int skinToneIndex = 1;
    private int implantColorIndex = 0;
    private float heightScale = 1.0f;
    private float shoulderWidth = 1.04f;
    private float armThickness = 1.04f;
    private float legLength = 1.0f;
    private float headScale = 1.0f;
    private int lastSpawnZone = 0;

    // Riding & Taming preferences
    private boolean autoThirdPersonOnMount = true;
    private float mountCameraZoom = 1.65f;
    private boolean mousePitchFlight = true;
    private boolean autoSprintOnMount = false;
    private int defaultTamedStance = 1; // 0=Passive, 1=Neutral, 2=Aggressive

    private final Set<String> unlockedEngrams = new HashSet<>();

    public SurvivorData() {
        // Starter ARK knowledge: Stone Pick & Torch equivalents
        unlockedEngrams.add("ark_stone_pick");
        unlockedEngrams.add("wooden_club");
    }

    public int getLevel() {
        return level;
    }

    public int getXp() {
        return xp;
    }

    public int getXpForNextLevel() {
        return 40 + (level - 1) * 35 + (level - 1) * (level - 1) * 6;
    }

    public boolean addXp(int amount) {
        if (amount <= 0 || level >= 105) return false;
        this.xp += amount;
        boolean leveled = false;
        while (level < 105 && this.xp >= getXpForNextLevel()) {
            this.xp -= getXpForNextLevel();
            this.level++;
            this.statPoints += 1;
            this.engramPoints += getEngramPointsPerLevel(this.level);
            leveled = true;
        }
        return leveled;
    }

    public static int getEngramPointsPerLevel(int lvl) {
        if (lvl < 10) return 10;
        if (lvl < 25) return 14;
        if (lvl < 50) return 20;
        return 28;
    }

    public int getStatPoints() {
        return statPoints;
    }

    public int getEngramPoints() {
        return engramPoints;
    }

    public boolean spendEngramPoints(int cost) {
        if (engramPoints < cost) return false;
        engramPoints -= cost;
        return true;
    }

    public int getStatLevel(int statIndex) {
        if (statIndex < 0 || statIndex >= STAT_COUNT) return 0;
        return statLevels[statIndex];
    }

    public boolean upgradeStat(int statIndex, Player player) {
        if (statPoints <= 0 || statIndex < 0 || statIndex >= STAT_COUNT) return false;
        statLevels[statIndex]++;
        statPoints--;
        if (statIndex == STAT_STAMINA) {
            stamina = getMaxStamina();
        } else if (statIndex == STAT_WATER) {
            water = getMaxWater();
        }
        if (player != null) {
            applyAttributes(player);
            if (statIndex == STAT_HEALTH) {
                player.heal(4.0f);
            }
        }
        return true;
    }

    public float getMaxHealthPoints() {
        return 20.0f + statLevels[STAT_HEALTH] * 4.0f;
    }

    public float getMaxStamina() {
        return 100.0f + statLevels[STAT_STAMINA] * 15.0f;
    }

    public float getMaxOxygen() {
        return 100.0f + statLevels[STAT_OXYGEN] * 25.0f;
    }

    public float getMaxFoodCapacity() {
        return 100.0f + statLevels[STAT_FOOD] * 15.0f;
    }

    public float getMaxWater() {
        return 100.0f + statLevels[STAT_WATER] * 15.0f;
    }

    public float getMaxWeight() {
        return 100.0f + statLevels[STAT_WEIGHT] * 20.0f;
    }

    public float getMeleeMultiplier() {
        return 1.0f + statLevels[STAT_MELEE] * 0.08f;
    }

    public float getSpeedMultiplier() {
        return 1.0f + statLevels[STAT_SPEED] * 0.03f;
    }

    public float getStamina() {
        return stamina;
    }

    public void setStamina(float stamina) {
        this.stamina = Mth.clamp(stamina, 0.0f, getMaxStamina());
    }

    public float getWater() {
        return water;
    }

    public void setWater(float water) {
        this.water = Mth.clamp(water, 0.0f, getMaxWater());
    }

    public float getTorpor() {
        return torpor;
    }

    public float getMaxTorpor() {
        return 200.0f;
    }

    public void setTorpor(float torpor) {
        this.torpor = Mth.clamp(torpor, 0.0f, getMaxTorpor());
        if (this.torpor >= 50.0f) {
            this.unconscious = true;
        } else if (this.torpor <= 10.0f) {
            this.unconscious = false;
        }
    }

    public boolean isUnconscious() {
        return unconscious;
    }

    public float getAmbientTemp() {
        return ambientTemp;
    }

    public void setAmbientTemp(float ambientTemp) {
        this.ambientTemp = ambientTemp;
    }

    public float getCurrentWeight() {
        return currentWeight;
    }

    public void setCurrentWeight(float currentWeight) {
        this.currentWeight = Math.max(0.0f, currentWeight);
    }

    public float getWeightRatio() {
        return currentWeight / Math.max(1.0f, getMaxWeight());
    }

    public boolean isOverEncumbered() {
        return getWeightRatio() >= 1.0f;
    }

    public boolean isProne() {
        return prone;
    }

    public void setProne(boolean prone) {
        this.prone = prone;
    }

    public boolean isCharacterCreated() {
        return characterCreated;
    }

    public void setCharacterCreated(boolean characterCreated) {
        this.characterCreated = characterCreated;
    }

    public String getSurvivorName() {
        return survivorName;
    }

    public void setSurvivorName(String survivorName) {
        if (survivorName != null && !survivorName.isBlank()) {
            this.survivorName = survivorName.substring(0, Math.min(24, survivorName.length()));
        }
    }

    public int getSkinToneIndex() {
        return skinToneIndex;
    }

    public void setSkinToneIndex(int idx) {
        this.skinToneIndex = Mth.clamp(idx, 0, 5);
    }

    public int getImplantColorIndex() {
        return implantColorIndex;
    }

    public void setImplantColorIndex(int idx) {
        this.implantColorIndex = Mth.clamp(idx, 0, 4);
    }

    public float getHeightScale() { return heightScale; }
    public void setHeightScale(float v) { this.heightScale = Mth.clamp(v, 0.80f, 1.20f); }

    public float getShoulderWidth() { return shoulderWidth; }
    public void setShoulderWidth(float v) { this.shoulderWidth = Mth.clamp(v, 0.80f, 1.35f); }

    public float getArmThickness() { return armThickness; }
    public void setArmThickness(float v) { this.armThickness = Mth.clamp(v, 0.75f, 1.35f); }

    public float getLegLength() { return legLength; }
    public void setLegLength(float v) { this.legLength = Mth.clamp(v, 0.82f, 1.20f); }

    public float getHeadScale() { return headScale; }
    public void setHeadScale(float v) { this.headScale = Mth.clamp(v, 0.80f, 1.25f); }

    public int getLastSpawnZone() { return lastSpawnZone; }
    public void setLastSpawnZone(int zone) { this.lastSpawnZone = Mth.clamp(zone, 0, 4); }

    public boolean isAutoThirdPersonOnMount() { return autoThirdPersonOnMount; }
    public void setAutoThirdPersonOnMount(boolean v) { this.autoThirdPersonOnMount = v; }

    public float getMountCameraZoom() { return mountCameraZoom; }
    public void setMountCameraZoom(float v) { this.mountCameraZoom = Mth.clamp(v, 1.0f, 3.0f); }

    public boolean isMousePitchFlight() { return mousePitchFlight; }
    public void setMousePitchFlight(boolean v) { this.mousePitchFlight = v; }

    public boolean isAutoSprintOnMount() { return autoSprintOnMount; }
    public void setAutoSprintOnMount(boolean v) { this.autoSprintOnMount = v; }

    public int getDefaultTamedStance() { return defaultTamedStance; }
    public void setDefaultTamedStance(int v) { this.defaultTamedStance = Mth.clamp(v, 0, 2); }

    public Set<String> getUnlockedEngrams() {
        return Collections.unmodifiableSet(unlockedEngrams);
    }

    public boolean hasEngram(String id) {
        return unlockedEngrams.contains(id);
    }

    public void unlockEngram(String id) {
        unlockedEngrams.add(id);
    }

    public void applyAttributes(Player player) {
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.removeModifier(HEALTH_MOD_UUID);
            double bonus = statLevels[STAT_HEALTH] * 4.0D;
            if (bonus > 0) {
                maxHealth.addPermanentModifier(new AttributeModifier(
                        HEALTH_MOD_UUID, "arkcraft_health_bonus", bonus, AttributeModifier.Operation.ADDITION));
            }
            if (player.getHealth() > player.getMaxHealth()) {
                player.setHealth(player.getMaxHealth());
            }
        }

        AttributeInstance attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) {
            attack.removeModifier(MELEE_MOD_UUID);
            double meleeBonus = statLevels[STAT_MELEE] * 0.08D;
            if (meleeBonus > 0) {
                attack.addPermanentModifier(new AttributeModifier(
                        MELEE_MOD_UUID, "arkcraft_melee_bonus", meleeBonus, AttributeModifier.Operation.MULTIPLY_BASE));
            }
        }

        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(SPEED_MOD_UUID);
            speed.removeModifier(WEIGHT_SLOW_UUID);
            double speedBonus = statLevels[STAT_SPEED] * 0.03D;
            if (speedBonus > 0) {
                speed.addPermanentModifier(new AttributeModifier(
                        SPEED_MOD_UUID, "arkcraft_speed_bonus", speedBonus, AttributeModifier.Operation.MULTIPLY_BASE));
            }
            float ratio = getWeightRatio();
            if (ratio >= 1.0f) {
                speed.addTransientModifier(new AttributeModifier(
                        WEIGHT_SLOW_UUID, "arkcraft_over_encumbered", -0.88D, AttributeModifier.Operation.MULTIPLY_TOTAL));
            } else if (ratio > 0.80f) {
                double penalty = -((ratio - 0.80D) / 0.20D) * 0.45D;
                speed.addTransientModifier(new AttributeModifier(
                        WEIGHT_SLOW_UUID, "arkcraft_heavy_load", penalty, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
    }

    public CompoundTag saveNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Level", level);
        tag.putInt("Xp", xp);
        tag.putInt("StatPoints", statPoints);
        tag.putInt("EngramPoints", engramPoints);
        tag.putIntArray("StatLevels", statLevels);

        tag.putFloat("Stamina", stamina);
        tag.putFloat("Water", water);
        tag.putFloat("Torpor", torpor);
        tag.putBoolean("Unconscious", unconscious);
        tag.putFloat("AmbientTemp", ambientTemp);
        tag.putFloat("CurrentWeight", currentWeight);
        tag.putBoolean("Prone", prone);

        tag.putBoolean("CharacterCreated", characterCreated);
        tag.putString("SurvivorName", survivorName);
        tag.putInt("SkinTone", skinToneIndex);
        tag.putInt("ImplantColor", implantColorIndex);
        tag.putFloat("HeightScale", heightScale);
        tag.putFloat("ShoulderWidth", shoulderWidth);
        tag.putFloat("ArmThickness", armThickness);
        tag.putFloat("LegLength", legLength);
        tag.putFloat("HeadScale", headScale);
        tag.putInt("LastSpawnZone", lastSpawnZone);

        tag.putBoolean("AutoThirdPerson", autoThirdPersonOnMount);
        tag.putFloat("MountCamZoom", mountCameraZoom);
        tag.putBoolean("MousePitchFlight", mousePitchFlight);
        tag.putBoolean("AutoSprintMount", autoSprintOnMount);
        tag.putInt("DefaultStance", defaultTamedStance);

        ListTag engrams = new ListTag();
        for (String id : unlockedEngrams) {
            engrams.add(StringTag.valueOf(id));
        }
        tag.put("Engrams", engrams);
        return tag;
    }

    public void loadNBT(CompoundTag tag) {
        if (tag == null) return;
        this.level = Math.max(1, tag.getInt("Level"));
        this.xp = Math.max(0, tag.getInt("Xp"));
        this.statPoints = tag.getInt("StatPoints");
        this.engramPoints = tag.getInt("EngramPoints");
        int[] savedStats = tag.getIntArray("StatLevels");
        for (int i = 0; i < Math.min(STAT_COUNT, savedStats.length); i++) {
            this.statLevels[i] = Math.max(0, savedStats[i]);
        }

        this.stamina = tag.contains("Stamina") ? tag.getFloat("Stamina") : getMaxStamina();
        this.water = tag.contains("Water") ? tag.getFloat("Water") : getMaxWater();
        this.torpor = tag.getFloat("Torpor");
        this.unconscious = tag.getBoolean("Unconscious");
        this.ambientTemp = tag.contains("AmbientTemp") ? tag.getFloat("AmbientTemp") : 24.0f;
        this.currentWeight = tag.getFloat("CurrentWeight");
        this.prone = tag.getBoolean("Prone");

        this.characterCreated = tag.getBoolean("CharacterCreated");
        if (tag.contains("SurvivorName")) this.survivorName = tag.getString("SurvivorName");
        this.skinToneIndex = tag.getInt("SkinTone");
        this.implantColorIndex = tag.getInt("ImplantColor");
        if (tag.contains("HeightScale")) this.heightScale = tag.getFloat("HeightScale");
        if (tag.contains("ShoulderWidth")) this.shoulderWidth = tag.getFloat("ShoulderWidth");
        if (tag.contains("ArmThickness")) this.armThickness = tag.getFloat("ArmThickness");
        if (tag.contains("LegLength")) this.legLength = tag.getFloat("LegLength");
        if (tag.contains("HeadScale")) this.headScale = tag.getFloat("HeadScale");
        this.lastSpawnZone = tag.getInt("LastSpawnZone");

        if (tag.contains("AutoThirdPerson")) this.autoThirdPersonOnMount = tag.getBoolean("AutoThirdPerson");
        if (tag.contains("MountCamZoom")) this.mountCameraZoom = tag.getFloat("MountCamZoom");
        if (tag.contains("MousePitchFlight")) this.mousePitchFlight = tag.getBoolean("MousePitchFlight");
        if (tag.contains("AutoSprintMount")) this.autoSprintOnMount = tag.getBoolean("AutoSprintMount");
        if (tag.contains("DefaultStance")) this.defaultTamedStance = tag.getInt("DefaultStance");

        unlockedEngrams.clear();
        unlockedEngrams.add("ark_stone_pick");
        unlockedEngrams.add("wooden_club");
        if (tag.contains("Engrams", Tag.TAG_LIST)) {
            ListTag list = tag.getList("Engrams", Tag.TAG_STRING);
            for (int i = 0; i < list.size(); i++) {
                unlockedEngrams.add(list.getString(i));
            }
        }
    }

    public void copyForRespawn(SurvivorData oldData) {
        CompoundTag saved = oldData.saveNBT();
        this.loadNBT(saved);
        // Reset vitals on respawn just like ARK
        this.stamina = getMaxStamina();
        this.water = getMaxWater();
        this.torpor = 0.0f;
        this.unconscious = false;
        this.prone = false;
    }
}
