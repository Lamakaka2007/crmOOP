package az.avtoservis.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Təmir zamanı çəkilmiş şəkil. Faylın özü diskdədir, bazada yalnız adı var. */
@Entity
public class OrderPhoto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private RepairOrder repairOrder;

    @Column(nullable = false)
    private String fileName;
    private String caption;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected OrderPhoto() {
    }

    OrderPhoto(RepairOrder repairOrder, String fileName, String caption) {
        this.repairOrder = repairOrder;
        this.fileName = fileName;
        this.caption = Text.optional(caption, "Şəklin izahı");
    }

    public Long getId() { return id; }
    public String getFileName() { return fileName; }
    public String getCaption() { return caption; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
