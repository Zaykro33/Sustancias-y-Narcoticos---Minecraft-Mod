package es.quiros.ficcion.block;

public enum StationKind {
    CIGARETTE_TABLE("mesa_de_cigarrillos", 2),
    MIXING_TABLE("mesa_de_mezclas", 2),
    MORTAR("mortero", 4),
    PASTRY_OVEN("horno_de_reposteria", 4),
    ADVANCED_MIXER("mesa_de_mezclas_avanzadas", 4),
    LABORATORY("mesa_de_laboratorio", 4),
    JOINT_TABLE("mesa_de_porros", 4),
    DNA_TABLE("mesa_de_modificacion_adn", 4),
    AGRICULTURAL_TABLE("mesa_de_mezclas_agricolas", 4);

    private final String id;
    private final int inputSlots;

    StationKind(String id, int inputSlots) {
        this.id = id;
        this.inputSlots = inputSlots;
    }

    public String id() { return id; }
    public int inputSlots() { return inputSlots; }
    public String translationKey() { return "container.ficcion." + id; }

    public static StationKind fromId(String id) {
        for (StationKind kind : values()) {
            if (kind.id.equals(id)) return kind;
        }
        throw new IllegalArgumentException("Estación desconocida en receta: " + id);
    }
}
