package com.enrryzx.asistentevirtual.ui;

import com.enrryzx.asistentevirtual.destino.CatalogoExploracion;
import com.enrryzx.asistentevirtual.destino.CatalogoExploracion.Entrada;
import com.enrryzx.asistentevirtual.destino.DestinoActivo;
import com.enrryzx.asistentevirtual.destino.LocalizadorService;
import com.enrryzx.asistentevirtual.destino.LocalizadorService.Resultado;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class ExploracionPanel {

    public enum Pestana { COFRES, EXPLORAR }

    private static Pestana actual = Pestana.COFRES;
    private static String consulta = "";
    private static boolean modoBioma = false;
    private static int pagina = 0;
    private static Entrada seleccion = null;
    private static Resultado resultado = null;
    private static List<Entrada> resultados = new ArrayList<>();

    private final List<ClickableWidget> widgetsExplorar = new ArrayList<>();
    private final List<CristalUI.Boton> filas = new ArrayList<>();

    private Consumer<ClickableWidget> agregar;
    private Consumer<ClickableWidget> quitar;
    private Runnable alCambiar;

    private TextFieldWidget campo;
    private CristalUI.Boton btnCofres;
    private CristalUI.Boton btnExplorar;
    private CristalUI.Boton btnEstructuras;
    private CristalUI.Boton btnBiomas;
    private CristalUI.Boton btnPrev;
    private CristalUI.Boton btnNext;
    private CristalUI.Boton btnFijar;
    private CristalUI.Boton btnLimpiar;

    private int x;
    private int y;
    private int w;
    private int h;
    private int y0;
    private int yCampo;
    private int yFilas;
    private int yPager;
    private int nFilas = 4;

    private float indicador = -1.0f;
    private long ultimoFrame = 0L;

    public static Pestana actual() {
        return actual;
    }

    public static boolean esCofres() {
        return actual == Pestana.COFRES;
    }

    public static boolean esExplorar() {
        return actual == Pestana.EXPLORAR;
    }

    public void init(int px, int py, int pw, int ph,
                     Consumer<ClickableWidget> agregarWidget,
                     Consumer<ClickableWidget> quitarWidget,
                     Runnable alCambiarPestana) {
        this.x = px;
        this.y = py;
        this.w = pw;
        this.h = ph;
        this.agregar = agregarWidget;
        this.quitar = quitarWidget;
        this.alCambiar = alCambiarPestana;
        this.indicador = -1.0f;
        this.widgetsExplorar.clear();
        this.filas.clear();

        MinecraftClient mc = MinecraftClient.getInstance();

        int tabW = w / 2 - 2;
        btnCofres = new CristalUI.Boton(x + 2, y + 2, tabW, 16, Text.literal("Cofres"),
                b -> cambiarPestana(Pestana.COFRES));
        btnCofres.setPlano(true);
        btnExplorar = new CristalUI.Boton(x + w / 2, y + 2, tabW, 16, Text.literal("Estructuras / Biomas"),
                b -> cambiarPestana(Pestana.EXPLORAR));
        btnExplorar.setPlano(true);
        agregar.accept(btnCofres);
        agregar.accept(btnExplorar);

        y0 = y + 28;
        btnEstructuras = new CristalUI.Boton(x, y0, 82, 16, Text.literal("Estructuras"), b -> cambiarModo(false));
        btnBiomas = new CristalUI.Boton(x + 86, y0, 56, 16, Text.literal("Biomas"), b -> cambiarModo(true));
        registrarExplorar(btnEstructuras);
        registrarExplorar(btnBiomas);

        yCampo = y0 + 22;
        campo = new TextFieldWidget(mc.textRenderer, x + 8, yCampo + 6, w - 16, 10, Text.literal("Buscar"));
        campo.setDrawsBackground(false);
        campo.setMaxLength(40);
        campo.setText(consulta);
        actualizarPlaceholder();
        campo.setChangedListener(texto -> {
            consulta = texto;
            pagina = 0;
            reconstruirFilas();
        });
        registrarExplorar(campo);

        nFilas = Math.max(2, Math.min(7, (h - 155) / 23));
        yFilas = yCampo + 26;
        yPager = yFilas + nFilas * 23 + 2;

        btnPrev = new CristalUI.Boton(x, yPager, 22, 16, Text.literal("<"), b -> {
            if (pagina > 0) {
                pagina--;
                reconstruirFilas();
            }
        });
        btnNext = new CristalUI.Boton(x + w - 22, yPager, 22, 16, Text.literal(">"), b -> {
            if (pagina < paginas() - 1) {
                pagina++;
                reconstruirFilas();
            }
        });
        registrarExplorar(btnPrev);
        registrarExplorar(btnNext);

        int yBot = y + h - 20;
        int mitad = (w - 4) / 2;
        btnFijar = new CristalUI.Boton(x, yBot, mitad, 18, Text.literal("Fijar destino"), b -> fijarDestino());
        btnLimpiar = new CristalUI.Boton(x + mitad + 4, yBot, mitad, 18, Text.literal("Limpiar marcador"),
                b -> DestinoActivo.limpiar());
        registrarExplorar(btnFijar);
        registrarExplorar(btnLimpiar);

        reconstruirFilas();
        aplicarVisibilidad();
    }

    private void registrarExplorar(ClickableWidget widget) {
        widgetsExplorar.add(widget);
        agregar.accept(widget);
    }

    private void cambiarPestana(Pestana nueva) {
        actual = nueva;
        aplicarVisibilidad();
        if (alCambiar != null) {
            alCambiar.run();
        }
    }

    private void aplicarVisibilidad() {
        boolean visible = actual == Pestana.EXPLORAR;
        for (ClickableWidget widget : widgetsExplorar) {
            widget.visible = visible;
        }
        for (CristalUI.Boton fila : filas) {
            fila.mostrar(visible);
        }
        if (!visible && campo != null) {
            campo.setFocused(false);
        }
    }

    private void cambiarModo(boolean bioma) {
        modoBioma = bioma;
        pagina = 0;
        seleccion = null;
        resultado = null;
        actualizarPlaceholder();
        reconstruirFilas();
    }

    private void actualizarPlaceholder() {
        if (campo != null) {
            campo.setPlaceholder(Text.literal(modoBioma ? "Buscar bioma..." : "Buscar estructura..."));
        }
    }

    private int paginas() {
        return Math.max(1, (resultados.size() + nFilas - 1) / nFilas);
    }

    private static String dimensionActual() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) {
            return CatalogoExploracion.OVERWORLD;
        }
        return mc.world.getRegistryKey().getValue().toString();
    }

    private static String nombreDimension(String dimension) {
        String base = CatalogoExploracion.dimensionBase(dimension);
        if (CatalogoExploracion.NETHER.equals(base)) {
            return "Nether";
        }
        if (CatalogoExploracion.END.equals(base)) {
            return "End";
        }
        return "Overworld";
    }

    private void reconstruirFilas() {
        if (agregar == null) {
            return;
        }
        for (CristalUI.Boton fila : filas) {
            quitar.accept(fila);
        }
        filas.clear();

        DestinoActivo.Tipo tipo = modoBioma ? DestinoActivo.Tipo.BIOMA : DestinoActivo.Tipo.ESTRUCTURA;
        resultados = CatalogoExploracion.buscar(consulta, dimensionActual(), tipo);

        int total = paginas();
        if (pagina >= total) {
            pagina = total - 1;
        }
        if (pagina < 0) {
            pagina = 0;
        }

        for (int i = 0; i < nFilas; i++) {
            int indice = pagina * nFilas + i;
            if (indice >= resultados.size()) {
                break;
            }
            Entrada entrada = resultados.get(indice);
            CristalUI.Boton fila = new CristalUI.Boton(x, yFilas + i * 23, w, 20,
                    Text.literal(entrada.nombre()), b -> seleccionar(entrada));
            fila.mostrar(actual == Pestana.EXPLORAR);
            filas.add(fila);
            agregar.accept(fila);
        }
    }

    private void seleccionar(Entrada entrada) {
        seleccion = entrada;
        resultado = null;
        boolean aceptada = LocalizadorService.buscar(entrada, r -> {
            if (seleccion == entrada) {
                resultado = r;
            }
        });
        if (!aceptada) {
            resultado = new Resultado(false, 0, 0, "", "Espera: hay otra b\u00fasqueda en curso.");
        }
    }

    private void fijarDestino() {
        if (seleccion != null && resultado != null && resultado.ok()) {
            DestinoActivo.fijar(seleccion.nombre(), seleccion.tipo(), resultado.x(), resultado.z(), resultado.dimension());
        }
    }

    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        long ahora = System.nanoTime();
        float dt = ultimoFrame == 0L ? 0.016f : Math.min(0.1f, (ahora - ultimoFrame) / 1_000_000_000f);
        ultimoFrame = ahora;

        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer tr = mc.textRenderer;

        CristalUI.rectRedondeado(c, x, y, w, 20, 10, CristalUI.conAlfa(0xFFFFFF, 0x22));
        CristalUI.borde(c, x, y, w, 20, 10, CristalUI.conAlfa(0xFFFFFF, 0x3C));
        float objetivo = actual == Pestana.COFRES ? x + 2 : x + w / 2;
        indicador = indicador < 0.0f ? objetivo : CristalUI.suavizar(indicador, objetivo, 16.0f, dt);
        int tabW = w / 2 - 2;
        int ix = Math.round(indicador);
        CristalUI.rectRedondeado(c, ix, y + 2, tabW, 16, 8, CristalUI.conAlfa(0xFFFFFF, 0x40));
        CristalUI.borde(c, ix, y + 2, tabW, 16, 8, CristalUI.conAlfa(0xFFFFFF, 0x70));

        if (actual != Pestana.EXPLORAR) {
            return;
        }

        btnEstructuras.setSeleccionado(!modoBioma);
        btnBiomas.setSeleccionado(modoBioma);

        if (modoBioma && mc.player != null && mc.world != null) {
            var entradaBioma = mc.world.getBiome(mc.player.getBlockPos());
            String nombreBioma = entradaBioma.getKey()
                    .map(k -> Text.translatable("biome." + k.getValue().getNamespace() + "." + k.getValue().getPath()).getString())
                    .orElse("?");
            String texto = tr.trimToWidth("Est\u00e1s en: " + nombreBioma, Math.max(20, w - 150));
            c.drawText(tr, texto, x + w - tr.getWidth(texto), y0 + 4, 0xFF9FE8FF, false);
        }

        boolean enfocado = campo.isFocused();
        CristalUI.rectRedondeado(c, x, yCampo, w, 20, 8, CristalUI.conAlfa(0xFFFFFF, enfocado ? 0x30 : 0x1C));
        CristalUI.borde(c, x, yCampo, w, 20, 8, CristalUI.conAlfa(0xFFFFFF, enfocado ? 0x90 : 0x40));

        for (int i = 0; i < filas.size(); i++) {
            int indice = pagina * nFilas + i;
            Entrada entrada = indice < resultados.size() ? resultados.get(indice) : null;
            filas.get(i).setSeleccionado(entrada != null && entrada == seleccion);
        }
        if (resultados.isEmpty()) {
            c.drawText(tr, "Sin coincidencias en esta dimensi\u00f3n.", x + 8, yFilas + 6, 0xFFB8C4D8, false);
        }

        int total = paginas();
        String pie = (pagina + 1) + "/" + total + "  \u00b7  " + nombreDimension(dimensionActual());
        c.drawText(tr, pie, x + (w - tr.getWidth(pie)) / 2, yPager + 4, 0xFFB8C4D8, false);

        btnPrev.active = pagina > 0;
        btnNext.active = pagina < total - 1;
        btnFijar.active = seleccion != null && resultado != null && resultado.ok();
        btnLimpiar.active = DestinoActivo.activo();

        int ys = yPager + 20;
        String l1;
        String l2 = null;
        int color1 = 0xFFFFFFFF;

        if (seleccion == null) {
            l1 = "Elige una opci\u00f3n de la lista para buscarla.";
            color1 = 0xFFB8C4D8;
        } else if (resultado == null) {
            int puntos = 1 + (int) ((System.currentTimeMillis() / 400L) % 3L);
            l1 = "Buscando " + seleccion.nombre() + ".".repeat(puntos);
        } else if (!resultado.ok()) {
            l1 = resultado.mensaje();
            color1 = 0xFFFF9A9A;
        } else {
            l1 = seleccion.nombre() + "   X " + resultado.x() + "   Z " + resultado.z();
            if (mc.player != null && resultado.dimension().equals(dimensionActual())) {
                double d = DestinoActivo.distanciaA(resultado.x(), resultado.z(), mc.player.getX(), mc.player.getZ());
                String brujula = DestinoActivo.brujulaA(resultado.x(), resultado.z(), mc.player.getX(), mc.player.getZ());
                String flecha = DestinoActivo.flechaA(resultado.x(), resultado.z(), mc.player.getX(), mc.player.getZ(), mc.player.getYaw());
                l2 = DestinoActivo.formatoDistancia(d) + "  \u00b7  " + brujula + " " + flecha;
            } else {
                l2 = "Est\u00e1 en otra dimensi\u00f3n.";
            }
        }

        c.drawText(tr, tr.trimToWidth(l1, w), x, ys, color1, false);
        if (l2 != null) {
            c.drawText(tr, tr.trimToWidth(l2, w), x, ys + 11, 0xFF9FE8FF, false);
        }
        if (DestinoActivo.activo()) {
            c.drawText(tr, tr.trimToWidth("Destino fijado: " + DestinoActivo.nombre(), w), x, ys + 22, 0xFFA8F0B8, false);
        }
    }
          }
