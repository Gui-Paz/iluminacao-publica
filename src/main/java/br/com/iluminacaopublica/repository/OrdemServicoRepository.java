package br.com.iluminacaopublica.repository;

import br.com.iluminacaopublica.model.OrdemServico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {

    List<OrdemServico> findByStatusOrderByDataAberturaDesc(String status);
    List<OrdemServico> findAllByOrderByDataAberturaDesc();

    @Query("""
            SELECT os FROM OrdemServico os
            WHERE (:statusFiltro = 'TODAS' OR os.status = :statusFiltro)
              AND (:equipe IS NULL OR :equipe = '' OR LOWER(os.equipeResponsavel) LIKE LOWER(CONCAT('%', :equipe, '%')))
              AND (:prioridade IS NULL OR :prioridade = '' OR os.prioridade = :prioridade)
              AND os.dataAbertura >= :dataInicio
              AND os.dataAbertura <= :dataFim
            ORDER BY os.dataAbertura DESC
            """)
    List<OrdemServico> filtrarOrdens(@Param("statusFiltro") String statusFiltro,
                                     @Param("equipe") String equipe,
                                     @Param("prioridade") String prioridade,
                                     @Param("dataInicio") LocalDateTime dataInicio,
                                     @Param("dataFim") LocalDateTime dataFim);
}
