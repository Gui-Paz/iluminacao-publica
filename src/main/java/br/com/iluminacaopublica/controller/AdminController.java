package br.com.iluminacaopublica.controller;

import br.com.iluminacaopublica.model.AuditoriaLog;
import br.com.iluminacaopublica.model.Cidadao;
import br.com.iluminacaopublica.model.OrdemServico;
import br.com.iluminacaopublica.model.Relato;
import br.com.iluminacaopublica.model.Usuario;
import br.com.iluminacaopublica.repository.OrdemServicoRepository;
import br.com.iluminacaopublica.repository.RelatoRepository;
import br.com.iluminacaopublica.repository.UsuarioRepository;
import br.com.iluminacaopublica.service.AuditoriaService;
import br.com.iluminacaopublica.service.GestaoChamadoService;
import br.com.iluminacaopublica.service.OrdemServicoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final List<String> STATUS_ATIVOS = List.of("PENDENTE", "EM_ANALISE", "OS_GERADA");

    @Autowired
    private RelatoRepository relatoRepository;

    @Autowired
    private OrdemServicoRepository osRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private GestaoChamadoService gestaoChamadoService;

    @Autowired
    private OrdemServicoService ordemServicoService;

    @GetMapping("/menu")
    public String menuAdministrativo(HttpSession session, Model model) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        model.addAttribute("usuarioNome", session.getAttribute("usuarioNome"));
        return "admin_menu";
    }

    @GetMapping("/painel")
    public String exibirPainelAdmin(@RequestParam(name = "statusFiltro", required = false, defaultValue = "TODOS") String statusFiltro,
                                    @RequestParam(name = "bairro", required = false) String bairro,
                                    @RequestParam(name = "tipoProblema", required = false) String tipoProblema,
                                    @RequestParam(name = "cpf", required = false) String cpf,
                                    @RequestParam(name = "dataInicio", required = false) String dataInicio,
                                    @RequestParam(name = "dataFim", required = false) String dataFim,
                                    HttpSession session,
                                    Model model) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        List<Relato> relatos = relatoRepository.filtrarRelatos(
                statusFiltro,
                texto(bairro),
                texto(tipoProblema),
                normalizarNumeros(cpf),
                inicioDoDia(dataInicio),
                fimDoDia(dataFim)
        );

        prepararModeloPainel(model, statusFiltro, bairro, tipoProblema, cpf, dataInicio, dataFim, relatos);
        return "painel_admin";
    }

    @PostMapping("/relato/analisar/{id}")
    public String colocarEmAnalise(@PathVariable("id") Long id,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        try {
            gestaoChamadoService.colocarEmAnalise(id, responsavelAdmin(session), matriculaAdmin(session));
            redirectAttributes.addFlashAttribute("sucesso", "Chamado colocado em análise.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/painel";
    }

    @PostMapping("/os/abrir/{id}")
    public String abrirOS(@PathVariable("id") Long id,
                          @RequestParam("equipe") String equipe,
                          @RequestParam("prazoExecucao") String prazoExecucao,
                          @RequestParam("prioridade") String prioridade,
                          @RequestParam(name = "observacoes", required = false) String observacoes,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        try {
            gestaoChamadoService.abrirOrdemServico(
                    id,
                    equipe,
                    prazoExecucao,
                    prioridade,
                    observacoes,
                    responsavelAdmin(session),
                    matriculaAdmin(session)
            );
            redirectAttributes.addFlashAttribute("sucesso", "Ordem de serviço aberta com sucesso.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/painel";
    }

    @PostMapping("/relato/fechar/{id}")
    public String fecharRelato(@PathVariable("id") Long id,
                               @RequestParam("motivo") String motivo,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        try {
            gestaoChamadoService.fecharRelato(id, motivo, responsavelAdmin(session), matriculaAdmin(session));
            redirectAttributes.addFlashAttribute("sucesso", "Chamado fechado com sucesso.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/painel";
    }

    @PostMapping("/relato/cancelar/{id}")
    public String cancelarChamado(@PathVariable("id") Long id,
                                  @RequestParam("motivo") String motivo,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        try {
            gestaoChamadoService.cancelarChamado(id, motivo, responsavelAdmin(session), matriculaAdmin(session));
            redirectAttributes.addFlashAttribute("sucesso", "Chamado cancelado com sucesso.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/painel";
    }

    @PostMapping("/relato/denunciar/{id}")
    public String denunciarChamado(@PathVariable("id") Long id,
                                   @RequestParam("motivo") String motivo,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        try {
            gestaoChamadoService.denunciarChamado(id, motivo, responsavelAdmin(session), matriculaAdmin(session));
            redirectAttributes.addFlashAttribute("sucesso", "Chamado denunciado/rejeitado com sucesso.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/painel";
    }

    @GetMapping("/os")
    public String gerenciarOrdensServico(@RequestParam(name = "statusFiltro", required = false, defaultValue = "TODAS") String statusFiltro,
                                         @RequestParam(name = "equipe", required = false) String equipe,
                                         @RequestParam(name = "prioridade", required = false) String prioridade,
                                         @RequestParam(name = "dataInicio", required = false) String dataInicio,
                                         @RequestParam(name = "dataFim", required = false) String dataFim,
                                         HttpSession session,
                                         Model model) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        List<OrdemServico> ordens = osRepository.filtrarOrdens(
                statusFiltro,
                texto(equipe),
                texto(prioridade),
                inicioDoDia(dataInicio),
                fimDoDia(dataFim)
        );

        model.addAttribute("ordens", ordens);
        model.addAttribute("statusAtual", statusFiltro);
        model.addAttribute("equipe", equipe);
        model.addAttribute("prioridade", prioridade);
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        return "gerenciar_os";
    }

    @GetMapping("/relatorios")
    public String relatorioGerencial(@RequestParam(name = "dataInicio", required = false) String dataInicio,
                                     @RequestParam(name = "dataFim", required = false) String dataFim,
                                     @RequestParam(name = "bairro", required = false) String bairro,
                                     HttpSession session,
                                     Model model) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        List<Relato> relatos = relatoRepository.filtrarRelatos(
                "TODOS",
                texto(bairro),
                "",
                "",
                inicioDoDia(dataInicio),
                fimDoDia(dataFim)
        );
        List<OrdemServico> ordens = osRepository.filtrarOrdens(
                "TODAS",
                "",
                "",
                inicioDoDia(dataInicio),
                fimDoDia(dataFim)
        );

        Map<String, Long> relatosPorStatus = relatos.stream()
                .collect(Collectors.groupingBy(Relato::getStatus, LinkedHashMap::new, Collectors.counting()));
        Map<String, Long> relatosPorTipo = relatos.stream()
                .collect(Collectors.groupingBy(Relato::getTipoProblema, LinkedHashMap::new, Collectors.counting()));
        Map<String, Long> ordensPorStatus = ordens.stream()
                .collect(Collectors.groupingBy(OrdemServico::getStatus, LinkedHashMap::new, Collectors.counting()));
        Map<String, Long> ordensPorPrioridade = ordens.stream()
                .collect(Collectors.groupingBy(OrdemServico::getPrioridade, LinkedHashMap::new, Collectors.counting()));
        List<Map.Entry<String, Long>> bairrosMaisAcionados = relatos.stream()
                .collect(Collectors.groupingBy(Relato::getBairro, Collectors.counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .toList();

        model.addAttribute("relatos", relatos);
        model.addAttribute("ordens", ordens);
        model.addAttribute("relatosPorStatus", relatosPorStatus);
        model.addAttribute("relatosPorTipo", relatosPorTipo);
        model.addAttribute("ordensPorStatus", ordensPorStatus);
        model.addAttribute("ordensPorPrioridade", ordensPorPrioridade);
        model.addAttribute("bairrosMaisAcionados", bairrosMaisAcionados);
        model.addAttribute("totalRelatos", relatos.size());
        model.addAttribute("totalOrdens", ordens.size());
        model.addAttribute("totalConcluidos", relatos.stream().filter(relato -> "CONCLUIDA".equals(relato.getStatus())).count());
        model.addAttribute("totalAtivos", relatos.stream().filter(relato -> STATUS_ATIVOS.contains(relato.getStatus())).count());
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        model.addAttribute("bairroFiltro", bairro);
        return "relatorio_gerencial";
    }

    @GetMapping("/auditoria")
    public String historicoOperacoes(@RequestParam(name = "acao", required = false) String acao,
                                     @RequestParam(name = "entidade", required = false) String entidade,
                                     @RequestParam(name = "entidadeId", required = false) String entidadeId,
                                     @RequestParam(name = "dataInicio", required = false) String dataInicio,
                                     @RequestParam(name = "dataFim", required = false) String dataFim,
                                     HttpSession session,
                                     Model model) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        String idNormalizado = normalizarNumeros(entidadeId);
        Long idEntidade = idNormalizado.isBlank() ? null : Long.parseLong(idNormalizado);
        List<AuditoriaLog> logs = auditoriaService.filtrar(
                texto(acao),
                texto(entidade),
                idEntidade,
                inicioDoDia(dataInicio),
                fimDoDia(dataFim)
        );

        model.addAttribute("logs", logs);
        model.addAttribute("acaoFiltro", acao);
        model.addAttribute("entidadeAtual", entidade);
        model.addAttribute("entidadeId", entidadeId);
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        return "admin_auditoria";
    }

    @GetMapping("/relato/{id}/comprovante")
    public String comprovanteRelatoAdmin(@PathVariable("id") Long id,
                                         HttpSession session,
                                         Model model,
                                         RedirectAttributes redirectAttributes) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        Relato relato = relatoRepository.findById(id).orElse(null);
        if (relato == null) {
            redirectAttributes.addFlashAttribute("erro", "Chamado não encontrado.");
            return "redirect:/admin/painel";
        }

        model.addAttribute("relato", relato);
        model.addAttribute("logs", auditoriaService.listarPorEntidade("RELATO", id));
        model.addAttribute("voltarUrl", "/admin/painel");
        return "comprovante_relato";
    }

    @GetMapping("/os/{id}/comprovante")
    public String comprovanteOS(@PathVariable("id") Long id,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        OrdemServico os = osRepository.findById(id).orElse(null);
        if (os == null) {
            redirectAttributes.addFlashAttribute("erro", "O.S. não encontrada.");
            return "redirect:/admin/os";
        }

        model.addAttribute("os", os);
        model.addAttribute("logs", auditoriaService.listarPorEntidade("ORDEM_SERVICO", id));
        model.addAttribute("voltarUrl", "/admin/os");
        return "comprovante_os";
    }

    @GetMapping("/os/{id}/editar")
    public String editarOS(@PathVariable("id") Long id,
                           HttpSession session,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        OrdemServico os = osRepository.findById(id).orElse(null);
        if (os == null) {
            redirectAttributes.addFlashAttribute("erro", "O.S. não encontrada.");
            return "redirect:/admin/os";
        }

        model.addAttribute("os", os);
        return "editar_os";
    }

    @PostMapping("/os/{id}/editar")
    public String salvarEdicaoOS(@PathVariable("id") Long id,
                                 @RequestParam("equipeResponsavel") String equipeResponsavel,
                                 @RequestParam("status") String status,
                                 @RequestParam("prioridade") String prioridade,
                                 @RequestParam("prazoExecucao") String prazoExecucao,
                                 @RequestParam(name = "observacoes", required = false) String observacoes,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        try {
            ordemServicoService.editar(
                    id,
                    equipeResponsavel,
                    status,
                    prioridade,
                    prazoExecucao,
                    observacoes,
                    responsavelAdmin(session),
                    matriculaAdmin(session)
            );
            redirectAttributes.addFlashAttribute("sucesso", "Ordem de serviço atualizada com sucesso.");
            return "redirect:/admin/os";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/admin/os/" + id + "/editar";
        }
    }

    @PostMapping("/os/cancelar/{id}")
    public String cancelarOS(@PathVariable("id") Long id,
                             @RequestParam("motivo") String motivo,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        try {
            ordemServicoService.cancelar(id, motivo, responsavelAdmin(session), matriculaAdmin(session));
            redirectAttributes.addFlashAttribute("sucesso", "Ordem de serviço cancelada com sucesso.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/os";
    }

    @PostMapping("/os/fechar/{id}")
    public String fecharOS(@PathVariable("id") Long id,
                           @RequestParam("observacoes") String observacoes,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        try {
            ordemServicoService.fechar(id, observacoes, responsavelAdmin(session), matriculaAdmin(session));
            redirectAttributes.addFlashAttribute("sucesso", "Ordem de serviço fechada com sucesso.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/os";
    }

    @GetMapping("/cidadaos")
    public String listarCidadaos(@RequestParam(name = "termo", required = false) String termo,
                                 @RequestParam(name = "status", required = false, defaultValue = "TODOS") String status,
                                 HttpSession session,
                                 Model model) {
        if (semAdminLogado(session)) {
            return "redirect:/cidadao/login";
        }

        String busca = texto(termo).toLowerCase();
        String buscaNumeros = normalizarNumeros(termo);
        List<Usuario> cidadaos = usuarioRepository.findAllByOrderByNomeAsc()
                .stream()
                .filter(usuario -> usuario instanceof Cidadao)
                .filter(usuario -> "TODOS".equals(status) || status.equals(usuario.getStatus()))
                .filter(usuario -> busca.isBlank()
                        || usuario.getNome().toLowerCase().contains(busca)
                        || usuario.getEmail().toLowerCase().contains(busca)
                        || (!buscaNumeros.isBlank() && usuario.getCpf().contains(buscaNumeros)))
                .toList();

        Map<Long, Long> relatosAtivos = cidadaos.stream()
                .collect(Collectors.toMap(
                        Usuario::getId,
                        usuario -> relatoRepository.countByCidadaoIdAndStatusIn(usuario.getId(), STATUS_ATIVOS)
                ));

        model.addAttribute("cidadaos", cidadaos);
        model.addAttribute("relatosAtivos", relatosAtivos);
        model.addAttribute("termo", termo);
        model.addAttribute("statusAtual", status);
        return "admin_cidadaos";
    }

    private void prepararModeloPainel(Model model, String statusFiltro, String bairro, String tipoProblema,
                                      String cpf, String dataInicio, String dataFim, List<Relato> relatos) {
        List<Object[]> dadosGrafico = relatoRepository.contarRelatosPorBairro();
        List<String> bairrosGrafico = dadosGrafico.stream()
                .map(item -> String.valueOf(item[0]))
                .toList();
        List<Long> quantidadesGrafico = dadosGrafico.stream()
                .map(item -> ((Number) item[1]).longValue())
                .toList();

        model.addAttribute("relatos", relatos);
        model.addAttribute("bairrosGrafico", bairrosGrafico);
        model.addAttribute("quantidadesGrafico", quantidadesGrafico);
        model.addAttribute("statusAtual", statusFiltro);
        model.addAttribute("bairroFiltro", bairro);
        model.addAttribute("tipoProblemaAtual", tipoProblema);
        model.addAttribute("cpfFiltro", cpf);
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        model.addAttribute("totalAbertos", relatoRepository.countByStatusIn(STATUS_ATIVOS));
        model.addAttribute("totalPendentes", relatoRepository.countByStatus("PENDENTE"));
        model.addAttribute("totalFechados", relatoRepository.countByStatus("CONCLUIDA"));
        model.addAttribute("totalCancelados", relatoRepository.countByStatus("CANCELADO"));
    }

    private LocalDateTime inicioDoDia(String data) {
        LocalDate dataNormalizada = dataFormularioOuNull(data);
        return dataNormalizada == null ? LocalDateTime.of(1900, 1, 1, 0, 0) : dataNormalizada.atStartOfDay();
    }

    private LocalDateTime fimDoDia(String data) {
        LocalDate dataNormalizada = dataFormularioOuNull(data);
        return dataNormalizada == null ? LocalDateTime.of(9999, 12, 31, 23, 59, 59) : dataNormalizada.atTime(LocalTime.MAX);
    }

    private LocalDate dataFormularioOuNull(String data) {
        if (texto(data).isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texto(data));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String atributoSessao(HttpSession session, String nome) {
        Object valor = session.getAttribute(nome);
        return valor == null ? "" : String.valueOf(valor);
    }

    private String responsavelAdmin(HttpSession session) {
        return atributoSessao(session, "usuarioNome");
    }

    private String matriculaAdmin(HttpSession session) {
        String matricula = atributoSessao(session, "adminMatricula");
        return matricula.isBlank() ? "NAO_INFORMADA" : matricula;
    }

    private String normalizarNumeros(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    private boolean semAdminLogado(HttpSession session) {
        return session.getAttribute("usuarioId") == null || !"ADMIN".equals(session.getAttribute("usuarioTipo"));
    }
}
