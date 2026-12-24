package br.com.alura.codechella.infra.evento;

import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.UUID;

public interface EventoRepository extends JpaRepository<EventoEntity, Long> {
    Optional<EventoEntity> findByUuid(UUID uuid);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM EventoEntity e WHERE e.uuid = :uuid")
    Optional<EventoEntity> buscarPorUuidParaAtualizacao(
            @Param("uuid") UUID uuid);

}
