package br.com.iluminacaopublica.service;

import br.com.iluminacaopublica.model.OrdemServico;
import br.com.iluminacaopublica.model.Relato;
import br.com.iluminacaopublica.model.Usuario;
import br.com.iluminacaopublica.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificacaoService {

    private static final Logger logger = LoggerFactory.getLogger(EmailNotificacaoService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Value("${app.mail.enabled:false}")
    private boolean emailHabilitado;

    @Value("${app.mail.from:no-reply@ilumina-maceio.local}")
    private String remetente;

    public void notificarChamadoCriado(Relato relato) {
        enviarParaCidadao(
                relato,
                "Chamado recebido - Protocolo #" + relato.getId(),
                """
                Seu chamado foi registrado com sucesso.

                Protocolo: #%s
                Status atual: %s
                Local: %s, %s

                Você pode acompanhar o andamento pela área do cidadão.
                """.formatted(relato.getId(), relato.getStatus(), relato.getBairro(), relato.getRua())
        );
    }

    public void notificarStatusChamado(Relato relato, String assunto, String mensagem) {
        enviarParaCidadao(
                relato,
                assunto + " - Protocolo #" + relato.getId(),
                """
                Houve uma atualização no seu chamado.

                Protocolo: #%s
                Status atual: %s
                Local: %s, %s

                %s
                """.formatted(relato.getId(), relato.getStatus(), relato.getBairro(), relato.getRua(), mensagem)
        );
    }

    public void notificarOrdemServicoGerada(Relato relato, OrdemServico ordemServico) {
        enviarParaCidadao(
                relato,
                "Ordem de serviço gerada - Protocolo #" + relato.getId(),
                """
                A prefeitura gerou uma ordem de serviço para o seu chamado.

                Protocolo: #%s
                O.S.: #%s
                Status atual: %s
                Equipe responsável: %s
                Prioridade: %s
                Prazo previsto: %s

                Você pode acompanhar o andamento pela área do cidadão.
                """.formatted(
                        relato.getId(),
                        ordemServico.getId(),
                        relato.getStatus(),
                        ordemServico.getEquipeResponsavel(),
                        ordemServico.getPrioridade(),
                        ordemServico.getPrazoExecucao()
                )
        );
    }

    private void enviarParaCidadao(Relato relato, String assunto, String conteudo) {
        if (!emailHabilitado || mailSender == null || relato == null || relato.getCidadao() == null) {
            return;
        }

        Long cidadaoId = relato.getCidadao().getId();
        if (cidadaoId == null) {
            return;
        }

        Usuario cidadao = usuarioRepository.findById(cidadaoId).orElse(null);
        if (cidadao == null || textoVazio(cidadao.getEmail())) {
            return;
        }

        try {
            SimpleMailMessage mensagem = new SimpleMailMessage();
            mensagem.setFrom(remetente);
            mensagem.setTo(cidadao.getEmail());
            mensagem.setSubject(assunto);
            mensagem.setText("Olá, " + cidadao.getNome() + ".\n\n" + conteudo + "\n\nIlumina Maceió");
            mailSender.send(mensagem);
        } catch (MailException e) {
            logger.warn("Não foi possível enviar e-mail de notificação para o chamado #{}.", relato.getId(), e);
        }
    }

    private boolean textoVazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
