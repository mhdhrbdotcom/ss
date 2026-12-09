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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * AutoTrap z rozbudowana konfiguracja (nazwy i domyslne wartosci ustawien odpowiadaja AutoTrap z BK Client,
 * kod jest napisany od nowa). Plik jest ladowany refleksyjnie.
 */
public final class TrapModules {
    private TrapModules() { }

    public static void register(ModuleManager m) { m.register(new AutoTrap(), new AutoWeb()); }

    public static final class AutoTrap extends Module {
        private static final String[] BLOCKS = {"Obsidian", "Crying Obsidian", "Ender Chest", "Cobblestone", "Stone",
            "Deepslate", "Netherrack", "End Stone", "Blackstone", "Oak Planks", "Dirt", "Glass"};

        private final MultiSetting blocks = multi("Blocks", BLOCKS, "Obsidian");
        private final SliderSetting range = slider("Range", 5.5, 2.0, 8.0, 0.5);
        private final SliderSetting blocksPerTick = slider("Blocks Per Tick", 4, 1, 6, 1);
        private final SliderSetting placeDelay = slider("Place Delay", 0, 0, 10, 1);
        private final ModeSetting switchMode = mode("Switch", "Silent", "Silent", "Normal");
        private final ModeSetting placeOrder = mode("Place Order", "Closest", "Closest", "Furthest");
        private final ModeSetting hitPoint = mode("Place Hit Point", "Closest", "Closest", "Random");
        private final ModeSetting trapMode = mode("Trap Mode", "Box", "Box", "Head", "Legs");
        private final BoolSetting ignoreSpectators = bool("Ignore Spectators", true);
        private final BoolSetting includeInvisibles = bool("Include Invisibles", false);
        private final BoolSetting ignoreMoving = bool("Ignore Moving", false);
        private final BoolSetting cancelInScreens = bool("Cancel In Screens", true);
        private final BoolSetting throughWalls = bool("Through walls", true);
        private final BoolSetting instant = bool("Instant", false);
        private final BoolSetting swing = bool("Swing", true);
        private final BoolSetting rotate = bool("Rotate (silent)", true);
        private final BoolSetting clampReach = bool("Limit reach to 4.5", true);
        private final BoolSetting refill = bool("Take blocks from inventory", true);

        private final Map<BlockPos, Integer> retry = new HashMap<>();
        private int ticks, pullCooldown;
        private String targetName = "";

        public AutoTrap() {
            super("AutoTrap", Category.COMBAT, "Otacza najbliższego gracza blokami (tryby Box/Head/Legs, wybór bloków, ciche przełączanie i obrót).");
        }

        private static Item item(String n) {
            return switch (n) {
                case "Obsidian" -> Items.OBSIDIAN;
                case "Crying Obsidian" -> Items.CRYING_OBSIDIAN;
                case "Ender Chest" -> Items.ENDER_CHEST;
                case "Cobblestone" -> Items.COBBLESTONE;
                case "Stone" -> Items.STONE;
                case "Deepslate" -> Items.DEEPSLATE;
                case "Netherrack" -> Items.NETHERRACK;
                case "End Stone" -> Items.END_STONE;
                case "Blackstone" -> Items.BLACKSTONE;
                case "Oak Planks" -> Items.OAK_PLANKS;
                case "Dirt" -> Items.DIRT;
                default -> Items.GLASS;
            };
        }

        private boolean wanted(ItemStack s) {
            if (s.isEmpty()) return false;
            for (String n : BLOCKS) if (blocks.has(n) && s.is(item(n))) return true;
            return false;
        }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (!Game.ready(mc)) return;
            if (cancelInScreens.get() && mc.screen != null) return;

            retry.replaceAll((k, v) -> v - 1);
            retry.values().removeIf(v -> v <= 0);
            if (pullCooldown > 0) pullCooldown--;
            if (ticks++ < placeDelay.getInt()) return;

            Player t = findTarget(mc);
            if (t == null) { targetName = ""; return; }
            targetName = t.getName().getString();

