package br.com.iluminacaopublica.repository;

import br.com.iluminacaopublica.model.AuditoriaLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditoriaLogRepository extends JpaRepository<AuditoriaLog, Long> {
    List<AuditoriaLog> findByEntidadeAndEntidadeIdOrderByDataHoraDesc(String entidade, Long entidadeId);

    @Query("""
            SELECT log FROM AuditoriaLog log
            WHERE (:acao IS NULL OR :acao = '' OR LOWER(log.acao) LIKE LOWER(CONCAT('%', :acao, '%')))
              AND (:entidade IS NULL OR :entidade = '' OR log.entidade = :entidade)
              AND (:entidadeId IS NULL OR log.entidadeId = :entidadeId)
              AND log.dataHora >= :dataInicio
              AND log.dataHora <= :dataFim
            ORDER BY log.dataHora DESC
            """)
    List<AuditoriaLog> filtrarLogs(@Param("acao") String acao,
                                   @Param("entidade") String entidade,
                                   @Param("entidadeId") Long entidadeId,
                                   @Param("dataInicio") LocalDateTime dataInicio,
                                   @Param("dataFim") LocalDateTime dataFim);
}
