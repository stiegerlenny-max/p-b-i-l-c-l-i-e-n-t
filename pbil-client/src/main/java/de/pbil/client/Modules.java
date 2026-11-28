package de.pbil.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Liste aller Module + Tick/Render-Verteilung. Ein Modul, das einen Fehler wirft, wird abgeschaltet statt das Spiel zu beenden. */
public final class Modules {
    private static final List<Module> ALL = new ArrayList<>();
    private static final java.util.Set<String> REPORTED = new java.util.HashSet<>();

    public static void init() {
        CombatModules.register(ALL);
        MovementModules.register(ALL);
        PlayerModules.register(ALL);
        RenderModules.register(ALL);
        HudModules.register(ALL);
        CombatExtra.register(ALL);
        MovementExtra.register(ALL);
        MiscModules.register(ALL);
        DonutModules.register(ALL);
        MinerModules.register(ALL);
        BaseModules.register(ALL);
        RenderExtra.register(ALL);
        VisualModules.register(ALL);
        ClientExtra.register(ALL);
        MacroModules.register(ALL);
        CameraModules.register(ALL);
        ExtraModules.register(ALL);
        Config.load();
    }

    public static List<Module> all() {
        return ALL;
    }

    public static Module find(String name) {
        for (Module m : ALL) {
            if (m.name.equals(name)) {
                return m;
            }
        }
        return null;
    }

    public static void preTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        for (Module m : ALL) {
            if (m.enabled) {
                try {
                    m.onPreTick();
                } catch (Throwable t) {
                    fail(m, t);
                }
            }
        }
    }

    public static List<Module> in(Category c) {
        List<Module> l = new ArrayList<>();
        for (Module m : ALL) {
            if (m.category == c) {
                l.add(m);
            }
        }
        return l;
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        for (Module m : ALL) {
            if (m.bind >= 0) {
                boolean d = Keys.down(m.bind);
                if (d && !m.bindHeld && mc.screen == null) {
                    m.toggle();
                }
                m.bindHeld = d;
            }
        }
        for (Module m : ALL) {
            if (m.enabled) {
                try {
                    m.onTick();
                } catch (Throwable t) {
                    fail(m, t);
                }
            }
        }
    }

    public static void render(GuiGraphics g, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) {
            return;
        }
        Hud.reset();
        for (Module m : ALL) {
            if (m.enabled) {
                try {
                    m.onRender(g, partial);
                } catch (Throwable t) {
                    // Zeichenfehler schalten das Modul NICHT mehr ab (sonst verschwindet das ESP "auf einmal"), sie werden nur einmal gemeldet
                    if (REPORTED.add(m.name)) {
                        PbilClient.LOGGER.error("Zeichenfehler in Modul " + m.name, t);
                        Util.say("Zeichenfehler in " + m.name + ": " + t + " (steht im Log)");
                    }
                }
            }
        }
    }

    private static void fail(Module m, Throwable t) {
        PbilClient.LOGGER.error("Modul " + m.name + " wurde wegen eines Fehlers abgeschaltet", t);
        m.enabled = false;
        try {
            m.onDisable();
        } catch (Throwable ignored) {
            // nichts weiter tun
        }
    }

    private Modules() {
    }
}
