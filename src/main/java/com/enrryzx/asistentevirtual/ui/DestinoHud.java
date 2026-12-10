package com.enrryzx.asistentevirtual.ui;

import com.enrryzx.asistentevirtual.destino.DestinoActivo;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;

public final class DestinoHud {

    private static final int Y_BASE = 8;

    private static boolean registrado = false;
    private static float aparicion = 0.0f;
    private static long ultimo = 0L;

    private DestinoHud() {
    }

    public static void registrar() {
        if (registrado) {
            return;
        }
        registrado = true;
        HudRenderCallback.EVENT.register(DestinoHud::dibujar);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("destino")
                        .executes(ctx -> {
                            if (DestinoActivo.activo()) {
                                ctx.getSource().sendFeedback(Text.literal("Destino: " + DestinoActivo.nombre()
                                        + " (X " + DestinoActivo.x() + ", Z " + DestinoActivo.z() + ")"));
                            } else {
                                ctx.getSource().sendFeedback(Text.literal("No hay destino fijado."));
                            }
                            return 1;
                        })
                        .then(ClientCommandManager.literal("limpiar")
                                .executes(ctx -> {
                                    DestinoActivo.limpiar();
                                    ctx.getSource().sendFeedback(Text.literal("Destino limpiado."));
                                    return 1;
                                }))));
    }

    private static void dibujar(DrawContext c, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();

        long ahora = System.nanoTime();
        float dt = ultimo == 0L ? 0.016f : Math.min(0.1f, (ahora - ultimo) / 1_000_000_000f);
        ultimo = ahora;
        aparicion = CristalUI.suavizar(aparicion, DestinoActivo.activo() ? 1.0f : 0.0f, 10.0f, dt);

        if (aparicion < 0.05f || mc.player == null || mc.world == null || mc.options.hudHidden) {
            return;
        }

        TextRenderer tr = mc.textRenderer;
        double px = mc.player.getX();
        double pz = mc.player.getZ();

        String linea1 = DestinoActivo.nombre();
        String linea2;
        String flecha;
        String dimensionActual = mc.world.getRegistryKey().getValue().toString();
        if (!dimensionActual.equals(DestinoActivo.dimension())) {
            linea2 = "Otra dimensi\u00f3n";
            flecha = "?";
        } else {
            double d = DestinoActivo.distancia(px, pz);
            if (d < 6.0) {
                linea2 = "\u00a1Has llegado!";
                flecha = "\u2022";
            } else {
                linea2 = DestinoActivo.formatoDistancia(d) + "  \u00b7  " + DestinoActivo.brujula(px, pz);
                flecha = DestinoActivo.flecha(px, pz, mc.player.getYaw());
            }
        }

        int ancho = Math.max(tr.getWidth(linea1), tr.getWidth(linea2)) + 40;
        int alto = 28;
        int x = (mc.getWindow().getScaledWidth() - ancho) / 2;
        int y = Y_BASE - (int) ((1.0f - aparicion) * 10.0f);

        CristalUI.rectRedondeado(c, x, y, ancho, alto, 10, CristalUI.conAlfa(0x101826, (int) (0xA0 * aparicion)));
        CristalUI.rectRedondeado(c, x + 1, y + 1, ancho - 2, alto / 3, 9, CristalUI.conAlfa(0xFFFFFF, (int) (0x18 * aparicion)));
        CristalUI.borde(c, x, y, ancho, alto, 10, CristalUI.conAlfa(0xFFFFFF, (int) (0x50 * aparicion)));

        CristalUI.rectRedondeado(c, x + 5, y + 4, 20, 20, 10, CristalUI.conAlfa(0x5AC8FA, (int) (0x55 * aparicion)));
        CristalUI.borde(c, x + 5, y + 4, 20, 20, 10, CristalUI.conAlfa(0x9FE8FF, (int) (0xA0 * aparicion)));
        c.drawText(tr, flecha, x + 5 + (20 - tr.getWidth(flecha)) / 2, y + 4 + 6,
                CristalUI.conAlfa(0xFFFFFF, (int) (255 * aparicion)), false);

        c.drawText(tr, linea1, x + 32, y + 5, CristalUI.conAlfa(0xFFFFFF, (int) (255 * aparicion)), false);
        c.drawText(tr, linea2, x + 32, y + 16, CristalUI.conAlfa(0xB8C4D8, (int) (255 * aparicion)), false);
    }
}
