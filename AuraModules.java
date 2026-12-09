package dev.vantix.modules;

import dev.vantix.module.Category;
import dev.vantix.module.Module;
import dev.vantix.module.ModuleManager;
import dev.vantix.settings.BoolSetting;
import dev.vantix.settings.ModeSetting;
import dev.vantix.settings.MultiSetting;
import dev.vantix.settings.SliderSetting;
import dev.vantix.util.Game;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * KillAura z ustawieniami zaczerpnietymi z Aury BK Client (zasieg ataku, dodatkowy zasieg wykrywania, priorytet celu,
 * wybor celow, tylko bron, tylko krytyki, sprawdzenia, pauzy, anti-bot, lamanie tarcz). Kod jest napisany od nowa.
 * Tryby obrotu zwiazane z konkretnymi serwerami i Web Lag (opoznianie pakietow) nie sa implementowane.
 */
public final class AuraModules {
    private AuraModules() { }

    public static void register(ModuleManager m) { m.register(new KillAura()); }

    public static final class KillAura extends Module {
        /** Aktualny cel Aury (uzywany tez przez AutoWeb). */
        public static volatile LivingEntity currentTarget;

        private final SliderSetting attackRange = slider("Attack range", 3.0, 2.5, 6.0, 0.1);
        private final SliderSetting preRange = slider("Extra detection range", 1.0, 0.0, 10.0, 0.1);
        private final ModeSetting priority = mode("Target priority", "Distance", "Distance", "Health", "Angle / FOV", "None");
        private final MultiSetting targets = multi("Targets", new String[]{"Players", "Unarmored players", "Mobs"},
            "Players", "Unarmored players");
        private final ModeSetting rotation = mode("Rotation", "Silent", "Silent", "Smooth", "Instant", "None");
        private final SliderSetting rotSpeed = slider("Rotation speed", 40, 5, 180, 5);
        private final SliderSetting aimHeight = slider("Aim Height", 1.0, 0.05, 1.8, 0.05);
        private final BoolSetting onlyWeapon = bool("Only weapon", false);
        private final BoolSetting onlyCrit = bool("Only critical hits", true);
        private final BoolSetting smartCrit = bool("Smart criticals", false);
        private final BoolSetting autoJump = bool("Auto jump for crits", false);
        private final BoolSetting throughWalls = bool("Through walls", false);
        private final MultiSetting pause = multi("Pause when", new String[]{"Using an item", "Screen open"});
        private final BoolSetting antiBot = bool("Anti-bot", false);
        private final BoolSetting breakShields = bool("Break shields", true);
        private final BoolSetting cosmetic = bool("Cosmetic attack animation", true);

        private String targetName = "";

        public KillAura() {
            super("KillAura", Category.COMBAT, "Atakuje cele w zasięgu: priorytety, tryby obrotu, krytyki, łamanie tarcz, pauzy.");
        }

        private static boolean armored(Player p) {
            return !p.getItemBySlot(EquipmentSlot.HEAD).isEmpty() || !p.getItemBySlot(EquipmentSlot.CHEST).isEmpty()
                || !p.getItemBySlot(EquipmentSlot.LEGS).isEmpty() || !p.getItemBySlot(EquipmentSlot.FEET).isEmpty();
        }

        private boolean valid(Minecraft mc, LivingEntity l) {
            if (l instanceof Player pl) {
                if (armored(pl) ? !targets.has("Players") : !targets.has("Unarmored players")) return false;
                return !antiBot.get() || (mc.getConnection() != null && mc.getConnection().getPlayerInfo(pl.getUUID()) != null);
            }
            return targets.has("Mobs") && l instanceof Enemy;
        }

        /** Punkt celowania: najblizszy punkt hitboxa, z wysokoscia ograniczona ustawieniem Aim Height. */
        private Vec3 aimPoint(LivingEntity t, Vec3 eye) {
            AABB bb = t.getBoundingBox();
            double y = Mth.clamp(t.getY() + aimHeight.get(), bb.minY, bb.maxY);
            return new Vec3(Mth.clamp(eye.x, bb.minX, bb.maxX), y, Mth.clamp(eye.z, bb.minZ, bb.maxZ));
        }

