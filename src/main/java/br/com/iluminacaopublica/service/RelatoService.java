package br.com.iluminacaopublica.service;

import br.com.iluminacaopublica.model.Relato;
import br.com.iluminacaopublica.repository.RelatoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class RelatoService {

    private static final int LIMITE_DIARIO_RELATOS = 5;

    @Autowired
    private RelatoRepository repository;

    @Autowired
    private EmailNotificacaoService emailNotificacaoService;

    public Relato guardarRelato(Relato relato) {
        validarRelato(relato);
        validarLimiteDiario(relato);

        relato.setDataRegistro(LocalDateTime.now());
        relato.setStatus("PENDENTE");

        Relato relatoSalvo = repository.save(relato);
        emailNotificacaoService.notificarChamadoCriado(relatoSalvo);
        return relatoSalvo;
    }

    private void validarRelato(Relato relato) {
        if (relato.getCidadao() == null || relato.getCidadao().getId() == null) {
            throw new RuntimeException("Usuário não identificado para abrir o chamado.");
        }
        if (vazio(relato.getLatitude()) || vazio(relato.getLongitude())) {
            throw new RuntimeException("Capture a localização GPS antes de enviar o relato.");
        }
        if (vazio(relato.getNomeFoto())) {
            throw new RuntimeException("A foto do local é obrigatória.");
        }
        if (vazio(relato.getRua()) || vazio(relato.getBairro())) {
            throw new RuntimeException("Informe rua e bairro do local.");
        }
        if (vazio(relato.getTipoProblema())) {
            throw new RuntimeException("Selecione o tipo de problema.");
        }
        if (vazio(relato.getDescricao())) {
            throw new RuntimeException("Descreva o problema encontrado.");
        }
    }

    private void validarLimiteDiario(Relato relato) {
        LocalDate hoje = LocalDate.now();
        LocalDateTime inicio = hoje.atStartOfDay();
        LocalDateTime fim = hoje.plusDays(1).atStartOfDay().minusNanos(1);
        long quantidadeHoje = repository.countByCidadaoIdAndDataRegistroBetween(
                relato.getCidadao().getId(),
                inicio,
                fim
        );

        if (quantidadeHoje >= LIMITE_DIARIO_RELATOS) {
            throw new RuntimeException("Limite diário de chamados atingido para este cidadão.");
        }
    }

    private boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
