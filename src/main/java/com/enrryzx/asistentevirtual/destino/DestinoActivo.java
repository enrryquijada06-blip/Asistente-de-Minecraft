package com.enrryzx.asistentevirtual.destino;

public final class DestinoActivo {

    public enum Tipo { ESTRUCTURA, BIOMA }

    private static final String[] BRUJULA = {"N", "NE", "E", "SE", "S", "SO", "O", "NO"};
    private static final String[] FLECHAS = {
            "\u2191", "\u2197", "\u2192", "\u2198", "\u2193", "\u2199", "\u2190", "\u2196"
    };

    private static boolean activo = false;
    private static String nombre = "";
    private static Tipo tipo = Tipo.ESTRUCTURA;
    private static int x = 0;
    private static int z = 0;
    private static String dimension = "minecraft:overworld";

    private DestinoActivo() {
    }

    public static void fijar(String nuevoNombre, Tipo nuevoTipo, int nuevoX, int nuevoZ, String nuevaDimension) {
        nombre = nuevoNombre;
        tipo = nuevoTipo;
        x = nuevoX;
        z = nuevoZ;
        dimension = nuevaDimension;
        activo = true;
    }

    public static void limpiar() {
        activo = false;
    }

    public static boolean activo() {
        return activo;
    }

    public static String nombre() {
        return nombre;
    }

    public static Tipo tipo() {
        return tipo;
    }

    public static int x() {
        return x;
    }

    public static int z() {
        return z;
    }

    public static String dimension() {
        return dimension;
    }

    public static double distancia(double px, double pz) {
        return distanciaA(x, z, px, pz);
    }

    public static double distanciaA(int destinoX, int destinoZ, double px, double pz) {
        double dx = destinoX + 0.5 - px;
        double dz = destinoZ + 0.5 - pz;
        return Math.sqrt(dx * dx + dz * dz);
    }

    public static String brujula(double px, double pz) {
        return brujulaA(x, z, px, pz);
    }

    public static String brujulaA(int destinoX, int destinoZ, double px, double pz) {
        double dx = destinoX + 0.5 - px;
        double dz = destinoZ + 0.5 - pz;
        double angulo = Math.toDegrees(Math.atan2(dx, -dz));
        int indice = (int) Math.round(angulo / 45.0);
        indice = ((indice % 8) + 8) % 8;
        return BRUJULA[indice];
    }

    public static String flecha(double px, double pz, float yaw) {
        return flechaA(x, z, px, pz, yaw);
    }

    public static String flechaA(int destinoX, int destinoZ, double px, double pz, float yaw) {
        double dx = destinoX + 0.5 - px;
        double dz = destinoZ + 0.5 - pz;
        double yawObjetivo = Math.toDegrees(Math.atan2(-dx, dz));
        double relativo = yawObjetivo - yaw;
        relativo = ((relativo % 360.0) + 540.0) % 360.0 - 180.0;
        int indice = (int) Math.round(relativo / 45.0);
        indice = ((indice % 8) + 8) % 8;
        return FLECHAS[indice];
    }

    public static String formatoDistancia(double metros) {
        if (metros < 1000.0) {
            return ((int) Math.round(metros)) + " m";
        }
        return String.format(java.util.Locale.ROOT, "%.1f km", metros / 1000.0);
    }
}
