package uz.olov;

public enum Module {
    FPS("FPS", true), COORDS("Koordinata", true), CPS("CPS", true), ARMOR("Armor", true),
    FULLBRIGHT("Fullbright", true), SPRINT("Toggle Sprint", true), MINIMAP("Minimap", true),
    TRAIL("Trail", false), HALO("Halo", false), WINGS("Qanotlar", false), ORBIT("Orbita", false),
    RING("Oyoq halqasi", false), HAT("Konus shlyapa", false), SNOW("Qor yog'ishi", false);

    public final String title;
    public boolean on;

    Module(String title, boolean on) { this.title = title; this.on = on; }

    public boolean cosmetic() { return ordinal() >= TRAIL.ordinal(); }
}
