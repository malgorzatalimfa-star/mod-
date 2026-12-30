package pl.armorenchants;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.option.*;
import net.minecraft.text.Text;

import java.util.List;

final class VanillaSettings {
    private record Setting<T>(String name, SimpleOption<T> option, List<T> values, List<String> labels) {
        String label() {
            int i = values.indexOf(option.getValue());
            return name + ": " + (i >= 0 ? labels.get(i) : String.valueOf(option.getValue()));
        }

        void next() {
            option.setValue(values.get((values.indexOf(option.getValue()) + 1) % values.size()));
        }
    }

    private static Setting<Boolean> toggle(String name, SimpleOption<Boolean> option) {
        return new Setting<>(name, option, List.of(true, false), List.of("WŁ", "WYŁ"));
    }

    private static Setting<Double> percent(String name, SimpleOption<Double> option) {
        return new Setting<>(name, option, List.of(0.0, 0.5, 1.0), List.of("0%", "50%", "100%"));
    }

    private static class Flat extends PressableWidget {
        private final java.util.function.Supplier<String> text;
        private final java.util.function.BooleanSupplier selected;
        private final Runnable action;

        Flat(int x, int y, int w, int h, java.util.function.Supplier<String> text,
             java.util.function.BooleanSupplier selected, Runnable action) {
            super(x, y, w, h, Text.literal(text.get()));
            this.text = text;
            this.selected = selected;
            this.action = action;
        }

        @Override
        public void onPress() {
            action.run();
            setMessage(Text.literal(text.get()));
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            int color = selected.getAsBoolean() ? 0xFF15803D : isSelected() ? 0xFF3A4050 : 0xFF262A33;
            context.fill(getX(), getY(), getX() + width, getY() + height, color);
            if (isSelected()) context.fill(getX(), getY(), getX() + 2, getY() + height, 0xFF4ADE80);
            context.drawCenteredTextWithShadow(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                    getMessage(), getX() + width / 2, getY() + 7, 0xFFFFFF);
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            appendDefaultNarrations(builder);
        }
    }

    static class Menu extends Screen {
        private final Screen parent;
        private static final String[] TABS = {"Zasięg", "Grafika", "Efekty", "FPS", "Obraz", "Inne"};
        private static int tab = 0;

        Menu(Screen parent) {
            super(Text.literal("Ustawienia gry"));
            this.parent = parent;
        }

        private List<Setting<?>> settings() {
            GameOptions o = client.options;
            return switch (tab) {
                case 0 -> List.of(
                        new Setting<>("Zasięg renderowania", o.getViewDistance(),
                                List.of(4, 6, 8, 12, 16), List.of("4", "6", "8", "12", "16")),
                        new Setting<>("Zasięg symulacji", o.getSimulationDistance(),
                                List.of(5, 8, 12), List.of("5", "8", "12")),
                        new Setting<>("Zasięg mobów", o.getEntityDistanceScaling(),
                                List.of(0.5, 0.75, 1.0), List.of("50%", "75%", "100%")));
                case 1 -> List.of(
                        new Setting<>("Jakość", o.getGraphicsMode(),
                                List.of(GraphicsMode.FAST, GraphicsMode.FANCY), List.of("Szybka", "Ładna")),
                        new Setting<>("Chmury", o.getCloudRenderMode(),
                                List.of(CloudRenderMode.OFF, CloudRenderMode.FAST, CloudRenderMode.FANCY),
                                List.of("WYŁ", "Szybkie", "Ładne")),
                        toggle("Płynne oświetlenie", o.getAo()),
                        new Setting<>("Mieszanie biomów", o.getBiomeBlendRadius(),
                                List.of(0, 2, 5), List.of("WYŁ", "5x5", "11x11")));
                case 2 -> List.of(
                        new Setting<>("Cząsteczki", o.getParticles(),
                                List.of(ParticlesMode.MINIMAL, ParticlesMode.DECREASED, ParticlesMode.ALL),
                                List.of("Minimum", "Mniej", "Wszystkie")),
                        toggle("Cienie mobów", o.getEntityShadows()),
                        toggle("Kołysanie kamery", o.getBobView()));
                case 3 -> List.of(
                        toggle("VSync", o.getEnableVsync()),
                        new Setting<>("Limit FPS", o.getMaxFps(),
                                List.of(60, 120, 144, 240, 260),
                                List.of("60", "120", "144", "240", "Bez limitu")));
                case 4 -> List.of(
                        new Setting<>("Jasność", o.getGamma(),
                                List.of(0.0, 0.5, 1.0), List.of("Ciemno", "Normalnie", "Jasno")),
                        new Setting<>("Pole widzenia", o.getFov(),
                                List.of(70, 80, 90, 100, 110), List.of("70", "80", "90", "100", "110")),
                        percent("Efekt FOV", o.getFovEffectScale()),
                        percent("Zniekształcenia", o.getDistortionEffectScale()),
                        percent("Efekt ciemności", o.getDarknessEffectScale()));
                default -> List.of(
                        percent("Trzęsienie po ciosie", o.getDamageTiltStrength()),
                        percent("Siła blasku enchantów", o.getGlintStrength()),
                        toggle("Napisy dźwięków", o.getShowSubtitles()),
                        toggle("Ikona autozapisu", o.getShowAutosaveIndicator()),
                        toggle("Auto skok", o.getAutoJump()));
            };
        }