            int slot = findSlot(p);
            if (slot < 0) { if (refill.get()) pullFromInventory(mc); return; }

            double reach = clampReach.get() ? Math.min(range.get(), 4.5) : range.get();
            int limit = instant.get() ? 64 : blocksPerTick.getInt();
            int prev = Game.Hotbar.current(p);
            boolean switched = false;
            int placed = 0;
            for (BlockPos pos : positions(mc, t)) {
                if (placed >= limit) break;
                if (retry.containsKey(pos)) continue;
                if (!mc.level.getBlockState(pos).canBeReplaced() || occupied(mc, pos)) continue;
                if (!switched && slot != prev) { Game.Hotbar.select(p, slot); switched = true; }
                if (place(mc, pos, reach)) placed++; else retry.put(pos, 3);
            }
            if (switched && switchMode.is("Silent")) Game.Hotbar.select(p, prev);
            ticks = 0;
        }

        private Player findTarget(Minecraft mc) {
            Player best = null;
            double bestDist = Double.MAX_VALUE;
            for (Player pl : mc.level.players()) {
                if (pl == mc.player || !pl.isAlive()) continue;
                if (pl.isSpectator() && ignoreSpectators.get()) continue;
                if (pl.isInvisible() && !includeInvisibles.get()) continue;
                double d = mc.player.distanceTo(pl);
                if (d > range.get()) continue;
                if (ignoreMoving.get()) {
                    Vec3 v = pl.getDeltaMovement();
                    if (v.x * v.x + v.z * v.z > 0.0025) continue;
                }
                if (!throughWalls.get() && !mc.player.hasLineOfSight(pl)) continue;
                if (d < bestDist) { bestDist = d; best = pl; }
            }
            return best;
        }

        private List<BlockPos> positions(Minecraft mc, Player t) {
            BlockPos f = t.blockPosition();
            Direction[] sides = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
            List<BlockPos> out = new ArrayList<>();
            if (trapMode.is("Box") || trapMode.is("Legs")) for (Direction d : sides) out.add(f.relative(d));
            if (trapMode.is("Box") || trapMode.is("Head")) {
                for (Direction d : sides) out.add(f.above().relative(d));
                out.add(f.above(2));
            }
            Vec3 eye = mc.player.getEyePosition();
            double sign = placeOrder.is("Furthest") ? -1.0 : 1.0;
            out.sort(Comparator.<BlockPos>comparingInt(BlockPos::getY)
                .thenComparingDouble(b -> sign * eye.distanceToSqr(Vec3.atCenterOf(b))));
            return out;
        }

        private boolean occupied(Minecraft mc, BlockPos pos) {
            return !mc.level.getEntities((Entity) null, new AABB(pos), e -> e instanceof LivingEntity).isEmpty();
        }

        private int findSlot(LocalPlayer p) {
            for (int i = 0; i < 9; i++) if (wanted(p.getInventory().getItem(i))) return i;
            return -1;
        }

        private void pullFromInventory(Minecraft mc) {
            if (pullCooldown > 0) return;
            LocalPlayer p = mc.player;
            var menu = p.inventoryMenu;
            for (int slot = 9; slot <= 35; slot++) {
                if (wanted(menu.getSlot(slot).getItem())) {
                    mc.gameMode.handleInventoryMouseClick(menu.containerId, slot, 8, ClickType.SWAP, p);
                    pullCooldown = 5;
                    return;
                }
            }
        }

