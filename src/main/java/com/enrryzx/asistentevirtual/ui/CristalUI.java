package com.enrryzx.asistentevirtual.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class CristalUI {

    private CristalUI() {
    }

    public static float suavizar(float actual, float objetivo, float velocidad, float dt) {
        return actual + (objetivo - actual) * (1.0f - (float) Math.exp(-velocidad * dt));
    }

    public static int conAlfa(int rgb, int alfa) {
        int a = Math.max(0, Math.min(255, alfa));
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    private static int inset(int fila, int alto, int radio) {
        int borde = Math.min(fila, alto - 1 - fila);
        if (borde >= radio) {
            return 0;
        }
        double d = radio - borde - 0.5;
        double dx = Math.sqrt(Math.max(0.0, radio * radio - d * d));
        return (int) Math.ceil(radio - dx);
    }

    public static void rectRedondeado(DrawContext c, int x, int y, int w, int h, int radio, int color) {
        int r = Math.max(0, Math.min(radio, Math.min(w, h) / 2));
        for (int dy = 0; dy < r; dy++) {
            int in = inset(dy, h, r);
            c.fill(x + in, y + dy, x + w - in, y + dy + 1, color);
            c.fill(x + in, y + h - 1 - dy, x + w - in, y + h - dy, color);
        }
        if (h - 2 * r > 0) {
            c.fill(x, y + r, x + w, y + h - r, color);
        }
    }

    public static void borde(DrawContext c, int x, int y, int w, int h, int radio, int color) {
        int r = Math.max(1, Math.min(radio, Math.min(w, h) / 2));
        int i0 = inset(0, h, r);
        c.fill(x + i0, y, x + w - i0, y + 1, color);
        c.fill(x + i0, y + h - 1, x + w - i0, y + h, color);
        for (int dy = 1; dy < r; dy++) {
            int a = inset(dy, h, r);
            int b = inset(dy - 1, h, r);
            int ancho = Math.max(1, b - a + 1);
            c.fill(x + a, y + dy, x + a + ancho, y + dy + 1, color);
            c.fill(x + w - a - ancho, y + dy, x + w - a, y + dy + 1, color);
            c.fill(x + a, y + h - 1 - dy, x + a + ancho, y + h - dy, color);
            c.fill(x + w - a - ancho, y + h - 1 - dy, x + w - a, y + h - dy, color);
        }
        if (h - 2 * r > 0) {
            c.fill(x, y + r, x + 1, y + h - r, color);
            c.fill(x + w - 1, y + r, x + w, y + h - r, color);
        }
    }

    public static void panel(DrawContext c, int x, int y, int w, int h, int radio, int alfaBase) {
        rectRedondeado(c, x, y, w, h, radio, conAlfa(0x101826, alfaBase));
        rectRedondeado(c, x + 1, y + 1, w - 2, Math.max(4, h / 3), Math.max(1, radio - 1), conAlfa(0xFFFFFF, 0x16));
        borde(c, x, y, w, h, radio, conAlfa(0xFFFFFF, 0x50));
    }

    public static final class Boton extends ButtonWidget {

        private float hover = 0.0f;
        private long ultimo = 0L;
        private boolean seleccionado = false;
        private boolean plano = false;

        public Boton(int x, int y, int w, int h, Text texto, ButtonWidget.PressAction accion) {
            super(x, y, w, h, texto, accion, DEFAULT_NARRATION_SUPPLIER);
        }

        public void setSeleccionado(boolean valor) {
            this.seleccionado = valor;
        }

        public void setPlano(boolean valor) {
            this.plano = valor;
        }

        public void mostrar(boolean valor) {
            this.visible = valor;
        }

        @Override
        public void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
            long ahora = System.nanoTime();
            float dt = ultimo == 0L ? 0.016f : Math.min(0.1f, (ahora - ultimo) / 1_000_000_000f);
            ultimo = ahora;
            hover = suavizar(hover, (isHovered() && this.active) ? 1.0f : 0.0f, 14.0f, dt);

            int x = getX();
            int y = getY();
            int w = getWidth();
            int h = getHeight();
            int r = Math.min(h / 2, 9);

            int relleno;
            if (plano) {
                relleno = (int) (hover * 0x20);
            } else {
                relleno = (int) (0x1C + hover * 0x24) + (seleccionado ? 0x28 : 0);
            }
            if (relleno > 0) {
                rectRedondeado(c, x, y, w, h, r, conAlfa(0xFFFFFF, relleno));
            }
            if (!plano) {
                int alfaBorde = (int) (0x38 + hover * 0x48) + (seleccionado ? 0x30 : 0);
                borde(c, x, y, w, h, r, conAlfa(0xFFFFFF, alfaBorde));
            }

            TextRenderer tr = MinecraftClient.getInstance().textRenderer;
            Text texto = getMessage();
            int tw = tr.getWidth(texto);
            int color = this.active ? 0xFFFFFFFF : 0xFF7C869A;
            c.drawText(tr, texto, x + (w - tw) / 2, y + (h - 8) / 2, color, false);
        }
    }
                       }
