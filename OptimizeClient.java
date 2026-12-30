package pl.armorenchants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class OptimizeClient implements ClientModInitializer {
    private boolean throttled;

    @Override
    public void onInitializeClient() {
        Opt.load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Menu optymalizacji (GUI)", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_COMMA, "category.armorenchants"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) client.setScreen(new Menu());

            boolean slow = Opt.BACKGROUND.on && !client.isWindowFocused();
            if (slow) client.getWindow().setFramerateLimit(10);
            else if (throttled) client.getWindow().setFramerateLimit(client.options.getMaxFps().getValue());
            throttled = slow;
        });

        HudRenderCallback.EVENT.register((context, tick) -> {
            MinecraftClient c = MinecraftClient.getInstance();
            Hud.render(context, c);
        });
    }

    private static class Menu extends Screen {
        private static final String[] TABS = {"Grafika", "Obiekty", "System", "Więcej", "Mody", "Gra"};
        private static int tab = 0;
        private static int page = 0;
        private static final int[][] THEMES = {
                {0xFF6D4AFF, 0xFF2A1F4A, 0xFF7C5CFF},
                {0xFF2563EB, 0xFF14284F, 0xFF3B82F6},
                {0xFF15803D, 0xFF123D25, 0xFF22C55E},
                {0xFFDC2626, 0xFF4A1717, 0xFFEF4444},
                {0xFFDB2777, 0xFF4A1736, 0xFFEC4899}
        };
        private final long opened = System.currentTimeMillis();
        private final float[] knob = new float[Opt.values().length];

        Menu() {
            super(Text.literal("KSENI BOOST"));
            for (Opt o : Opt.values()) knob[o.ordinal()] = o.on ? 1 : 0;
        }

        private int left() {
            return width / 2 - 170;
        }

        private int top() {
            return height / 2 - 115;
        }

        private static void round(DrawContext c, int x, int y, int w, int h, int color) {
            c.fill(x + 2, y, x + w - 2, y + h, color);
            c.fill(x + 1, y + 1, x + 2, y + h - 1, color);
            c.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, color);
            c.fill(x, y + 2, x + 1, y + h - 2, color);
            c.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
        }

        private static int rainbow(float shift) {
            return 0xFF000000 | MathHelper.hsvToRgb((System.currentTimeMillis() % 4000L / 4000F + shift) % 1F, 0.65F, 1F);
        }

        private static boolean inside(double mx, double my, int x, int y, int w, int h) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }

        private static java.util.List<Opt> mods() {
            return java.util.Arrays.stream(Opt.values()).filter(o -> o.tab == 4).toList();
        }

        private static int pages() {
            return (mods().size() + 15) / 16;
        }

        @Override
        public void render(DrawContext c, int mouseX, int mouseY, float delta) {
            super.render(c, mouseX, mouseY, delta);
            int l = left(), t = top();
            int[] theme = THEMES[Opt.theme()];
            float p = Math.min(1F, (System.currentTimeMillis() - opened) / 350F) - 1F;
            float scale = 0.5F + 0.5F * (1F + 2.7F * p * p * p + 1.7F * p * p);
            c.getMatrices().push();
            c.getMatrices().translate(width / 2F, height / 2F, 0);
            c.getMatrices().scale(scale, scale, 1F);
            c.getMatrices().translate(-width / 2F, -height / 2F, 0);
            round(c, l, t, 340, 230, 0xF20E1016);
            c.fillGradient(l + 2, t + 2, l + 338, t + 32, theme[1], 0xFF151722);
            for (int i = 0; i < 336; i += 4) c.fill(l + 2 + i, t + 32, l + 6 + i, t + 34, rainbow(i / 336F));
            c.drawCenteredTextWithShadow(textRenderer, title, width / 2, t + 13, 0xFFFFFF);
            for (int i = 0; i < THEMES.length; i++) {
                int x = l + 258 + i * 15;
                if (i == Opt.theme()) round(c, x - 2, t + 9, 16, 16, 0xFFFFFFFF);
                round(c, x, t + 11, 12, 12, THEMES[i][2]);
            }

            for (int i = 0; i < TABS.length; i++) {
                int y = t + 44 + i * 28;
                boolean hover = inside(mouseX, mouseY, l + 8, y, 76, 24);
                round(c, l + 8, y, 76, 24, i == tab ? theme[0] : hover ? 0xFF2A2F3D : 0xFF191C26);
                c.drawCenteredTextWithShadow(textRenderer, TABS[i], l + 46, y + 8, 0xFFFFFF);
            }

            if (tab == 4) {
                java.util.List<Opt> mods = mods();
                for (int n = page * 16; n < Math.min(mods.size(), page * 16 + 16); n++) {
                    Opt o = mods.get(n);
                    int x = l + 92 + (n % 2) * 122, ty = t + 40 + (n % 16 / 2) * 20;
                    round(c, x, ty, 118, 18, o.on ? theme[0] : inside(mouseX, mouseY, x, ty, 118, 18) ? 0xFF2A2F3D : 0xFF181B25);
                    c.drawCenteredTextWithShadow(textRenderer, o.title, x + 59, ty + 5, 0xFFFFFF);
                }
                round(c, l + 92, t + 202, 118, 12, 0xFF2A2F3D);
                round(c, l + 214, t + 202, 118, 12, 0xFF5B2430);
                c.drawCenteredTextWithShadow(textRenderer, "Wyłącz wszystko", l + 273, t + 204, 0xFFFFFF);
                c.drawCenteredTextWithShadow(textRenderer, "Strona " + (page + 1) + "/" + pages() + "  >", l + 151, t + 204, 0xFFFFFF);
            }

            int y = t + 42;
            for (Opt o : Opt.values()) {
                if (o.tab != tab || tab == 4) continue;
                int i = o.ordinal();
                knob[i] += ((o.on ? 1 : 0) - knob[i]) * Math.min(1F, delta * 0.5F);
                boolean hover = inside(mouseX, mouseY, l + 92, y, 240, 38);
                round(c, l + 92, y, 240, 38, hover ? 0xFF242938 : 0xFF181B25);
                c.drawTextWithShadow(textRenderer, o.title, l + 100, y + 8, 0xFFFFFF);
                c.drawTextWithShadow(textRenderer, o.info, l + 100, y + 22, 0x8B93A7);
                round(c, l + 294, y + 12, 30, 14, o.on ? theme[2] : 0xFF3B4152);
                round(c, l + 296 + Math.round(knob[i] * 16), y + 14, 10, 10, 0xFFFFFFFF);
                y += 42;
            }
            c.drawCenteredTextWithShadow(textRenderer, "By Kseni", width / 2, t + 216, rainbow(0));
            c.getMatrices().pop();
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            if (button != 0) return false;
            int l = left(), t = top();
            for (int i = 0; i < THEMES.length; i++) {
                if (inside(mx, my, l + 258 + i * 15, t + 11, 12, 12)) {
                    Opt.setTheme(i);
                    return true;
                }
            }
            for (int i = 0; i < TABS.length; i++) {
                if (inside(mx, my, l + 8, t + 44 + i * 28, 76, 24)) {
                    if (i == 5) client.setScreen(new VanillaSettings.Menu(this));
                    else tab = i;
                    return true;
                }
            }
            if (tab == 4) {
                java.util.List<Opt> mods = mods();
                for (int n = page * 16; n < Math.min(mods.size(), page * 16 + 16); n++) {
                    if (inside(mx, my, l + 92 + (n % 2) * 122, t + 40 + (n % 16 / 2) * 20, 118, 18)) {
                        mods.get(n).flip();
                        return true;
                    }
                }
                if (inside(mx, my, l + 92, t + 202, 118, 12)) page = (page + 1) % pages();
                if (inside(mx, my, l + 214, t + 202, 118, 12)) {
                    for (Opt o : mods()) {
                        if (o.on) o.flip();
                    }
                }
                return true;
            }

            int y = t + 42;
            for (Opt o : Opt.values()) {
                if (o.tab != tab) continue;
                if (inside(mx, my, l + 92, y, 240, 38)) {
                    o.flip();
                    return true;
                }
                y += 42;
            }
            return false;
        }
    }
}
