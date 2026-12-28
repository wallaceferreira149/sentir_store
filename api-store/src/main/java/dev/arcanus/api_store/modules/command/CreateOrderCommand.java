package dev.arcanus.api_store.modules.command;

import dev.arcanus.api_store.modules.store.value_objects.CustomerOrderChannel;
import jakarta.annotation.Nullable;

public record CreateOrderCommand(
        @Nullable
        CustomerOrderChannel channel

) {
}
