package co.piieel.catalogo.entity;

public enum Plataforma {
    TIKTOK("TikTok"), INSTAGRAM("Instagram");

    private final String nombre;

    Plataforma(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
