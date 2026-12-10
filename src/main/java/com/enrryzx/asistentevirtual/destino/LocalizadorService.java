package com.enrryzx.asistentevirtual.destino;

import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.structure.Structure;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LocalizadorService {

    public record Resultado(boolean ok, int x, int z, String dimension, String mensaje) {
    }

    public interface Callback {
        void alTerminar(Resultado resultado);
    }

    private static final Pattern COORDENADAS = Pattern.compile("\\[(-?\\d+), (~|-?\\d+), (-?\\d+)\\]");
    private static final int RADIO_ESTRUCTURA = 100;
    private static final int RADIO_BIOMA = 3200;
    private static final long TIMEOUT_MS = 12000L;

    private static boolean iniciado = false;
    private static boolean ocupado = false;
    private static boolean esperandoComando = false;
    private static Callback pendiente = null;
    private static String dimensionPendiente = "";
    private static long vence = 0L;

    private LocalizadorService() {
    }

    public static void iniciar() {
        if (iniciado) {
            return;
        }
        iniciado = true;
        ClientReceiveMessageEvents.GAME.register((mensaje, overlay) -> alRecibirMensaje(mensaje));
        ClientTickEvents.END_CLIENT_TICK.register(cliente -> {
            if (esperandoComando && pendiente != null && System.currentTimeMillis() > vence) {
                terminar(fallo("Sin respuesta del servidor. \u00bfTienes permisos para /locate?"));
            }
        });
    }

    public static boolean ocupado() {
        return ocupado;
    }

    public static boolean buscar(CatalogoExploracion.Entrada entrada, Callback callback) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (ocupado) {
            return false;
        }
        if (mc.player == null || mc.world == null) {
            callback.alTerminar(fallo("Entra a un mundo primero."));
            return true;
        }
        ocupado = true;
        pendiente = callback;
        esperandoComando = false;
        dimensionPendiente = mc.world.getRegistryKey().getValue().toString();

        IntegratedServer servidor = mc.getServer();
        if (servidor != null) {
            buscarLocal(mc, servidor, entrada);
        } else {
            buscarPorComando(mc, entrada);
        }
        return true;
    }

    private static void buscarLocal(MinecraftClient mc, IntegratedServer servidor, CatalogoExploracion.Entrada entrada) {
        ClientWorld mundoCliente = mc.world;
        RegistryKey<World> claveMundo = mundoCliente.getRegistryKey();
        BlockPos origen = mc.player.getBlockPos();
        String dimension = dimensionPendiente;

        servidor.execute(() -> {
            Resultado resultado;
            try {
                ServerWorld mundo = servidor.getWorld(claveMundo);
                if (mundo == null) {
                    resultado = fallo("Dimensi\u00f3n no disponible.");
                } else if (entrada.tipo() == DestinoActivo.Tipo.BIOMA) {
                    resultado = localizarBioma(mundo, entrada, origen, dimension);
                } else {
                    resultado = localizarEstructura(mundo, entrada, origen, dimension);
                }
            } catch (Throwable t) {
                resultado = fallo("Error al buscar: " + t.getClass().getSimpleName());
            }
            Resultado finalResultado = resultado;
            mc.execute(() -> terminar(finalResultado));
        });
    }

    private static Resultado localizarEstructura(ServerWorld mundo, CatalogoExploracion.Entrada entrada,
                                                 BlockPos origen, String dimension) {
        var registro = mundo.getRegistryManager().getOrThrow(RegistryKeys.STRUCTURE);
        List<RegistryEntry<Structure>> entradas = new ArrayList<>();
        for (String id : entrada.ids()) {
            RegistryKey<Structure> clave = RegistryKey.of(RegistryKeys.STRUCTURE, Identifier.of("minecraft", id));
            registro.getOptional(clave).ifPresent(entradas::add);
        }
        if (entradas.isEmpty()) {
            return fallo("Esta estructura no existe en esta versi\u00f3n.");
        }
        RegistryEntryList<Structure> lista = RegistryEntryList.of(entradas);
        Pair<BlockPos, RegistryEntry<Structure>> par = mundo.getChunkManager()
                .getChunkGenerator()
                .locateStructure(mundo, lista, origen, RADIO_ESTRUCTURA, false);
        if (par == null) {
            return fallo("No se encontr\u00f3 en un radio de " + RADIO_ESTRUCTURA + " chunks.");
        }
        BlockPos pos = par.getFirst();
        return new Resultado(true, pos.getX(), pos.getZ(), dimension, "");
    }

    private static Resultado localizarBioma(ServerWorld mundo, CatalogoExploracion.Entrada entrada,
                                            BlockPos origen, String dimension) {
        Identifier idBioma = Identifier.of("minecraft", entrada.ids().get(0));
        RegistryKey<Biome> clave = RegistryKey.of(RegistryKeys.BIOME, idBioma);
        Pair<BlockPos, RegistryEntry<Biome>> par = mundo.locateBiome(
                entry -> entry.matchesId(idBioma) || entry.getKey().map(k -> k.equals(clave)).orElse(false),
                origen, RADIO_BIOMA, 32, 64);
        if (par == null) {
            return fallo("No se encontr\u00f3 en un radio de " + RADIO_BIOMA + " bloques.");
        }
        BlockPos pos = par.getFirst();
        return new Resultado(true, pos.getX(), pos.getZ(), dimension, "");
    }

    private static void buscarPorComando(MinecraftClient mc, CatalogoExploracion.Entrada entrada) {
        ClientPlayNetworkHandler red = mc.getNetworkHandler();
        if (red == null) {
            terminar(fallo("Sin conexi\u00f3n con el servidor."));
            return;
        }
        String tipo = entrada.tipo() == DestinoActivo.Tipo.BIOMA ? "biome " : "structure ";
        esperandoComando = true;
        vence = System.currentTimeMillis() + TIMEOUT_MS;
        try {
            red.sendChatCommand("locate " + tipo + entrada.comando());
        } catch (Throwable t) {
            terminar(fallo("No se pudo enviar /locate."));
        }
    }

    private static void alRecibirMensaje(Text mensaje) {
        if (!esperandoComando || pendiente == null) {
            return;
        }
        if (!(mensaje.getContent() instanceof TranslatableTextContent contenido)) {
            return;
        }
        String clave = contenido.getKey();
        if (clave.startsWith("commands.locate")) {
            if (clave.endsWith(".success")) {
                Matcher m = COORDENADAS.matcher(mensaje.getString());
                if (m.find()) {
                    int x = Integer.parseInt(m.group(1));
                    int z = Integer.parseInt(m.group(3));
                    terminar(new Resultado(true, x, z, dimensionPendiente, ""));
                } else {
                    terminar(fallo("No pude leer las coordenadas de la respuesta."));
                }
            } else if (clave.endsWith("not_found")) {
                terminar(fallo("No se encontr\u00f3 en el radio de b\u00fasqueda."));
            } else {
                terminar(fallo("El servidor rechaz\u00f3 la b\u00fasqueda."));
            }
            return;
        }
        if (clave.startsWith("command.unknown") || clave.startsWith("command.failed")) {
            terminar(fallo("Sin permisos para usar /locate en este servidor."));
        }
    }

    private static void terminar(Resultado resultado) {
        Callback callback = pendiente;
        pendiente = null;
        ocupado = false;
        esperandoComando = false;
        if (callback != null) {
            callback.alTerminar(resultado);
        }
    }

    private static Resultado fallo(String mensaje) {
        return new Resultado(false, 0, 0, "", mensaje);
    }
            }
