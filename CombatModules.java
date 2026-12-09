package dev.vantix.modules;

import dev.vantix.module.Category;
import dev.vantix.module.Module;
import dev.vantix.module.ModuleManager;
import dev.vantix.settings.BoolSetting;
import dev.vantix.settings.SliderSetting;
import dev.vantix.util.Game;


import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class CombatModules {
    private CombatModules() { }

    public static void register(ModuleManager m) {
        m.register(new AimAssist(), new TriggerBot(), new AutoClicker(), new AutoTotem(),
            new AutoArmor(), new Surround(), new AutoLog(), new Reach(),
            new CrystalBreaker(), new AutoShield());
    }

    public static final class AimAssist extends Module {
        private final SliderSetting range = slider("Zasięg", 4.5, 2.0, 8.0, 0.1);
        private final SliderSetting fov = slider("FOV (stopnie)", 70, 10, 180, 5);
        private final SliderSetting speed = slider("Szybkość", 6, 1, 40, 1);
        private final BoolSetting players = bool("Gracze", true);
        private final BoolSetting mobs = bool("Wrogie moby", false);

        public AimAssist() { super("AimAssist", Category.COMBAT, "Delikatnie naprowada celownik na cel, gdy trzymasz atak."); }

        @Override
        public void onTick(Minecraft mc) {
            if (!Game.ready(mc) || mc.screen != null || !mc.options.keyAttack.isDown()) return;
            LocalPlayer p = mc.player;
            LivingEntity t = Game.Targets.best(mc, range.get(), players.get(), mobs.get(), fov.get() / 2.0);
            if (t == null) return;
            Game.Rot.smooth(p, Game.Rot.to(p.getEyePosition(), t.getBoundingBox().getCenter()), (float) speed.get());
        }
    }

    public static final class TriggerBot extends Module {
        private final BoolSetting players = bool("Gracze", true);
        private final BoolSetting mobs = bool("Wrogie moby", false);

        public TriggerBot() { super("TriggerBot", Category.COMBAT, "Atakuje, gdy celownik jest na przeciwniku i cooldown gotowy."); }

        @Override
        public void onTick(Minecraft mc) {
            if (!Game.ready(mc) || mc.screen != null) return;
            LocalPlayer p = mc.player;
            if (!(mc.hitResult instanceof EntityHitResult hit)) return;
            Entity e = hit.getEntity();
            boolean ok = (players.get() && e instanceof Player)
                || (mobs.get() && e instanceof net.minecraft.world.entity.monster.Enemy);
            if (!ok || !(e instanceof LivingEntity l) || !l.isAlive()) return;
            if (p.getAttackStrengthScale(0.5f) < 0.95f) return;
            mc.gameMode.attack(p, e);
            p.swing(InteractionHand.MAIN_HAND);
        }
    }

    public static final class AutoClicker extends Module {
        public AutoClicker() { super("AutoClicker", Category.COMBAT, "Trzymając atak, bije w cel pod celownikiem z pełnym cooldownem."); }

        @Override
        public void onTick(Minecraft mc) {
            if (!Game.ready(mc) || mc.screen != null || !mc.options.keyAttack.isDown()) return;
            LocalPlayer p = mc.player;
            if (!(mc.hitResult instanceof EntityHitResult hit)) return;
            if (p.getAttackStrengthScale(0.5f) < 0.95f) return;
            mc.gameMode.attack(p, hit.getEntity());
            p.swing(InteractionHand.MAIN_HAND);
        }
    }

    public static final class AutoTotem extends Module {
        private final SliderSetting delay = slider("Opóźnienie (ticki)", 2, 0, 10, 1);
        private int cooldown;

        public AutoTotem() { super("AutoTotem", Category.COMBAT, "Wsuwa totem nieśmiertelności do drugiej ręki."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (!Game.ready(mc)) return;
            if (cooldown > 0) { cooldown--; return; }
            if (p.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;
            var menu = p.inventoryMenu;
            for (int slot = 9; slot <= 44; slot++) {
                if (menu.getSlot(slot).getItem().is(Items.TOTEM_OF_UNDYING)) {
                    mc.gameMode.handleInventoryMouseClick(menu.containerId, slot, 40, ClickType.SWAP, p);
                    cooldown = delay.getInt();
                    return;
                }
            }
        }
    }

    public static final class AutoArmor extends Module {
        private static final EquipmentSlot[] ORDER = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        private final SliderSetting delay = slider("Opóźnienie (ticki)", 3, 0, 20, 1);
        private int cooldown;

        public AutoArmor() { super("AutoArmor", Category.COMBAT, "Zakłada zbroję z ekwipunku w puste miejsca na pancerz."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (!Game.ready(mc)) return;
            if (cooldown > 0) { cooldown--; return; }
            var menu = p.inventoryMenu;
            for (int i = 0; i < 4; i++) {
                if (!menu.getSlot(5 + i).getItem().isEmpty()) continue;
                for (int slot = 9; slot <= 44; slot++) {
                    ItemStack s = menu.getSlot(slot).getItem();
                    if (s.isEmpty() || !s.has(DataComponents.EQUIPPABLE)) continue;
                    if (s.is(Items.ELYTRA) || s.is(Items.CARVED_PUMPKIN)) continue;
                    var eq = s.get(DataComponents.EQUIPPABLE);
                    if (eq == null || eq.slot() != ORDER[i]) continue;
                    mc.gameMode.handleInventoryMouseClick(menu.containerId, slot, 0, ClickType.QUICK_MOVE, p);
                    cooldown = delay.getInt();
                    return;
                }
            }
        }
    }

    public static final class Surround extends Module {
        private final SliderSetting perTick = slider("Bloków na tick", 2, 1, 4, 1);

        public Surround() { super("Surround", Category.COMBAT, "Otacza Cię obsydianem z czterech stron."); }

        @Override
        public void onTick(Minecraft mc) {
            if (!Game.ready(mc) || mc.screen != null) return;
            BlockPos f = mc.player.blockPosition();
            BlockPos[] order = {f.north(), f.south(), f.east(), f.west()};
            int placed = 0;
            for (BlockPos pos : order) {
                if (placed >= perTick.getInt()) break;
                if (!mc.level.getBlockState(pos).canBeReplaced()) continue;
                if (Game.Placer.place(mc, pos, Items.OBSIDIAN)) placed++;
            }
        }
    }

    public static final class AutoLog extends Module {
        private final SliderSetting health = slider("Rozłącz poniżej (HP)", 6, 1, 19, 1);

        public AutoLog() { super("AutoLog", Category.COMBAT, "Rozłącza z serwerem, gdy zdrowie spadnie poniżej progu."); }

        @Override
        public void onTick(Minecraft mc) {
            if (!Game.ready(mc) || mc.getConnection() == null) return;
            if (mc.player.getHealth() > health.get()) return;
            setEnabled(false);
            mc.getConnection().getConnection().disconnect(Component.literal("HX AutoLog: niskie zdrowie"));
        }
    }

    public static final class Reach extends Module {
        private final SliderSetting entity = slider("Zasięg ataku", 3.5, 3.0, 6.0, 0.1);
        private final SliderSetting block = slider("Zasięg bloków", 5.0, 4.5, 8.0, 0.1);

        public Reach() { super("Reach", Category.COMBAT, "Zwiększa zasięg ataku i stawiania (serwer może to odrzucać)."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            AttributeInstance a = p.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
            AttributeInstance b = p.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
            if (a != null) a.setBaseValue(entity.get());
            if (b != null) b.setBaseValue(block.get());
        }

        @Override
        protected void onDisable(Minecraft mc) {
            if (mc.player == null) return;
            AttributeInstance a = mc.player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
            AttributeInstance b = mc.player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
            if (a != null) a.setBaseValue(3.0);
            if (b != null) b.setBaseValue(4.5);
        }
    }

    public static final class CrystalBreaker extends Module {
        private final SliderSetting range = slider("Zasięg", 4.5, 2.0, 6.0, 0.1);
        private final SliderSetting minDist = slider("Nie bliżej niż", 3.0, 0.0, 6.0, 0.5);
        private final SliderSetting delay = slider("Opóźnienie (ticki)", 2, 1, 10, 1);
        private int cooldown;

        public CrystalBreaker() { super("CrystalBreaker", Category.COMBAT, "Niszczy kryształy końca w zasięgu (tylko niszczenie, bez stawiania)."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (!Game.ready(mc) || mc.screen != null) return;
            if (cooldown > 0) { cooldown--; return; }
            Entity best = null;
            double bestDist = Double.MAX_VALUE;
            List<Entity> list = mc.level.getEntities(p, p.getBoundingBox().inflate(range.get()), e -> e instanceof EndCrystal);
            for (Entity e : list) {
                double d = p.distanceTo(e);
                if (d > range.get() || d < minDist.get()) continue;
                if (d < bestDist) { bestDist = d; best = e; }
            }
            if (best == null) return;
            mc.gameMode.attack(p, best);
            p.swing(InteractionHand.MAIN_HAND);
            cooldown = delay.getInt();
        }
    }

    public static final class AutoShield extends Module {
        private boolean holding;

        public AutoShield() { super("AutoShield", Category.COMBAT, "Podnosi tarczę, gdy wróg jest blisko (4 bloki)."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (!Game.ready(mc)) return;
            boolean hasShield = p.getOffhandItem().is(Items.SHIELD) || p.getMainHandItem().is(Items.SHIELD);
            boolean want = hasShield && Game.Targets.best(mc, 4.0, true, true, 360.0) != null;
            if (want) { mc.options.keyUse.setDown(true); holding = true; }
            else if (holding) { mc.options.keyUse.setDown(false); holding = false; }
        }

        @Override
        protected void onDisable(Minecraft mc) {
            if (holding) mc.options.keyUse.setDown(false);
            holding = false;
        }
    }
}
