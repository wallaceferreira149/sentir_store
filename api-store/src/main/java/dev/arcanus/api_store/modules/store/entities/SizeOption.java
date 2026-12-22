package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "size_options",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_size_option_store_slug",
                columnNames = {"store_id", "slug"}
        )
)
public class SizeOption extends BaseEntity {

}
