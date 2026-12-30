package pl.armorenchants;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.*;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public enum Opt {
    POTATO(0, "Potato Graphics", "Wszystko na minimum"),
    WEATHER(0, "Bez pogody", "Wyłącza deszcz i śnieg"),
    VIGNETTE(0, "Bez winiety", "Usuwa przyciemnione rogi"),
    PARTICLES(0, "Zero cząsteczek", "Nie tworzy żadnych cząsteczek"),
    ITEMS(1, "Ukryj itemy", "Nie rysuje leżących przedmiotów"),
    STANDS(1, "Ukryj stojaki", "Nie rysuje stojaków na zbroję"),
    FRAMES(1, "Ukryj ramki", "Nie rysuje ramek na przedmioty"),
    FAR_MOBS(1, "Ukryj dalekie moby", "Moby dalej niż 24 bloki"),
    BACKGROUND(2, "Oszczędzaj w tle", "10 FPS, gdy gra jest w tle"),
    COUNTER(4, "Licznik FPS", "Pokazuje FPS na ekranie"),
    BOSSBAR(2, "Ukryj paski bossów", "Znikają paski u góry ekranu"),
    EFFECTS(2, "Ukryj ikony efektów", "Znikają ikony mikstur"),
    ORBS(3, "Ukryj kulki XP", "Nie rysuje doświadczenia"),
    PAINTINGS(3, "Ukryj obrazy", "Nie rysuje obrazów"),
    FALLING(3, "Ukryj spadające bloki", "Piasek i żwir w locie"),
    ANIMALS(3, "Ukryj zwierzęta", "Krowy, owce, świnie itp."),
    COORDS(4, "Koordynaty", "X, Y, Z na ekranie"),
    RAM(4, "Zużycie RAM", "Pamięć zajęta przez grę"),
    CLOCK(4, "Zegar", "Prawdziwa godzina"),
    PING(4, "Ping", "Opóźnienie do serwera"),
    ENCHANTS("Enchanty zbroi"),
    CPS_L("Lewy CPS"),
    CPS_R("Prawy CPS"),
    TOTEM("Licznik totemów"),
    GAPPLE("Złote jabłka"),
    EGAPPLE("Koxy"),
    PEARL("Perły"),
    ARROW("Strzały"),
    XPB("Butelki XP"),
    CRYSTAL("Kryształy"),
    OBSIDIAN("Obsydian"),
    WEB("Pajęczyny"),
    WIND("Wind charge"),
    POTION("Splash poty"),
    ARMOR("Armor HUD"),
    KEYS("Klawisze WASD"),
    EFFECTLIST("Czasy efektów"),
    HP("Życie"),
    DEF("Punkty zbroi"),
    FOOD("Głód"),
    SAT("Saturacja"),
    LEVEL("Poziom XP"),
    DIR("Kierunek"),
    BIOME("Biom"),
    DAY("Dzień świata"),
    TIME("Godzina w grze"),
    SPEED("Prędkość"),
    YAW("Obrót"),
    PITCH("Pochylenie"),
    LIGHT("Poziom światła"),
    CHUNK("Chunk"),
    NETHER("Kordy netheru"),
    ONLINE("Gracze online"),
    SERVER("Adres serwera"),
    SESSION("Czas sesji"),
    DATE("Data"),
    DURA("Trwałość w ręce"),
    HELD("Przedmiot w ręce"),
    OFFHAND("Druga ręka"),
    BLOCK("Patrzysz na blok"),
    DIST("Dystans do celu"),
    SLOTS("Wolne sloty"),
    ENTITIES("Liczba obiektów");

    public final int tab;
    public final String title, info;
    public boolean on;

    Opt(String title) {
        this(4, title, "");
    }

    Opt(int tab, String title, String info) {
        this.tab = tab;
        this.title = title;
        this.info = info;
    }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("kseni.properties");
    private static final Properties DATA = new Properties();

    static void load() {
        ENCHANTS.on = true;
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            DATA.load(r);
        } catch (IOException ignored) {
        }
        for (Opt o : values()) o.on = Boolean.parseBoolean(DATA.getProperty(o.name(), String.valueOf(o.on)));
    }

    static int theme() {
        return Math.floorMod(Integer.parseInt(DATA.getProperty("theme", "0")), 5);
    }

    static void setTheme(int theme) {
        DATA.setProperty("theme", String.valueOf(theme));
        save();
    }

    static void save() {
        for (Opt o : values()) DATA.setProperty(o.name(), String.valueOf(o.on));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            DATA.store(w, "By Kseni");
        } catch (IOException ignored) {
        }
    }

    void flip() {
        on = !on;
        if (this == POTATO) potato();
        save();
    }

    private static void potato() {
        GameOptions o = MinecraftClient.getInstance().options;
        boolean on = POTATO.on;
        if (on) {
            DATA.setProperty("view", String.valueOf(o.getViewDistance().getValue()));
            DATA.setProperty("fancy", String.valueOf(o.getGraphicsMode().getValue() != GraphicsMode.FAST));
            DATA.setProperty("ao", String.valueOf(o.getAo().getValue()));
            DATA.setProperty("shadows", String.valueOf(o.getEntityShadows().getValue()));
        }
        o.getViewDistance().setValue(on ? 4 : Integer.parseInt(DATA.getProperty("view", "8")));
        boolean fancy = !on && Boolean.parseBoolean(DATA.getProperty("fancy", "true"));
        o.getGraphicsMode().setValue(fancy ? GraphicsMode.FANCY : GraphicsMode.FAST);
        o.getAo().setValue(!on && Boolean.parseBoolean(DATA.getProperty("ao", "true")));
        o.getEntityShadows().setValue(!on && Boolean.parseBoolean(DATA.getProperty("shadows", "true")));
        o.getCloudRenderMode().setValue(on ? CloudRenderMode.OFF : CloudRenderMode.FANCY);
        PARTICLES.on = on;
        WEATHER.on = on;
        o.write();
    }
}
