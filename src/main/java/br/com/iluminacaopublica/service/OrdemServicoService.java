package br.com.iluminacaopublica.service;

import br.com.iluminacaopublica.model.OrdemServico;
import br.com.iluminacaopublica.model.Relato;
import br.com.iluminacaopublica.repository.OrdemServicoRepository;
import br.com.iluminacaopublica.repository.RelatoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Set;

@Service
public class OrdemServicoService {

    private static final Set<String> PRIORIDADES_OS = Set.of("BAIXA", "MEDIA", "ALTA", "URGENTE");
    private static final Set<String> STATUS_OS = Set.of("ABERTA", "EM_ANDAMENTO", "AGUARDANDO_MATERIAL", "CONCLUIDA", "CANCELADA");

    @Autowired
    private OrdemServicoRepository osRepository;

    @Autowired
    private RelatoRepository relatoRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private EmailNotificacaoService emailNotificacaoService;

    public void editar(Long id, String equipeResponsavel, String status, String prioridade,
                       String prazoExecucao, String observacoes, String responsavel,
                       String matriculaResponsavel) {
        OrdemServico os = buscarOS(id);
        String equipeNormalizada = obrigatorio(equipeResponsavel, "Informe a equipe responsavel pela O.S.");
        String statusNormalizado = texto(status);
        String prioridadeNormalizada = texto(prioridade);
        String observacoesNormalizadas = textoOuNull(observacoes);
        LocalDate prazo = dataObrigatoria(prazoExecucao, "Informe um prazo de execucao valido.");

        validarStatus(statusNormalizado);
        validarPrioridade(prioridadeNormalizada);

        if (("CONCLUIDA".equals(statusNormalizado) || "CANCELADA".equals(statusNormalizado))
                && observacoesNormalizadas == null) {
            throw new RuntimeException("Informe uma justificativa para concluir ou cancelar a O.S.");
        }

        String statusAnterior = os.getStatus();
        os.setEquipeResponsavel(equipeNormalizada);
        os.setStatus(statusNormalizado);
        os.setPrioridade(prioridadeNormalizada);
        os.setPrazoExecucao(prazo);
        os.setObservacoes(observacoesNormalizadas);
        os.setMotivoCancelamento("CANCELADA".equals(statusNormalizado) ? observacoesNormalizadas : null);

        sincronizarStatusRelatos(os, observacoesNormalizadas, responsavel, matriculaResponsavel);
        osRepository.save(os);

        auditoriaService.registrar("EDITAR_OS", "ORDEM_SERVICO", os.getId(), responsavel,
                matriculaResponsavel, statusAnterior, os.getStatus(), "O.S. atualizada.");
        if (!statusAnterior.equals(os.getStatus())) {
            notificarRelatosDaOS(os, mensagemPorStatusOS(os, observacoesNormalizadas));
        }
    }

    public void cancelar(Long id, String motivo, String responsavel, String matriculaResponsavel) {
        OrdemServico os = buscarOS(id);
        String motivoNormalizado = obrigatorio(motivo, "Informe o motivo do cancelamento.");
        String statusAnterior = os.getStatus();

        os.setStatus("CANCELADA");
        os.setMotivoCancelamento(motivoNormalizado);
        os.setDataFechamento(LocalDateTime.now());

        for (Relato relato : os.getRelatos()) {
            String statusRelatoAnterior = relato.getStatus();
            relato.setStatus("EM_ANALISE");
            relato.setMotivoFechamento(null);
            relatoRepository.save(relato);
            auditoriaService.registrar("REABRIR_RELATO", "RELATO", relato.getId(), responsavel,
                    matriculaResponsavel, statusRelatoAnterior, relato.getStatus(), "O.S. cancelada: " + motivoNormalizado);
        }

        osRepository.save(os);
        auditoriaService.registrar("CANCELAR_OS", "ORDEM_SERVICO", os.getId(), responsavel,
                matriculaResponsavel, statusAnterior, os.getStatus(), motivoNormalizado);
        notificarRelatosDaOS(os, "A ordem de serviço foi cancelada. O chamado voltou para análise. Motivo: " + motivoNormalizado);
    }

