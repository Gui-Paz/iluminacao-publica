package br.com.iluminacaopublica;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class NavegacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void painelCidadaoRenderizaMenuSuperior() throws Exception {
        mockMvc.perform(get("/cidadao/painel")
                        .sessionAttr("usuarioId", 1L)
                        .sessionAttr("usuarioNome", "Usuário Teste")
                        .sessionAttr("usuarioTipo", "CIDADAO"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Criar Chamado")))
                .andExpect(content().string(containsString("Meus Chamados")));
    }

    @Test
    void menuAdministrativoRenderizaBlocoInicial() throws Exception {
        mockMvc.perform(get("/admin/menu")
                        .sessionAttr("usuarioId", 1L)
                        .sessionAttr("usuarioNome", "Admin Teste")
                        .sessionAttr("usuarioTipo", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Área do Administrador")))
                .andExpect(content().string(containsString("Gerenciar O.S.")));
    }

    @Test
    void paginaInternaCidadaoRenderizaBotaoVoltarAoMenu() throws Exception {
        mockMvc.perform(get("/relato/novo")
                        .sessionAttr("usuarioId", 1L)
                        .sessionAttr("usuarioNome", "Usuário Teste")
                .sessionAttr("usuarioTipo", "CIDADAO"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Voltar ao menu")))
                .andExpect(content().string(containsString("page-back-button")))
                .andExpect(content().string(containsString("/cidadao/painel")))
                .andExpect(content().string(not(containsString("navbar-back"))));
    }

    @Test
    void paginaInternaAdminRenderizaBotaoVoltarAoMenu() throws Exception {
        mockMvc.perform(get("/admin/painel")
                        .sessionAttr("usuarioId", 1L)
                        .sessionAttr("usuarioNome", "Admin Teste")
                        .sessionAttr("usuarioTipo", "ADMIN")
                .sessionAttr("adminMatricula", "ADM001"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Voltar ao menu")))
                .andExpect(content().string(containsString("page-back-button")))
                .andExpect(content().string(containsString("/admin/menu")))
                .andExpect(content().string(not(containsString("navbar-back"))));
    }
}
