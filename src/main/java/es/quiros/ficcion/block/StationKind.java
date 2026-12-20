package es.quiros.ficcion.block;

public enum StationKind {
    MORTAR("mortero"),
    PASTRY_OVEN("horno_de_reposteria"),
    ADVANCED_MIXER("mesa_de_mezclas_avanzadas"),
    LABORATORY("mesa_de_laboratorio"),
    JOINT_TABLE("mesa_de_porros"),
    DNA_TABLE("mesa_de_modificacion_adn"),
    AGRICULTURAL_TABLE("mesa_de_mezclas_agricolas");

    private final String id;
    StationKind(String id) { this.id = id; }
    public String id() { return id; }
    public String translationKey() { return "container.ficcion." + id; }
}
