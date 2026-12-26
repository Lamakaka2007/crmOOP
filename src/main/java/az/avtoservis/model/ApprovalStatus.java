package az.avtoservis.model;

/** Müştəri bu işə razıdırmı? */
public enum ApprovalStatus {
    PENDING("Cavab gözlənilir"),
    APPROVED("Təsdiqlənib"),
    REJECTED("İmtina edilib");

    private final String label;

    ApprovalStatus(String label) { this.label = label; }

    public String getLabel() { return label; }
}
