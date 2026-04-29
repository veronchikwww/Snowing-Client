package com.snow.snowing.client.module.impl;

import com.snow.snowing.client.module.api.Category;
import com.snow.snowing.client.module.api.Module;
import com.snow.snowing.client.module.setting.impl.BooleanSetting;
import com.snow.snowing.client.module.setting.impl.ModeSetting;
import com.snow.snowing.client.module.setting.impl.NumberSetting;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class KillAura extends Module {
    public NumberSetting range = new NumberSetting("Range", 3.5f, 2.0f, 6.0f, 0.1f, this);
    public NumberSetting rangeSearch = new NumberSetting("Range Search", 4.0f, 1.5f, 6.0f, 0.1f, this);
    public ModeSetting rotationMode = new ModeSetting("Rotation", "SpookyTime Bypass", this,
            "SpookyTime Bypass", "Legit", "None");
    public ModeSetting movementCorrection = new ModeSetting("Movement", "Free", this,
            "Free", "Targeted", "None");
    public BooleanSetting noAttackWhileEating = new BooleanSetting("No attack if eating", true, this);
    public BooleanSetting onlyCriticals = new BooleanSetting("Only criticals", false, this);
    public BooleanSetting throughWalls = new BooleanSetting("Through walls", false, this);
    public BooleanSetting onlyWeapon = new BooleanSetting("Only with weapon", true, this);
    public BooleanSetting playersOnly = new BooleanSetting("Players only", true, this);

    private LivingEntity target;
    private int attackDelay;

    private static float REAL_YAW = 0;
    private static float REAL_PITCH = 0;
    private static boolean SILENT_ACTIVE = false;

    public KillAura() {
        super("KillAura", "Automatically attacks entities", Category.COMBAT, 0);
    }

    public static void registerKillAuraSettings() {
        var h = com.snow.snowing.client.Heiligtum.getInstance();
        if (h == null || h.getSettingManager() == null) return;
        var sm = h.getSettingManager();
        for (var m : h.getModuleManager().getModules()) {
            if (m instanceof KillAura ka) {
                ka.range = new NumberSetting("Range", 3.5f, 2.0f, 6.0f, 0.1f, ka);
                ka.rangeSearch = new NumberSetting("Range Search", 4.0f, 1.5f, 6.0f, 0.1f, ka);
                ka.rotationMode = new ModeSetting("Rotation", "SpookyTime Bypass", ka, "SpookyTime Bypass", "Legit", "None");
                ka.movementCorrection = new ModeSetting("Movement", "Free", ka, "Free", "Targeted", "None");
                ka.noAttackWhileEating = new BooleanSetting("No attack if eating", true, ka);
                ka.onlyCriticals = new BooleanSetting("Only criticals", false, ka);
                ka.throughWalls = new BooleanSetting("Through walls", false, ka);
                ka.onlyWeapon = new BooleanSetting("Only with weapon", true, ka);
                ka.playersOnly = new BooleanSetting("Players only", true, ka);
                sm.addSetting(ka.range); sm.addSetting(ka.rangeSearch); sm.addSetting(ka.rotationMode);
                sm.addSetting(ka.movementCorrection); sm.addSetting(ka.noAttackWhileEating);
                sm.addSetting(ka.onlyCriticals); sm.addSetting(ka.throughWalls);
                sm.addSetting(ka.onlyWeapon); sm.addSetting(ka.playersOnly);
            }
        }
    }

    @Override public void onEnable() { target = null; SILENT_ACTIVE = false; }
    @Override public void onDisable() { target = null; SILENT_ACTIVE = false; }

    @Override
    public void onTick() {
        if (!toggled || mc.player == null || mc.world == null) { target = null; SILENT_ACTIVE = false; return; }

        REAL_YAW = mc.player.getYaw();
        REAL_PITCH = mc.player.getPitch();

        if (noAttackWhileEating.isToggled() && mc.player.isUsingItem()) {
            if (isFood(mc.player.getMainHandStack()) || isFood(mc.player.getOffHandStack())) { target = null; SILENT_ACTIVE = false; return; }
        }

        if (onlyWeapon.isToggled()) {
            if (!(mc.player.getMainHandStack().getItem() instanceof SwordItem) && !(mc.player.getMainHandStack().getItem() instanceof AxeItem)) { target = null; SILENT_ACTIVE = false; return; }
        }

        target = findTarget();
        if (target == null) { SILENT_ACTIVE = false; return; }

        if (attackDelay > 0) { attackDelay--; return; }

        float dist = mc.player.distanceTo(target);

        if (!rotationMode.getMode().equals("None") && dist <= rangeSearch.getValue()) {
            rotateBody(dist);
            SILENT_ACTIVE = true;
        } else {
            SILENT_ACTIVE = false;
        }

        if (dist <= range.getValue()) {
            if (!throughWalls.isToggled() && !mc.player.canSee(target)) { SILENT_ACTIVE = false; return; }
            if (onlyCriticals.isToggled()) { if (mc.player.isOnGround() || mc.player.fallDistance < 0.08f) return; }
            applyMovement();
            if (mc.player.getAttackCooldownProgress(0.5f) >= 1.0f) { attack(); attackDelay = 2 + (int)(Math.random() * 3); }
        }
    }

    private boolean isFood(ItemStack s) { return s.contains(DataComponentTypes.FOOD); }

    private LivingEntity findTarget() {
        List<LivingEntity> list = new ArrayList<>();
        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !(e instanceof LivingEntity l)) continue;
            if (playersOnly.isToggled() && !(l instanceof PlayerEntity)) continue;
            if (!throughWalls.isToggled() && !mc.player.canSee(l)) continue;
            if (!l.isAlive()) continue;
            if (mc.player.distanceTo(l) <= rangeSearch.getValue()) list.add(l);
        }
        list.sort(Comparator.comparingDouble(mc.player::distanceTo));
        return list.isEmpty() ? null : list.get(0);
    }

    private void rotateBody(float dist) {
        Vec3d tp = target.getPos().add(0, target.getHeight() * 0.6, 0);
        Vec3d pp = mc.player.getEyePos();
        double dx = tp.x - pp.x, dy = tp.y - pp.y, dz = tp.z - pp.z;
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));

        if (rotationMode.getMode().equals("SpookyTime Bypass")) {
            yaw += Math.sin(System.currentTimeMillis() / 70.0 + mc.player.age * 0.4) * 0.6;
            pitch += Math.cos(System.currentTimeMillis() / 100.0 + mc.player.age * 0.35) * 0.35;
        }
        pitch = MathHelper.clamp(pitch, -90f, 90f);
        mc.player.setYaw(yaw);
        mc.player.setPitch(pitch);
        mc.player.headYaw = yaw;
    }

    private void applyMovement() {
        if (movementCorrection.getMode().equals("Targeted") && target != null) {
            if (mc.player.distanceTo(target) <= range.getValue() && mc.player.isOnGround() && mc.player.forwardSpeed != 0) {
                float a = (System.currentTimeMillis() % 1500) / 1500f * 360f;
                mc.player.input.movementSideways = (float) Math.sin(Math.toRadians(a)) * 0.7f;
                mc.player.input.movementForward = (float) Math.cos(Math.toRadians(a)) * 0.7f;
            }
        }
    }

    private void attack() { if (target == null) return; mc.interactionManager.attackEntity(mc.player, target); mc.player.swingHand(Hand.MAIN_HAND); }

    // === ДЛЯ CAMERAMIXIN ===
    public static boolean isSilentActive() { return SILENT_ACTIVE; }
    public static float getRealYaw() { return REAL_YAW; }
    public static float getRealPitch() { return REAL_PITCH; }

    public static LivingEntity getCurrentTarget() {
        var h = com.snow.snowing.client.Heiligtum.getInstance();
        if (h == null || h.getModuleManager() == null) return null;
        for (var m : h.getModuleManager().getModules()) { if (m instanceof KillAura ka && ka.toggled) return ka.target; }
        return null;
    }
}