    public void fechar(Long id, String observacoes, String responsavel, String matriculaResponsavel) {
        OrdemServico os = buscarOS(id);
        String observacoesNormalizadas = obrigatorio(observacoes, "Informe as observacoes do servico.");
        String statusAnterior = os.getStatus();

        os.setStatus("CONCLUIDA");
        os.setObservacoes(observacoesNormalizadas);
        os.setDataFechamento(LocalDateTime.now());

        for (Relato relato : os.getRelatos()) {
            String statusRelatoAnterior = relato.getStatus();
            relato.setStatus("CONCLUIDA");
            relato.setMotivoFechamento(observacoesNormalizadas);
            relatoRepository.save(relato);
            auditoriaService.registrar("FECHAR_RELATO", "RELATO", relato.getId(), responsavel,
                    matriculaResponsavel, statusRelatoAnterior, relato.getStatus(), observacoesNormalizadas);
        }

        osRepository.save(os);
        auditoriaService.registrar("FECHAR_OS", "ORDEM_SERVICO", os.getId(), responsavel,
                matriculaResponsavel, statusAnterior, os.getStatus(), observacoesNormalizadas);
        notificarRelatosDaOS(os, "A ordem de serviço foi concluída. Retorno da equipe: " + observacoesNormalizadas);
    }

    private void sincronizarStatusRelatos(OrdemServico os, String observacoes, String responsavel, String matriculaResponsavel) {
        if ("CONCLUIDA".equals(os.getStatus())) {
            os.setDataFechamento(LocalDateTime.now());
            atualizarRelatosDaOS(os, "CONCLUIDA", observacoes, responsavel, matriculaResponsavel);
            return;
        }

        if ("CANCELADA".equals(os.getStatus())) {
            os.setDataFechamento(LocalDateTime.now());
            String motivo = observacoes == null ? "O.S. cancelada." : "O.S. cancelada: " + observacoes;
            atualizarRelatosDaOS(os, "EM_ANALISE", motivo, responsavel, matriculaResponsavel);
            return;
        }

        os.setDataFechamento(null);
        atualizarRelatosDaOS(os, "OS_GERADA", null, responsavel, matriculaResponsavel);
    }

    private void atualizarRelatosDaOS(OrdemServico os, String novoStatus, String motivo,
                                      String responsavel, String matriculaResponsavel) {
        for (Relato relato : os.getRelatos()) {
            String statusAnterior = relato.getStatus();
            relato.setStatus(novoStatus);
            relato.setMotivoFechamento(motivo);
            relatoRepository.save(relato);
            auditoriaService.registrar("ALTERAR_STATUS_RELATO", "RELATO", relato.getId(), responsavel,
                    matriculaResponsavel, statusAnterior, novoStatus, "Atualizacao pela O.S. #" + os.getId() + ".");
        }
    }

    private void notificarRelatosDaOS(OrdemServico os, String mensagem) {
        for (Relato relato : os.getRelatos()) {
            emailNotificacaoService.notificarStatusChamado(relato, "Atualização da O.S. #" + os.getId(), mensagem);
        }
    }

    private String mensagemPorStatusOS(OrdemServico os, String observacoes) {
        if ("CONCLUIDA".equals(os.getStatus())) {
            return "A ordem de serviço foi concluída. Retorno da equipe: " + observacoes;
        }
        if ("CANCELADA".equals(os.getStatus())) {
            return "A ordem de serviço foi cancelada. O chamado voltou para análise. Motivo: " + observacoes;
        }
        return "A ordem de serviço foi atualizada para o status " + os.getStatus() + ".";
    }

    private OrdemServico buscarOS(Long id) {
        return osRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("O.S. nao encontrada."));
    }

    private void validarStatus(String status) {
        if (!STATUS_OS.contains(status)) {
            throw new RuntimeException("Status da O.S. invalido.");
        }
    }

    private void validarPrioridade(String prioridade) {
        if (!PRIORIDADES_OS.contains(prioridade)) {
            throw new RuntimeException("Prioridade da O.S. invalida.");
        }
    }

    private LocalDate dataObrigatoria(String data, String mensagemErro) {
        try {
            String texto = texto(data);
            if (texto.isBlank()) {
                throw new DateTimeParseException(mensagemErro, "", 0);
            }
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            throw new RuntimeException(mensagemErro);
        }
    }

    private String obrigatorio(String valor, String mensagemErro) {
        String texto = texto(valor);
        if (texto.isBlank()) {
            throw new RuntimeException(mensagemErro);
        }
        return texto;
    }

    private String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String textoOuNull(String valor) {
        String texto = texto(valor);
        return texto.isBlank() ? null : texto;
    }
}
