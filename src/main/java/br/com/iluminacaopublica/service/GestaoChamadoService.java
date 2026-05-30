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
public class GestaoChamadoService {

    private static final Set<String> PRIORIDADES_OS = Set.of("BAIXA", "MEDIA", "ALTA", "URGENTE");

    @Autowired
    private RelatoRepository relatoRepository;

    @Autowired
    private OrdemServicoRepository osRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private EmailNotificacaoService emailNotificacaoService;

    public void colocarEmAnalise(Long relatoId, String responsavel, String matriculaResponsavel) {
        Relato relato = buscarRelato(relatoId);
        String statusAnterior = relato.getStatus();

        relato.setStatus("EM_ANALISE");
        relatoRepository.save(relato);

        auditoriaService.registrar(
                "ALTERAR_STATUS_RELATO",
                "RELATO",
                relato.getId(),
                responsavel,
                matriculaResponsavel,
                statusAnterior,
                relato.getStatus(),
                "Relato colocado em analise."
        );
        emailNotificacaoService.notificarStatusChamado(
                relato,
                "Chamado em análise",
                "Seu chamado foi recebido pela prefeitura e está em análise."
        );
    }

    public void abrirOrdemServico(Long relatoId, String equipe, String prazoExecucao, String prioridade,
                                  String observacoes, String responsavel, String matriculaResponsavel) {
        Relato relato = buscarRelato(relatoId);
        String equipeNormalizada = obrigatorio(equipe, "Informe a equipe responsavel pela O.S.");
        String prioridadeNormalizada = texto(prioridade);

        if (!PRIORIDADES_OS.contains(prioridadeNormalizada)) {
            throw new RuntimeException("Prioridade da O.S. invalida.");
        }

        if (relato.getOrdemServico() != null && !"CANCELADA".equals(relato.getOrdemServico().getStatus())) {
            throw new RuntimeException("Este chamado ja possui uma O.S. ativa.");
        }

        LocalDate prazo = dataObrigatoria(prazoExecucao, "Informe um prazo de execucao valido.");
        if (prazo.isBefore(LocalDate.now())) {
            throw new RuntimeException("O prazo da O.S. nao pode ser anterior a data atual.");
        }

        OrdemServico os = new OrdemServico();
        os.setEquipeResponsavel(equipeNormalizada);
        os.setPrazoExecucao(prazo);
        os.setPrioridade(prioridadeNormalizada);
        os.setObservacoes(textoOuNull(observacoes));
        os.setStatus("ABERTA");
        os.setMatriculaGestor(matriculaResponsavel);
        osRepository.save(os);

        String statusAnterior = relato.getStatus();
        relato.setOrdemServico(os);
        relato.setStatus("OS_GERADA");
        relato.setMotivoFechamento(null);
        relatoRepository.save(relato);

        auditoriaService.registrar("GERAR_OS", "RELATO", relato.getId(), responsavel, matriculaResponsavel,
                statusAnterior, relato.getStatus(), "O.S. #" + os.getId() + " gerada.");
        auditoriaService.registrar("CRIAR_OS", "ORDEM_SERVICO", os.getId(), responsavel, matriculaResponsavel,
                null, os.getStatus(), "O.S. criada para o chamado #" + relato.getId() + ".");
        emailNotificacaoService.notificarOrdemServicoGerada(relato, os);
    }

    public void fecharRelato(Long relatoId, String motivo, String responsavel, String matriculaResponsavel) {
        Relato relato = buscarRelato(relatoId);
        String motivoNormalizado = obrigatorio(motivo, "Informe o motivo do fechamento.");
        String statusAnterior = relato.getStatus();

        relato.setStatus("CONCLUIDA");
        relato.setMotivoFechamento(motivoNormalizado);

        if (relato.getOrdemServico() != null) {
            OrdemServico os = relato.getOrdemServico();
            os.setStatus("CONCLUIDA");
            os.setObservacoes(motivoNormalizado);
            os.setDataFechamento(LocalDateTime.now());
            osRepository.save(os);
            auditoriaService.registrar("FECHAR_OS", "ORDEM_SERVICO", os.getId(), responsavel,
                    matriculaResponsavel, null, os.getStatus(), "O.S. concluida pelo fechamento do chamado.");
        }

        relatoRepository.save(relato);
        auditoriaService.registrar("FECHAR_RELATO", "RELATO", relato.getId(), responsavel,
                matriculaResponsavel, statusAnterior, relato.getStatus(), motivoNormalizado);
        emailNotificacaoService.notificarStatusChamado(
                relato,
                "Chamado concluído",
                "Retorno da prefeitura: " + motivoNormalizado
        );
    }

    public void cancelarChamado(Long relatoId, String motivo, String responsavel, String matriculaResponsavel) {
        Relato relato = buscarRelato(relatoId);
        String motivoNormalizado = obrigatorio(motivo, "Informe o motivo do cancelamento.");
        String statusAnterior = relato.getStatus();

        relato.setStatus("CANCELADO");
        relato.setMotivoFechamento(motivoNormalizado);

        if (relato.getOrdemServico() != null) {
            OrdemServico os = relato.getOrdemServico();
            os.setStatus("CANCELADA");
            os.setMotivoCancelamento(motivoNormalizado);
            os.setDataFechamento(LocalDateTime.now());
            osRepository.save(os);
            auditoriaService.registrar("CANCELAR_OS", "ORDEM_SERVICO", os.getId(), responsavel,
                    matriculaResponsavel, null, os.getStatus(), motivoNormalizado);
        }

        relatoRepository.save(relato);
        auditoriaService.registrar("CANCELAR_RELATO", "RELATO", relato.getId(), responsavel,
                matriculaResponsavel, statusAnterior, relato.getStatus(), motivoNormalizado);
        emailNotificacaoService.notificarStatusChamado(
                relato,
                "Chamado cancelado",
                "Motivo do cancelamento: " + motivoNormalizado
        );
    }

    public void denunciarChamado(Long relatoId, String motivo, String responsavel, String matriculaResponsavel) {
        Relato relato = buscarRelato(relatoId);
        String motivoNormalizado = obrigatorio(motivo, "Informe o motivo da denuncia.");
        String statusAnterior = relato.getStatus();

        relato.setStatus("REJEITADO");
        relato.setMotivoFechamento("Denuncia: " + motivoNormalizado);

        if (relato.getOrdemServico() != null) {
            OrdemServico os = relato.getOrdemServico();
            os.setStatus("CANCELADA");
            os.setMotivoCancelamento("Chamado rejeitado: " + motivoNormalizado);
            os.setDataFechamento(LocalDateTime.now());
            osRepository.save(os);
            auditoriaService.registrar("CANCELAR_OS", "ORDEM_SERVICO", os.getId(), responsavel,
                    matriculaResponsavel, null, os.getStatus(), "Chamado rejeitado.");
        }

        relatoRepository.save(relato);
        auditoriaService.registrar("REJEITAR_RELATO", "RELATO", relato.getId(), responsavel,
                matriculaResponsavel, statusAnterior, relato.getStatus(), motivoNormalizado);
        emailNotificacaoService.notificarStatusChamado(
                relato,
                "Chamado rejeitado",
                "Motivo da rejeição: " + motivoNormalizado
        );
    }

    private Relato buscarRelato(Long id) {
        return relatoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chamado nao encontrado."));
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
