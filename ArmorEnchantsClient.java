package pl.armorenchants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class ArmorEnchantsClient implements ClientModInitializer {
    private static final double RANGE = 32.0;
    // Rozmiar napisu: 1.0F = normalny, mniej = mniejszy
    private static final float SCALE = 0.6F;
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    @Override
    public void onInitializeClient() {
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.armorenchants.toggle", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H, "category.armorenchants"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) Opt.ENCHANTS.flip();
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context));
    }

    private void render(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Opt.ENCHANTS.on || mc.player == null || mc.options.hudHidden) return;

        PlayerEntity target = findTarget(mc);
        PlayerEntity player = target != null ? target : mc.player;

        context.getMatrices().push();
        context.getMatrices().scale(SCALE, SCALE, 1.0F);

        int x = 6;
        int y = 6;
        context.drawTextWithShadow(mc.textRenderer, player.getName(), x, y, 0xFFFF55);
        y += 12;

        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = player.getEquippedStack(slot);
            if (stack.isEmpty()) continue;

            context.drawItem(stack, x, y);
            int textY = y + 4;

            var enchants = EnchantmentHelper.getEnchantments(stack).getEnchantmentEntries();
            if (enchants.isEmpty()) {
                context.drawTextWithShadow(mc.textRenderer, "-", x + 20, textY, 0xAAAAAA);
                textY += 10;
            }
            for (var entry : enchants) {
                context.drawTextWithShadow(mc.textRenderer,
                        Enchantment.getName(entry.getKey(), entry.getIntValue()),
                        x + 20, textY, 0xFFFFFF);
                textY += 10;
            }
            y = Math.max(y + 18, textY + 2);
        }

        context.getMatrices().pop();
    }

    private PlayerEntity findTarget(MinecraftClient mc) {
        Vec3d start = mc.player.getCameraPosVec(1.0F);
        Vec3d direction = mc.player.getRotationVec(1.0F).multiply(RANGE);
        Box box = mc.player.getBoundingBox().stretch(direction).expand(1.0);

        EntityHitResult hit = ProjectileUtil.raycast(
                mc.player, start, start.add(direction), box,
                e -> e instanceof PlayerEntity && !e.isSpectator() && !e.isInvisible(),
                RANGE * RANGE);

        if (hit == null || !mc.player.canSee(hit.getEntity())) return null;
        return (PlayerEntity) hit.getEntity();
    }
}