        private LivingEntity pick(Minecraft mc, LocalPlayer p) {
            double maxD = attackRange.get() + preRange.get();
            Vec3 eye = p.getEyePosition();
            List<LivingEntity> list = new ArrayList<>();
            for (LivingEntity l : Game.Targets.living(mc, maxD + 1.0)) {
                if (!valid(mc, l)) continue;
                if (eye.distanceTo(aimPoint(l, eye)) > maxD) continue;
                if (!throughWalls.get() && !p.hasLineOfSight(l)) continue;
                list.add(l);
            }
            if (list.isEmpty()) return null;
            switch (priority.get()) {
                case "Distance" -> list.sort(Comparator.comparingDouble(l -> eye.distanceTo(aimPoint(l, eye))));
                case "Health" -> list.sort(Comparator.comparingDouble(LivingEntity::getHealth));
                case "Angle / FOV" -> list.sort(Comparator.comparingDouble(l -> Game.Rot.angleTo(p, aimPoint(l, eye))));
                default -> { }
            }
            return list.get(0);
        }

        private boolean canCrit(LocalPlayer p) {
            return !p.onGround() && p.fallDistance > 0.0 && !p.onClimbable() && !p.isInWater()
                && !p.hasEffect(MobEffects.BLINDNESS) && !p.isPassenger() && !p.isSprinting();
        }

        private boolean cannotCritAtAll(LocalPlayer p) {
            return p.isInWater() || p.onClimbable() || p.isPassenger() || p.hasEffect(MobEffects.BLINDNESS);
        }

        private void sendRotation(Minecraft mc, LocalPlayer p, float yaw, float pitch) {
            if (mc.getConnection() == null) return;
            mc.getConnection().send(new ServerboundMovePlayerPacket.Rot(yaw, Mth.clamp(pitch, -90.0f, 90.0f), p.onGround(), p.horizontalCollision));
        }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (!Game.ready(mc)) { currentTarget = null; return; }
            if (pause.has("Screen open") && mc.screen != null) return;
            if (pause.has("Using an item") && p.isUsingItem()) return;
            if (onlyWeapon.get() && !(p.getMainHandItem().is(ItemTags.SWORDS) || p.getMainHandItem().is(ItemTags.AXES))) {
                currentTarget = null;
                targetName = "";
                return;
            }

            LivingEntity t = pick(mc, p);
            currentTarget = t;
            if (t == null) { targetName = ""; return; }
            targetName = t.getName().getString();

            Vec3 eye = p.getEyePosition();
            Vec3 aim = aimPoint(t, eye);
            float[] rot = Game.Rot.to(eye, aim);
            String mode = rotation.get();
            if (mode.equals("Smooth")) Game.Rot.smooth(p, rot, rotSpeed.getF());
            else if (mode.equals("Instant")) { p.setYRot(rot[0]); p.setXRot(Mth.clamp(rot[1], -90.0f, 90.0f)); }

            if (eye.distanceTo(aim) > attackRange.get() - 0.05) return;
            if (p.getAttackStrengthScale(0.5f) < 0.92f) return;
            if (mode.equals("Smooth") && Game.Rot.angleTo(p, aim) > 12.0) return;

            if (onlyCrit.get() && !canCrit(p)) {
                boolean allowNormal = smartCrit.get() && cannotCritAtAll(p);
                if (!allowNormal) {
                    if (autoJump.get() && p.onGround()) p.jumpFromGround();
                    return;
                }
            }

            int previous = -1;
            if (breakShields.get() && t.isBlocking() && !p.getMainHandItem().is(ItemTags.AXES)) {
                int slot = Game.Hotbar.find(p, (ItemStack s) -> s.is(ItemTags.AXES));
                if (slot >= 0) { previous = Game.Hotbar.current(p); Game.Hotbar.select(p, slot); }
            }

            boolean silent = mode.equals("Silent");
            if (silent) sendRotation(mc, p, rot[0], rot[1]);
            mc.gameMode.attack(p, t);
            if (cosmetic.get()) p.swing(InteractionHand.MAIN_HAND);
            if (silent) sendRotation(mc, p, p.getYRot(), p.getXRot());
            if (previous >= 0) Game.Hotbar.select(p, previous);
        }

        @Override protected void onDisable(Minecraft mc) { currentTarget = null; targetName = ""; }

        @Override public String info() { return targetName; }
    }
}
