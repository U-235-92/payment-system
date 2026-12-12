package aq.project.repositories;

import aq.project.entities.InitTransaction;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Repository;
import org.springframework.validation.annotation.Validated;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Validated
@Repository
public class InitTransactionRepository {

    private final Map<UUID, InitTransaction> repository = new HashMap<>();

    public void put(
            @Valid @NotNull InitTransaction initTransaction
    ) {
        repository.put(initTransaction.getId(), initTransaction);
    }

    public Optional<InitTransaction> get(
            @NotNull UUID initTransactionId
    ) {
        return Optional.ofNullable(repository.get(initTransactionId));
    }

    public void remove(
            @NotNull UUID initTransactionId
    ) {
        repository.remove(initTransactionId);
    }
}