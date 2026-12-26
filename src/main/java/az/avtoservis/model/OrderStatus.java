package az.avtoservis.model;

public enum OrderStatus {
    NEW("Yeni"),
    ASSIGNED("Usta təyin edilib"),
    IN_PROGRESS("Təmirdə"),
    READY("Hazırdır"),
    COMPLETED("Təhvil verilib"),
    CANCELLED("Ləğv edilib");

    private final String label;

    OrderStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    /** Sifariş bağlanıbsa, işlərə daha dəyişiklik edilmir. */
    public boolean isClosed() { return this == COMPLETED || this == CANCELLED; }
}
