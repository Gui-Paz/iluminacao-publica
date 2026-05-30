package br.com.iluminacaopublica.controller;

import br.com.iluminacaopublica.model.Administrador;
import br.com.iluminacaopublica.model.CadastroDTO;
import br.com.iluminacaopublica.model.Relato;
import br.com.iluminacaopublica.model.Usuario;
import br.com.iluminacaopublica.repository.AuditoriaLogRepository;
import br.com.iluminacaopublica.repository.RelatoRepository;
import br.com.iluminacaopublica.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/cidadao")
public class CidadaoController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RelatoRepository relatoRepository;

    @Autowired
    private AuditoriaLogRepository auditoriaRepository;

    @GetMapping("/cadastro")
    public String exibirFormulario(Model model) {
        if (!model.containsAttribute("dto")) {
            model.addAttribute("dto", new CadastroDTO());
        }
        return "cadastro";
    }

    @PostMapping("/salvar")
    public String salvarCidadao(@ModelAttribute("dto") CadastroDTO dto,
                                RedirectAttributes redirectAttributes) {
        try {
            usuarioService.salvarUsuario(dto);
            redirectAttributes.addFlashAttribute("sucesso", "Cadastro realizado com sucesso. Faça login para acessar o sistema.");
            return "redirect:/cidadao/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            redirectAttributes.addFlashAttribute("dto", dto);
            return "redirect:/cidadao/cadastro";
        }
    }

    @GetMapping("/login")
    public String exibirLogin() {
        return "login";
    }

    @PostMapping("/autenticar")
    public String autenticar(@RequestParam("identificador") String identificador,
                             @RequestParam("senha") String senha,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = usuarioService.autenticar(identificador, senha);

            session.setAttribute("usuarioId", usuario.getId());
            session.setAttribute("usuarioNome", usuario.getNome());
            session.setAttribute("usuarioTipo", usuario instanceof Administrador ? "ADMIN" : "CIDADAO");

            if (usuario instanceof Administrador admin) {
                session.setAttribute("adminMatricula", admin.getMatricula());
                session.setAttribute("adminNivelAcesso", admin.getNivelAcesso());
                return "redirect:/admin/menu";
            }

            return "redirect:/cidadao/painel";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/cidadao/login";
        }
    }

    @GetMapping("/logout")
    public String sair(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("sucesso", "Sessão encerrada com sucesso.");
        return "redirect:/cidadao/login";
    }

    @GetMapping("/painel")
    public String exibirPainel(HttpSession session, Model model) {
        if (semLogin(session)) {
            return "redirect:/cidadao/login";
        }

        if (usuarioAdmin(session)) {
            return "redirect:/admin/menu";
        }

        model.addAttribute("usuarioNome", session.getAttribute("usuarioNome"));
        return "painel";
    }

    @GetMapping("/meus-chamados")
    public String meusChamados(@RequestParam(name = "protocolo", required = false) Long protocolo,
                               @RequestParam(name = "statusFiltro", required = false, defaultValue = "TODOS") String statusFiltro,
                               HttpSession session,
                               Model model) {
        if (semLogin(session)) {
            return "redirect:/cidadao/login";
        }

        if (usuarioAdmin(session)) {
            return "redirect:/admin/menu";
        }

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        List<Relato> meusRelatos = relatoRepository.findByCidadaoIdOrderByDataRegistroDesc(usuarioId)
                .stream()
                .filter(relato -> protocolo == null || relato.getId().equals(protocolo))
                .filter(relato -> "TODOS".equals(statusFiltro) || relato.getStatus().equals(statusFiltro))
                .toList();

        model.addAttribute("relatos", meusRelatos);
        model.addAttribute("usuarioNome", session.getAttribute("usuarioNome"));
        model.addAttribute("protocolo", protocolo);
        model.addAttribute("statusAtual", statusFiltro);

        return "meus_chamados";
    }

    @GetMapping("/meus-chamados/{id}/comprovante")
    public String comprovanteChamado(@PathVariable("id") Long id,
                                     HttpSession session,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        if (semLogin(session)) {
            return "redirect:/cidadao/login";
        }

        if (usuarioAdmin(session)) {
            return "redirect:/admin/menu";
        }

        Relato relato = relatoRepository.findById(id).orElse(null);
        if (relato == null) {
            redirectAttributes.addFlashAttribute("erro", "Chamado não encontrado.");
            return "redirect:/cidadao/meus-chamados";
        }

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        if (!relato.getCidadao().getId().equals(usuarioId)) {
            redirectAttributes.addFlashAttribute("erro", "Este chamado não pertence ao seu usuário.");
            return "redirect:/cidadao/meus-chamados";
        }

        model.addAttribute("relato", relato);
        model.addAttribute("logs", auditoriaRepository.findByEntidadeAndEntidadeIdOrderByDataHoraDesc("RELATO", id));
        model.addAttribute("voltarUrl", "/cidadao/meus-chamados");
        return "comprovante_relato";
    }

    @GetMapping("/perfil")
    public String meuPerfil(HttpSession session, Model model) {
        if (semLogin(session)) {
            return "redirect:/cidadao/login";
        }

        Usuario usuario = usuarioService.buscarPorId((Long) session.getAttribute("usuarioId"));
        model.addAttribute("usuario", usuario);

        return "perfil";
    }

    @GetMapping("/perfil/editar")
    public String editarPerfil(HttpSession session, Model model) {
        if (semLogin(session)) {
            return "redirect:/cidadao/login";
        }

        Usuario usuario = usuarioService.buscarPorId((Long) session.getAttribute("usuarioId"));
        model.addAttribute("usuario", usuario);

        return "editar_perfil";
    }

    @PostMapping("/perfil/atualizar")
    public String atualizarPerfil(@RequestParam("nome") String nome,
                                  @RequestParam("email") String email,
                                  @RequestParam("telefone") String telefone,
                                  @RequestParam(name = "senha", required = false) String senha,
                                  @RequestParam(name = "cep", required = false) String cep,
                                  @RequestParam(name = "logradouro", required = false) String logradouro,
                                  @RequestParam(name = "numero", required = false) String numero,
                                  @RequestParam(name = "bairro", required = false) String bairro,
                                  @RequestParam(name = "municipio", required = false) String municipio,
                                  @RequestParam(name = "estado", required = false) String estado,
                                  @RequestParam(name = "complemento", required = false) String complemento,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        if (semLogin(session)) {
            return "redirect:/cidadao/login";
        }

        try {
            Usuario usuario = usuarioService.atualizarPerfil(
                    (Long) session.getAttribute("usuarioId"),
                    nome,
                    email,
                    telefone,
                    senha,
                    cep,
                    logradouro,
                    numero,
                    bairro,
                    municipio,
                    estado,
                    complemento
            );
            session.setAttribute("usuarioNome", usuario.getNome());
            redirectAttributes.addFlashAttribute("sucesso", "Perfil atualizado com sucesso.");
            return "redirect:/cidadao/perfil";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/cidadao/perfil/editar";
        }
    }

    private boolean semLogin(HttpSession session) {
        return session.getAttribute("usuarioId") == null;
    }

    private boolean usuarioAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("usuarioTipo"));
    }
}
