package br.com.iluminacaopublica.repository;

import br.com.iluminacaopublica.model.Relato;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface RelatoRepository extends JpaRepository<Relato, Long> {

    List<Relato> findByCidadaoIdOrderByDataRegistroDesc(Long cidadaoId);
    List<Relato> findByStatusOrderByDataRegistroDesc(String status);
    List<Relato> findAllByOrderByDataRegistroDesc();
    long countByStatus(String status);
    long countByStatusIn(Collection<String> status);
    long countByCidadaoIdAndDataRegistroBetween(Long cidadaoId, LocalDateTime inicio, LocalDateTime fim);
    long countByCidadaoIdAndStatusIn(Long cidadaoId, Collection<String> status);

    @Query("""
            SELECT r FROM Relato r
            WHERE (:statusFiltro = 'TODOS'
                   OR (:statusFiltro = 'ABERTOS' AND r.status IN ('PENDENTE', 'EM_ANALISE', 'OS_GERADA'))
                   OR r.status = :statusFiltro)
              AND (:bairro IS NULL OR :bairro = '' OR LOWER(r.bairro) LIKE LOWER(CONCAT('%', :bairro, '%')))
              AND (:tipoProblema IS NULL OR :tipoProblema = '' OR r.tipoProblema = :tipoProblema)
              AND (:cpf IS NULL OR :cpf = '' OR r.cidadao.cpf LIKE CONCAT('%', :cpf, '%'))
              AND r.dataRegistro >= :dataInicio
              AND r.dataRegistro <= :dataFim
            ORDER BY r.dataRegistro DESC
            """)
    List<Relato> filtrarRelatos(@Param("statusFiltro") String statusFiltro,
                                @Param("bairro") String bairro,
                                @Param("tipoProblema") String tipoProblema,
                                @Param("cpf") String cpf,
                                @Param("dataInicio") LocalDateTime dataInicio,
                                @Param("dataFim") LocalDateTime dataFim);

    @Query("""
            SELECT r.bairro, COUNT(r)
            FROM Relato r
            WHERE r.status IN ('PENDENTE', 'EM_ANALISE', 'OS_GERADA')
            GROUP BY r.bairro
            ORDER BY COUNT(r) DESC
            """)
    List<Object[]> contarRelatosPorBairro();
}
