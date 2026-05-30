package br.com.iluminacaopublica.controller;

import br.com.iluminacaopublica.model.Cidadao;
import br.com.iluminacaopublica.model.Relato;
import br.com.iluminacaopublica.service.RelatoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/relato")
public class RelatoController {

    @Autowired
    private RelatoService relatoService;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    @GetMapping("/novo")
    public String exibirFormularioRelato(HttpSession session, Model model) {
        if (semCidadaoLogado(session)) {
            return "redirect:/cidadao/login";
        }

        model.addAttribute("relato", new Relato());
        return "novo_relato";
    }

    @PostMapping("/salvar")
    public String guardarRelato(@ModelAttribute("relato") Relato relato,
                                @RequestParam("foto") MultipartFile foto,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        if (semCidadaoLogado(session)) {
            return "redirect:/cidadao/login";
        }

        try {
            Cidadao cidadao = new Cidadao();
            cidadao.setId((Long) session.getAttribute("usuarioId"));
            relato.setCidadao(cidadao);
            relato.setCep(normalizarCepOpcional(relato.getCep()));
            relato.setNomeFoto(salvarFoto(foto));

            Relato relatoSalvo = relatoService.guardarRelato(relato);
            redirectAttributes.addFlashAttribute("sucesso", "Chamado enviado com sucesso. Protocolo #" + relatoSalvo.getId() + " gerado.");
            return "redirect:/relato/novo";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/relato/novo";
        }
    }

    private String salvarFoto(MultipartFile foto) throws IOException {
        if (foto == null || foto.isEmpty()) {
            return "";
        }

        String nomeOriginal = foto.getOriginalFilename() == null ? "foto.jpg" : foto.getOriginalFilename();
        String extensao = ".jpg";
        int ponto = nomeOriginal.lastIndexOf('.');
        if (ponto >= 0 && ponto < nomeOriginal.length() - 1) {
            extensao = nomeOriginal.substring(ponto).toLowerCase();
        }

        if (!extensao.matches("\\.(jpg|jpeg|png)$")) {
            throw new RuntimeException("Envie uma foto nos formatos JPG ou PNG.");
        }

        Path pastaRelatos = Path.of(uploadDir, "relatos").toAbsolutePath().normalize();
        Files.createDirectories(pastaRelatos);

        String carimbo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String nomeArquivo = "relato-" + carimbo + extensao;
        Path destino = pastaRelatos.resolve(nomeArquivo);
        foto.transferTo(destino.toFile());

        return "relatos/" + nomeArquivo;
    }

    private String normalizarNumeros(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    private String normalizarCepOpcional(String valor) {
        String numeros = normalizarNumeros(valor);
        if (numeros.isBlank()) {
            return null;
        }
        if (!numeros.matches("\\d{8}")) {
            throw new RuntimeException("Informe um CEP válido com 8 números.");
        }
        return numeros;
    }

    private boolean semCidadaoLogado(HttpSession session) {
        return session.getAttribute("usuarioId") == null || !"CIDADAO".equals(session.getAttribute("usuarioTipo"));
    }
}
