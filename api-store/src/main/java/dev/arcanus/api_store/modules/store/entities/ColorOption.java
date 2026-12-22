package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "color_options",
    uniqueConstraints = @UniqueConstraint(
            name = "uk_color_option_store_slug",
            columnNames = {"store_id", "slug"}
    )
)
public class ColorOption extends BaseEntity {

    private final static int LABEL_MAX = 60;
    private final static int SLUG_MAX = 60;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false, updatable = false)
    private Store store;

    @Column(nullable = false, length = LABEL_MAX)
    private String label;

    @Column(nullable = false, length = SLUG_MAX)
    private String slug;

    @Column(nullable = false)
    private int sortOrder;

    @Column(nullable = false)
    private boolean active = true;

}