        private boolean place(Minecraft mc, BlockPos pos, double reach) {
            LocalPlayer p = mc.player;
            Vec3 eye = p.getEyePosition();
            for (Direction d : Direction.values()) {
                BlockPos n = pos.relative(d);
                BlockState ns = mc.level.getBlockState(n);
                if (ns.isAir() || ns.canBeReplaced()) continue;
                Direction face = d.getOpposite();
                Vec3 hit = Vec3.atCenterOf(n).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
                if (hitPoint.is("Random")) {
                    ThreadLocalRandom rnd = ThreadLocalRandom.current();
                    hit = hit.add(face.getStepX() == 0 ? rnd.nextDouble(-0.35, 0.35) : 0.0,
                        face.getStepY() == 0 ? rnd.nextDouble(-0.35, 0.35) : 0.0,
                        face.getStepZ() == 0 ? rnd.nextDouble(-0.35, 0.35) : 0.0);
                }
                if (eye.distanceTo(hit) > reach) continue;
                if (rotate.get() && mc.getConnection() != null) {
                    float[] rot = Game.Rot.to(eye, hit);
                    mc.getConnection().send(new ServerboundMovePlayerPacket.Rot(rot[0], rot[1], p.onGround(), p.horizontalCollision));
                }
                var result = mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, new BlockHitResult(hit, face, n, false));
                if (result.consumesAction()) {
                    if (swing.get()) p.swing(InteractionHand.MAIN_HAND);
                    return true;
                }
                return false;
            }
            return false;
        }

        @Override protected void onDisable(Minecraft mc) { retry.clear(); targetName = ""; }

        @Override public String info() { return targetName; }
    }

    /**
     * AutoWeb z ustawieniami z AutoWeb BK Client (zasieg, uklad pajeczyn, rozmiar, predykcja, tryb scian, timing).
     * Kod napisany od nowa; "Web Guard" oznacza tu: nie stawiaj pajeczyny w swoim wlasnym bloku.
     */
    public static final class AutoWeb extends Module {
        private final SliderSetting range = slider("Range", 4.0, 1.0, 4.5, 0.1);
        private final SliderSetting placeDelay = slider("Place Delay", 0, 0, 10, 1);
        private final BoolSetting useInventory = bool("Use Inventory", true);
        private final ModeSetting hand = mode("Hand To Use", "Main Hand", "Main Hand", "Off Hand");
        private final ModeSetting placeOrder = mode("Place Order", "Closest", "Closest", "Furthest");
        private final ModeSetting hitPoint = mode("Place Hit Point", "Closest", "Closest", "Random");
        private final MultiSetting options = multi("Placement Options", new String[]{"Legs", "Head", "Surround", "Upper Surround"}, "Legs", "Head");
        private final BoolSetting upperWeb = bool("Place Upper Web", true);
        private final BoolSetting prioritizeAura = bool("Prioritize Aura Target", true);
        private final BoolSetting ignoreSpectators = bool("Ignore Spectators", true);
        private final BoolSetting includeInvisibles = bool("Include Invisibles", false);
        private final BoolSetting ignoreMoving = bool("Ignore Moving", false);
        private final BoolSetting cancelInScreens = bool("Cancel In Screens", true);
        private final BoolSetting predict = bool("Predict Position", false);
        private final SliderSetting predictTicks = slider("Prediction Ticks", 3, 1, 10, 1);
        private final BoolSetting swing = bool("Swing", true);
        private final ModeSetting walls = mode("Walls", "Off", "Off", "Smart", "Always");
        private final ModeSetting timing = mode("Timing", "Normal", "Normal", "Instant");
        private final ModeSetting layout = mode("Web Layout", "Custom", "Custom", "Feet", "Feet + Head", "Around");
        private final ModeSetting size = mode("Size", "Auto", "Auto", "1x1", "2x2");
        private final BoolSetting webGuard = bool("Web Guard", true);
        private final SliderSetting targetRange = slider("Target Range", 5.5, 2.0, 10.0, 0.1);
        private final BoolSetting auraOnly = bool("Aura Target Only", false);
        private final BoolSetting rotate = bool("Rotate (silent)", true);

        private final Map<BlockPos, Integer> retry = new HashMap<>();
        private int ticks, pullCooldown;
        private String targetName = "";

        public AutoWeb() {
            super("AutoWeb", Category.COMBAT, "Stawia pajęczyny pod i na głowie celu (układ, rozmiar, predykcja, tryb ścian, ręka).");
        }

        private boolean ok(Minecraft mc, Player pl) {
            if (pl == mc.player || !pl.isAlive()) return false;
            if (pl.isSpectator() && ignoreSpectators.get()) return false;
            if (pl.isInvisible() && !includeInvisibles.get()) return false;
            if (mc.player.distanceTo(pl) > targetRange.get()) return false;
            if (ignoreMoving.get()) {
                Vec3 v = pl.getDeltaMovement();
                if (v.x * v.x + v.z * v.z > 0.0025) return false;
            }
            return true;
        }

        private Player findTarget(Minecraft mc) {
            LivingEntity aura = AuraModules.KillAura.currentTarget;
            if (aura instanceof Player ap && (prioritizeAura.get() || auraOnly.get()) && ok(mc, ap)) return ap;
            if (auraOnly.get()) return null;
            Player best = null;
            double bestDist = Double.MAX_VALUE;
            for (Player pl : mc.level.players()) {
                if (!ok(mc, pl)) continue;
                double d = mc.player.distanceTo(pl);
                if (d < bestDist) { bestDist = d; best = pl; }
            }
            return best;
        }

        private boolean wallsOk(Minecraft mc, Player t) {
            if (walls.is("Always")) return true;
            if (walls.is("Smart") && mc.player.distanceTo(t) < 2.5f) return true;
            return mc.player.hasLineOfSight(t);
        }

        private List<BlockPos> positions(Minecraft mc, Player t) {
            Vec3 shift = predict.get() ? t.getDeltaMovement().scale(predictTicks.get()) : Vec3.ZERO;
            AABB bb = t.getBoundingBox().move(shift);
            int y = (int) Math.floor(bb.minY + 0.01);
            Set<BlockPos> cells = new LinkedHashSet<>();
            if (size.is("1x1")) {
                cells.add(BlockPos.containing(t.getX() + shift.x, t.getY() + 0.01, t.getZ() + shift.z));
            } else {
                for (int x = (int) Math.floor(bb.minX); x <= (int) Math.floor(bb.maxX - 1.0E-6); x++) {
                    for (int z = (int) Math.floor(bb.minZ); z <= (int) Math.floor(bb.maxZ - 1.0E-6); z++) cells.add(new BlockPos(x, y, z));
                }
            }
            boolean legs, head, surround = false, upperSurround = false;
            switch (layout.get()) {
                case "Feet" -> { legs = true; head = false; }
                case "Feet + Head" -> { legs = true; head = true; }
                case "Around" -> { legs = true; head = false; surround = true; }
                default -> {
                    legs = options.has("Legs"); head = options.has("Head");
                    surround = options.has("Surround"); upperSurround = options.has("Upper Surround");
                }
            }
            if (upperWeb.get() && legs) head = true;

            Set<BlockPos> out = new LinkedHashSet<>();
            for (BlockPos c : cells) {
                if (legs) out.add(c);
                if (head) out.add(c.above());
                for (Direction d : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                    BlockPos n = c.relative(d);
                    if (cells.contains(n)) continue;
                    if (surround) out.add(n);
                    if (upperSurround) out.add(n.above());
                }
            }
            List<BlockPos> list = new ArrayList<>(out);
            if (webGuard.get()) {
                BlockPos mine = mc.player.blockPosition();
                list.removeIf(b -> b.equals(mine) || b.equals(mine.above()));
            }
            Vec3 eye = mc.player.getEyePosition();
            double sign = placeOrder.is("Furthest") ? -1.0 : 1.0;
            list.sort(Comparator.<BlockPos>comparingInt(BlockPos::getY)
                .thenComparingDouble(b -> sign * eye.distanceToSqr(Vec3.atCenterOf(b))));
            return list;
        }

        /** Przygotowuje reke z pajeczyna; zwraca slot hotbaru do przywrocenia (-2 = brak pajeczyny, -1 = bez zmiany). */
        private int prepareHand(Minecraft mc) {
            LocalPlayer p = mc.player;
            var menu = p.inventoryMenu;
            if (hand.is("Off Hand")) {
                if (p.getOffhandItem().is(Items.COBWEB)) return -1;
                if (useInventory.get() && pullCooldown <= 0) {
                    for (int slot = 9; slot <= 44; slot++) {
                        if (menu.getSlot(slot).getItem().is(Items.COBWEB)) {
                            mc.gameMode.handleInventoryMouseClick(menu.containerId, slot, 40, ClickType.SWAP, p);
                            pullCooldown = 5;
                            break;
                        }
                    }
                }
                return -2;
            }
            int slot = Game.Hotbar.find(p, Items.COBWEB);
            if (slot < 0) {
                if (useInventory.get() && pullCooldown <= 0) {
                    for (int s = 9; s <= 35; s++) {
                        if (menu.getSlot(s).getItem().is(Items.COBWEB)) {
                            mc.gameMode.handleInventoryMouseClick(menu.containerId, s, 8, ClickType.SWAP, p);
                            pullCooldown = 5;
                            break;
                        }
                    }
                }
                return -2;
            }
            int prev = Game.Hotbar.current(p);
            if (slot != prev) { Game.Hotbar.select(p, slot); return prev; }
            return -1;
        }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (!Game.ready(mc)) return;
            if (cancelInScreens.get() && mc.screen != null) return;
            retry.replaceAll((k, v) -> v - 1);
            retry.values().removeIf(v -> v <= 0);
            if (pullCooldown > 0) pullCooldown--;
            if (ticks++ < placeDelay.getInt()) return;

            Player t = findTarget(mc);
            if (t == null || !wallsOk(mc, t)) { targetName = ""; return; }
            targetName = t.getName().getString();

            int restore = prepareHand(mc);
            if (restore == -2) return;
            InteractionHand h = hand.is("Off Hand") ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            int limit = timing.is("Instant") ? 64 : 2;
            int placed = 0;
            for (BlockPos pos : positions(mc, t)) {
                if (placed >= limit) break;
                if (retry.containsKey(pos)) continue;
                if (!mc.level.getBlockState(pos).canBeReplaced()) continue;
                if (placeAt(mc, pos, h)) placed++; else retry.put(pos, 3);
            }
            if (restore >= 0) Game.Hotbar.select(p, restore);
            ticks = 0;
        }

        private boolean placeAt(Minecraft mc, BlockPos pos, InteractionHand h) {
            LocalPlayer p = mc.player;
            Vec3 eye = p.getEyePosition();
            for (Direction d : Direction.values()) {
                BlockPos n = pos.relative(d);
                BlockState ns = mc.level.getBlockState(n);
                if (ns.isAir() || ns.canBeReplaced()) continue;
                Direction face = d.getOpposite();
                Vec3 hit = Vec3.atCenterOf(n).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
                if (hitPoint.is("Random")) {
                    ThreadLocalRandom rnd = ThreadLocalRandom.current();
                    hit = hit.add(face.getStepX() == 0 ? rnd.nextDouble(-0.35, 0.35) : 0.0,
                        face.getStepY() == 0 ? rnd.nextDouble(-0.35, 0.35) : 0.0,
                        face.getStepZ() == 0 ? rnd.nextDouble(-0.35, 0.35) : 0.0);
                }
                if (eye.distanceTo(hit) > range.get()) continue;
                if (rotate.get() && mc.getConnection() != null) {
                    float[] rot = Game.Rot.to(eye, hit);
                    mc.getConnection().send(new ServerboundMovePlayerPacket.Rot(rot[0], rot[1], p.onGround(), p.horizontalCollision));
                }
                var result = mc.gameMode.useItemOn(p, h, new BlockHitResult(hit, face, n, false));
                if (result.consumesAction()) {
                    if (swing.get()) p.swing(h);
                    return true;
                }
                return false;
            }
            return false;
        }

        @Override protected void onDisable(Minecraft mc) { retry.clear(); targetName = ""; }

        @Override public String info() { return targetName; }
    }
}
