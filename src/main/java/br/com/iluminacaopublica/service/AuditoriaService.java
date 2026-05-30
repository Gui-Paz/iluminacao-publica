package br.com.iluminacaopublica.service;

import br.com.iluminacaopublica.model.AuditoriaLog;
import br.com.iluminacaopublica.repository.AuditoriaLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditoriaService {

    @Autowired
    private AuditoriaLogRepository auditoriaRepository;

    public void registrar(String acao, String entidade, Long entidadeId, String responsavel,
                          String matriculaResponsavel, String statusAnterior,
                          String statusNovo, String descricao) {
        AuditoriaLog log = new AuditoriaLog(
                acao,
                entidade,
                entidadeId,
                texto(responsavel),
                texto(matriculaResponsavel),
                statusAnterior,
                statusNovo,
                descricao
        );
        auditoriaRepository.save(log);
    }

    public List<AuditoriaLog> listarPorEntidade(String entidade, Long entidadeId) {
        return auditoriaRepository.findByEntidadeAndEntidadeIdOrderByDataHoraDesc(entidade, entidadeId);
    }

    public List<AuditoriaLog> filtrar(String acao, String entidade, Long entidadeId,
                                      LocalDateTime dataInicio, LocalDateTime dataFim) {
        return auditoriaRepository.filtrarLogs(texto(acao), texto(entidade), entidadeId, dataInicio, dataFim);
    }

    private String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