        @Override
        protected void init() {
            int left = width / 2 - 160;
            int top = height / 2 - 118;

            for (int i = 0; i < TABS.length; i++) {
                int index = i;
                addDrawableChild(new Flat(left + 8, top + 34 + i * 26, 80, 22,
                        () -> TABS[index], () -> tab == index, () -> {
                    tab = index;
                    clearAndInit();
                }));
            }

            int y = top + 34;
            for (Setting<?> setting : settings()) {
                addDrawableChild(new Flat(left + 100, y, 212, 22,
                        setting::label, () -> false, setting::next));
                y += 26;
            }

            if (tab == 3) {
                addDrawableChild(new Flat(left + 100, y, 212, 22,
                        () -> "Rozmiar GUI: " + guiLabel(), () -> false, () -> {
                    int next = (client.options.getGuiScale().getValue() + 1) % 5;
                    client.options.getGuiScale().setValue(next);
                    client.onResolutionChanged();
                }));
                addDrawableChild(new Flat(left + 100, y + 26, 212, 22,
                        () -> "MAX FPS (niska grafika)", () -> false, this::maxFps));
            }

            addDrawableChild(new Flat(left + 212, top + 194, 100, 22,
                    () -> "Gotowe", () -> true, this::close));
        }

        private String guiLabel() {
            int scale = client.options.getGuiScale().getValue();
            return scale == 0 ? "Auto" : String.valueOf(scale);
        }

        private void maxFps() {
            GameOptions o = client.options;
            o.getViewDistance().setValue(6);
            o.getSimulationDistance().setValue(5);
            o.getEntityDistanceScaling().setValue(0.5);
            o.getGraphicsMode().setValue(GraphicsMode.FAST);
            o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            o.getAo().setValue(false);
            o.getBiomeBlendRadius().setValue(0);
            o.getParticles().setValue(ParticlesMode.MINIMAL);
            o.getEntityShadows().setValue(false);
            o.getEnableVsync().setValue(false);
            o.getMaxFps().setValue(260);
            o.write();
            clearAndInit();
        }

        @Override
        public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
            super.renderBackground(context, mouseX, mouseY, delta);
            int left = width / 2 - 160;
            int top = height / 2 - 118;
            context.fill(left, top, left + 320, top + 236, 0xE615171C);
            context.fill(left, top, left + 320, top + 3, 0xFF4ADE80);
            context.fill(left + 94, top + 34, left + 95, top + 188, 0xFF3A3F4B);
            context.drawCenteredTextWithShadow(textRenderer, title, width / 2, top + 14, 0x4ADE80);

            float hue = (System.currentTimeMillis() % 3000L) / 3000.0F;
            context.drawCenteredTextWithShadow(textRenderer, "By Kseni", width / 2, top + 222,
                    net.minecraft.util.math.MathHelper.hsvToRgb(hue, 0.8F, 1.0F));
        }

        @Override
        public void close() {
            client.options.write();
            client.setScreen(parent);
        }
    }
}
