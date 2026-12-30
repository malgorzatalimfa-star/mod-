package pl.armorenchants;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;

final class Hud {
    private static final long START = System.currentTimeMillis();
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static boolean leftDown, rightDown;

    static void render(DrawContext ctx, MinecraftClient c) {
        if (c.player == null || c.world == null) return;
        long now = System.currentTimeMillis();
        boolean l = c.currentScreen == null && GLFW.glfwGetMouseButton(c.getWindow().getHandle(), 0) == GLFW.GLFW_PRESS;
        boolean r = c.currentScreen == null && GLFW.glfwGetMouseButton(c.getWindow().getHandle(), 1) == GLFW.GLFW_PRESS;
        if (l && !leftDown) LEFT.add(now);
        if (r && !rightDown) RIGHT.add(now);
        leftDown = l;
        rightDown = r;
        while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
        while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();
        if (c.options.hudHidden) return;

        int y = 6, right = ctx.getScaledWindowWidth() - 6;
        for (Opt o : Opt.values()) {
            if (o.tab != 4 || !o.on || o == Opt.ARMOR) continue;
            String s = text(o, c);
            if (s == null) continue;
            if (y > ctx.getScaledWindowHeight() - 60) {
                y = 6;
                right -= 130;
            }
            ctx.drawTextWithShadow(c.textRenderer, s, right - c.textRenderer.getWidth(s), y, 0x4ADE80);
            y += 10;
        }

        if (Opt.ARMOR.on) {
            int x = ctx.getScaledWindowWidth() / 2 + 95;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = c.player.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                ctx.drawItem(stack, x, ctx.getScaledWindowHeight() - 20);
                ctx.drawItemInSlot(c.textRenderer, stack, x, ctx.getScaledWindowHeight() - 20);
                x += 18;
            }
        }
    }

    private static String count(MinecraftClient c, String name, Item item) {
        return name + ": " + c.player.getInventory().count(item);
    }

    private static String durability(ItemStack s) {
        return s.isDamageable() ? String.valueOf(s.getMaxDamage() - s.getDamage()) : "-";
    }

    private static String text(Opt o, MinecraftClient c) {
        var p = c.player;
        var w = c.world;
        var pos = p.getBlockPos();
        return switch (o) {
            case COUNTER -> c.getCurrentFps() + " FPS";
            case PING -> {
                var net = c.getNetworkHandler();
                var me = net == null ? null : net.getPlayerListEntry(p.getUuid());
                yield me == null ? null : me.getLatency() + " ms";
            }
            case COORDS -> "XYZ: " + pos.getX() + " " + pos.getY() + " " + pos.getZ();
            case RAM -> "RAM: " + (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1048576 + " MB";
            case CLOCK -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            case CPS_L -> "LPM: " + LEFT.size() + " CPS";
            case CPS_R -> "PPM: " + RIGHT.size() + " CPS";
            case TOTEM -> count(c, "Totemy", Items.TOTEM_OF_UNDYING);
            case GAPPLE -> count(c, "Refy", Items.GOLDEN_APPLE);
            case EGAPPLE -> count(c, "Koxy", Items.ENCHANTED_GOLDEN_APPLE);
            case PEARL -> count(c, "Perły", Items.ENDER_PEARL);
            case ARROW -> count(c, "Strzały", Items.ARROW);
            case XPB -> count(c, "Butelki XP", Items.EXPERIENCE_BOTTLE);
            case CRYSTAL -> count(c, "Kryształy", Items.END_CRYSTAL);
            case OBSIDIAN -> count(c, "Obsydian", Items.OBSIDIAN);
            case WEB -> count(c, "Pajęczyny", Items.COBWEB);
            case WIND -> count(c, "Wind charge", Items.WIND_CHARGE);
            case POTION -> count(c, "Splash poty", Items.SPLASH_POTION);
            case KEYS -> "Klawisze: " + (c.options.forwardKey.isPressed() ? "W " : "_ ")
                    + (c.options.leftKey.isPressed() ? "A " : "_ ")
                    + (c.options.backKey.isPressed() ? "S " : "_ ")
                    + (c.options.rightKey.isPressed() ? "D" : "_");
            case EFFECTLIST -> {
                StringBuilder b = new StringBuilder();
                for (var e : p.getStatusEffects()) {
                    b.append(e.getEffectType().value().getName().getString()).append(' ')
                            .append(e.isInfinite() ? "∞" : e.getDuration() / 20 + "s").append("  ");
                }
                yield b.isEmpty() ? null : b.toString().trim();
            }
            case HP -> "HP: " + (int) Math.ceil(p.getHealth());
            case DEF -> "Zbroja: " + p.getArmor();
            case FOOD -> "Głód: " + p.getHungerManager().getFoodLevel();
            case SAT -> "Saturacja: " + (int) p.getHungerManager().getSaturationLevel();
            case LEVEL -> "Poziom: " + p.experienceLevel;
            case DIR -> "Kierunek: " + p.getHorizontalFacing().asString();
            case BIOME -> "Biom: " + w.getBiome(pos).getKey().map(k -> k.getValue().getPath()).orElse("?");
            case DAY -> "Dzień: " + w.getTimeOfDay() / 24000;
            case TIME -> {
                long t = (w.getTimeOfDay() + 6000) % 24000;
                yield "W grze: " + String.format("%02d:%02d", t / 1000, t % 1000 * 60 / 1000);
            }
            case SPEED -> "Prędkość: " + String.format("%.1f", Math.hypot(p.getX() - p.prevX, p.getZ() - p.prevZ) * 20) + " m/s";
            case YAW -> "Obrót: " + (int) net.minecraft.util.math.MathHelper.wrapDegrees(p.getYaw());
            case PITCH -> "Pochylenie: " + (int) p.getPitch();
            case LIGHT -> "Światło: " + w.getLightLevel(pos);
            case CHUNK -> "Chunk: " + (pos.getX() >> 4) + " " + (pos.getZ() >> 4);
            case NETHER -> "Nether: " + pos.getX() / 8 + " " + pos.getZ() / 8;
            case ONLINE -> c.getNetworkHandler() == null ? null : "Online: " + c.getNetworkHandler().getPlayerList().size();
            case SERVER -> c.getCurrentServerEntry() == null ? "Singleplayer" : c.getCurrentServerEntry().address;
            case SESSION -> "Sesja: " + (System.currentTimeMillis() - START) / 60000 + " min";
            case DATE -> LocalDate.now().toString();
            case DURA -> "W ręce: " + durability(p.getMainHandStack());
            case HELD -> p.getMainHandStack().isEmpty() ? null : p.getMainHandStack().getName().getString();
            case OFFHAND -> p.getOffHandStack().isEmpty() ? null : "2. ręka: " + p.getOffHandStack().getName().getString();
            case BLOCK -> c.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                    ? w.getBlockState(hit.getBlockPos()).getBlock().getName().getString() : null;
            case DIST -> c.targetedEntity == null ? null : "Cel: " + String.format("%.1f", p.distanceTo(c.targetedEntity)) + " m";
            case SLOTS -> "Wolne sloty: " + p.getInventory().main.stream().filter(ItemStack::isEmpty).count();
            case ENTITIES -> {
                int n = 0;
                for (var ignored : w.getEntities()) n++;
                yield "Obiekty: " + n;
            }
            default -> null;
        };
    }
}
