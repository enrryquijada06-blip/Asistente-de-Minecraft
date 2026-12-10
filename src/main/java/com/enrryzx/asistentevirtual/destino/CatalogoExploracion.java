package com.enrryzx.asistentevirtual.destino;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class CatalogoExploracion {

    public static final String OVERWORLD = "minecraft:overworld";
    public static final String NETHER = "minecraft:the_nether";
    public static final String END = "minecraft:the_end";

    public record Entrada(DestinoActivo.Tipo tipo, String nombre, String dimension, List<String> ids, String etiqueta) {

        public String comando() {
            if (etiqueta != null) {
                return "#minecraft:" + etiqueta;
            }
            return "minecraft:" + ids.get(0);
        }
    }

    private static final List<Entrada> TODAS = new ArrayList<>();

    private CatalogoExploracion() {
    }

    private static void est(String nombre, String dimension, String etiqueta, String... ids) {
        TODAS.add(new Entrada(DestinoActivo.Tipo.ESTRUCTURA, nombre, dimension, List.of(ids), etiqueta));
    }

    private static void bio(String id, String nombre, String dimension) {
        TODAS.add(new Entrada(DestinoActivo.Tipo.BIOMA, nombre, dimension, List.of(id), null));
    }

    static {
        est("Aldea", OVERWORLD, "village",
                "village_plains", "village_desert", "village_savanna", "village_snowy", "village_taiga");
        est("Puesto de saqueadores", OVERWORLD, null, "pillager_outpost");
        est("Mansi\u00f3n del bosque", OVERWORLD, null, "mansion");
        est("Monumento oce\u00e1nico", OVERWORLD, null, "monument");
        est("Templo del desierto", OVERWORLD, null, "desert_pyramid");
        est("Templo de la jungla", OVERWORLD, null, "jungle_pyramid");
        est("Escarcha (Igl\u00fa)", OVERWORLD, null, "igloo");
        est("Caba\u00f1a de bruja", OVERWORLD, null, "swamp_hut");
        est("Fortaleza (stronghold)", OVERWORLD, null, "stronghold");
        est("Ciudad ancestral", OVERWORLD, null, "ancient_city");
        est("C\u00e1mara de pruebas", OVERWORLD, null, "trial_chambers");
        est("Tesoro enterrado", OVERWORLD, null, "buried_treasure");
        est("Naufragio", OVERWORLD, "shipwreck", "shipwreck", "shipwreck_beached");
        est("Ruinas oce\u00e1nicas", OVERWORLD, "ocean_ruin", "ocean_ruin_cold", "ocean_ruin_warm");
        est("Portal en ruinas", OVERWORLD, "ruined_portal",
                "ruined_portal", "ruined_portal_desert", "ruined_portal_jungle",
                "ruined_portal_swamp", "ruined_portal_mountain", "ruined_portal_ocean");
        est("Mina abandonada", OVERWORLD, "mineshaft", "mineshaft", "mineshaft_mesa");
        est("Ruinas de senda", OVERWORLD, null, "trail_ruins");
        est("Fortaleza del Nether", NETHER, null, "fortress");
        est("Basti\u00f3n", NETHER, null, "bastion_remnant");
        est("Portal en ruinas", NETHER, null, "ruined_portal_nether");
        est("Ciudad del End", END, null, "end_city");

        bio("plains", "Llanura", OVERWORLD);
        bio("sunflower_plains", "Llanura de girasoles", OVERWORLD);
        bio("snowy_plains", "Llanura nevada", OVERWORLD);
        bio("ice_spikes", "Picos de hielo", OVERWORLD);
        bio("desert", "Desierto", OVERWORLD);
        bio("swamp", "Pantano", OVERWORLD);
        bio("mangrove_swamp", "Manglar", OVERWORLD);
        bio("forest", "Bosque", OVERWORLD);
        bio("flower_forest", "Bosque de flores", OVERWORLD);
        bio("birch_forest", "Bosque de abedules", OVERWORLD);
        bio("dark_forest", "Bosque oscuro", OVERWORLD);
        bio("pale_garden", "Jard\u00edn p\u00e1lido", OVERWORLD);
        bio("old_growth_birch_forest", "Bosque de abedules antiguo", OVERWORLD);
        bio("old_growth_pine_taiga", "Taiga de pinos antiguos", OVERWORLD);
        bio("old_growth_spruce_taiga", "Taiga de abetos antiguos", OVERWORLD);
        bio("taiga", "Taiga", OVERWORLD);
        bio("snowy_taiga", "Taiga nevada", OVERWORLD);
        bio("savanna", "Sabana", OVERWORLD);
        bio("savanna_plateau", "Meseta de sabana", OVERWORLD);
        bio("windswept_hills", "Colinas ventosas", OVERWORLD);
        bio("windswept_forest", "Bosque ventoso", OVERWORLD);
        bio("windswept_savanna", "Sabana ventosa", OVERWORLD);
        bio("jungle", "Jungla", OVERWORLD);
        bio("sparse_jungle", "Jungla dispersa", OVERWORLD);
        bio("bamboo_jungle", "Jungla de bamb\u00fa", OVERWORLD);
        bio("badlands", "Badlands", OVERWORLD);
        bio("eroded_badlands", "Badlands erosionadas", OVERWORLD);
        bio("wooded_badlands", "Badlands arboladas", OVERWORLD);
        bio("meadow", "Pradera", OVERWORLD);
        bio("cherry_grove", "Cerezal", OVERWORLD);
        bio("grove", "Arboleda", OVERWORLD);
        bio("snowy_slopes", "Laderas nevadas", OVERWORLD);
        bio("frozen_peaks", "Picos helados", OVERWORLD);
        bio("jagged_peaks", "Picos escarpados", OVERWORLD);
        bio("stony_peaks", "Picos rocosos", OVERWORLD);
        bio("river", "R\u00edo", OVERWORLD);
        bio("frozen_river", "R\u00edo helado", OVERWORLD);
        bio("beach", "Playa", OVERWORLD);
        bio("snowy_beach", "Playa nevada", OVERWORLD);
        bio("stony_shore", "Costa rocosa", OVERWORLD);
        bio("warm_ocean", "Oc\u00e9ano c\u00e1lido", OVERWORLD);
        bio("lukewarm_ocean", "Oc\u00e9ano templado", OVERWORLD);
        bio("deep_lukewarm_ocean", "Oc\u00e9ano templado profundo", OVERWORLD);
        bio("ocean", "Oc\u00e9ano", OVERWORLD);
        bio("deep_ocean", "Oc\u00e9ano profundo", OVERWORLD);
        bio("cold_ocean", "Oc\u00e9ano fr\u00edo", OVERWORLD);
        bio("deep_cold_ocean", "Oc\u00e9ano fr\u00edo profundo", OVERWORLD);
        bio("frozen_ocean", "Oc\u00e9ano helado", OVERWORLD);
        bio("deep_frozen_ocean", "Oc\u00e9ano helado profundo", OVERWORLD);
        bio("mushroom_fields", "Campos de hongos", OVERWORLD);
        bio("dripstone_caves", "Cuevas de espeleotemas", OVERWORLD);
        bio("lush_caves", "Cuevas frondosas", OVERWORLD);
        bio("deep_dark", "Oscuridad profunda", OVERWORLD);

        bio("nether_wastes", "P\u00e1ramos del Nether", NETHER);
        bio("soul_sand_valley", "Valle de arena de almas", NETHER);
        bio("crimson_forest", "Bosque carmes\u00ed", NETHER);
        bio("warped_forest", "Bosque distorsionado", NETHER);
        bio("basalt_deltas", "Deltas de basalto", NETHER);

        bio("the_end", "El End", END);
        bio("end_highlands", "Tierras altas del End", END);
        bio("end_midlands", "Tierras medias del End", END);
        bio("small_end_islands", "Islas peque\u00f1as del End", END);
        bio("end_barrens", "Yermos del End", END);
    }

    public static String normalizar(String texto) {
        String n = Normalizer.normalize(texto, Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).replace('_', ' ').trim();
    }

    public static String dimensionBase(String dimension) {
        if (NETHER.equals(dimension) || END.equals(dimension)) {
            return dimension;
        }
        return OVERWORLD;
    }

    public static List<Entrada> buscar(String consulta, String dimension, DestinoActivo.Tipo tipo) {
        String dim = dimensionBase(dimension);
        String[] palabras = normalizar(consulta).split("\\s+");
        List<Entrada> salida = new ArrayList<>();
        for (Entrada e : TODAS) {
            if (e.tipo() != tipo || !e.dimension().equals(dim)) {
                continue;
            }
            String texto = normalizar(e.nombre() + " " + String.join(" ", e.ids()));
            boolean coincide = true;
            for (String p : palabras) {
                if (!p.isEmpty() && !texto.contains(p)) {
                    coincide = false;
                    break;
                }
            }
            if (coincide) {
                salida.add(e);
            }
        }
        return salida;
    }
  }
