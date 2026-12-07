package br.com.alura.codechella.infra.evento;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EventoRepository extends JpaRepository<EventoEntity, Long> {
    Optional<EventoEntity> findByUuid(UUID uuid);

}
