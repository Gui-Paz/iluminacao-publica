package br.com.iluminacaopublica.service;

import br.com.iluminacaopublica.model.Administrador;
import br.com.iluminacaopublica.model.CadastroDTO;
import br.com.iluminacaopublica.model.Cidadao;
import br.com.iluminacaopublica.model.Usuario;
import br.com.iluminacaopublica.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class UsuarioService {

    private static final Pattern EMAIL_VALIDO = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+[.][A-Za-z]{2,}$");
    private static final Pattern SENHA_FORTE = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,}$");
    private static final Pattern UF_VALIDA = Pattern.compile("^[A-Z]{2}$");

    @Autowired
    private UsuarioRepository repository;

    public Usuario salvarUsuario(CadastroDTO dto) {
        String cpf = normalizarNumeros(dto.getCpf());
        String email = normalizarEmail(dto.getEmail());

        validarCpf(cpf);
        validarEmail(email);
        validarSenha(dto.getSenha());

        if (repository.findByCpf(cpf).isPresent()) {
            throw new RuntimeException("Este CPF já está cadastrado no sistema.");
        }

        if (repository.findByEmailIgnoreCase(email).isPresent()) {
            throw new RuntimeException("Este e-mail já está cadastrado no sistema.");
        }

        Usuario novoUsuario;

        if ("ADMIN".equals(dto.getTipo())) {
            if (dto.getMatricula() == null || dto.getMatricula().isBlank()) {
                throw new RuntimeException("A matrícula é obrigatória para administradores.");
            }
            Administrador admin = new Administrador();
            admin.setMatricula(dto.getMatricula().trim());
            novoUsuario = admin;
        } else {
            novoUsuario = new Cidadao();
        }

        preencherDadosComuns(novoUsuario, dto, cpf, email);
        novoUsuario.setSenha(gerarHash(dto.getSenha()));

        return repository.save(novoUsuario);
    }

    public Usuario autenticar(String identificador, String senha) {
        Usuario usuario = buscarPorEmailOuCpf(identificador)
                .orElseThrow(() -> new RuntimeException("E-mail ou senha inválidos."));

        if (usuario.getStatus() == null || usuario.getStatus().isBlank()) {
            usuario.setStatus("ATIVO");
            repository.save(usuario);
        }

        if (!"ATIVO".equals(usuario.getStatus())) {
            throw new RuntimeException("Este usuário não está ativo no sistema.");
        }

        if (!gerarHash(senha).equals(usuario.getSenha())) {
            throw new RuntimeException("E-mail ou senha inválidos.");
        }

        return usuario;
    }

    public Usuario buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado."));
    }

    public Usuario atualizarPerfil(Long id, String nome, String email, String telefone, String senha,
                                   String cep, String logradouro, String numero, String bairro,
                                   String municipio, String estado, String complemento) {
        Usuario usuario = buscarPorId(id);
        String emailNormalizado = normalizarEmail(email);

        validarEmail(emailNormalizado);

        repository.findByEmailIgnoreCase(emailNormalizado)
                .filter(usuarioEncontrado -> !usuarioEncontrado.getId().equals(id))
                .ifPresent(usuarioEncontrado -> {
                    throw new RuntimeException("Este e-mail já está cadastrado para outro usuário.");
                });

        usuario.setNome(obrigatorio(nome, "Nome"));
        usuario.setEmail(emailNormalizado);
        usuario.setTelefone(obrigatorio(telefone, "Telefone"));
        usuario.setCep(normalizarCepOpcional(cep));
        usuario.setLogradouro(limpar(logradouro));
        usuario.setNumero(limpar(numero));
        usuario.setBairro(limpar(bairro));
        usuario.setMunicipio(limpar(municipio));
        usuario.setEstado(normalizarUf(estado));
        usuario.setComplemento(limpar(complemento));

        if (senha != null && !senha.isBlank()) {
            validarSenha(senha);
            usuario.setSenha(gerarHash(senha));
        }

        return repository.save(usuario);
    }

    private void preencherDadosComuns(Usuario usuario, CadastroDTO dto, String cpf, String email) {
        usuario.setNome(obrigatorio(dto.getNome(), "Nome"));
        usuario.setCpf(cpf);
        usuario.setEmail(email);
        usuario.setTelefone(obrigatorio(dto.getTelefone(), "Telefone"));
        usuario.setFotoPerfil(limpar(dto.getFotoPerfil()));
        usuario.setCep(normalizarCepOpcional(dto.getCep()));
        usuario.setLogradouro(limpar(dto.getLogradouro()));
        usuario.setNumero(limpar(dto.getNumero()));
        usuario.setBairro(limpar(dto.getBairro()));
        usuario.setMunicipio(limpar(dto.getMunicipio()));
        usuario.setEstado(normalizarUf(dto.getEstado()));
        usuario.setComplemento(limpar(dto.getComplemento()));
        usuario.setStatus("ATIVO");
    }

    private String obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new RuntimeException(campo + " é obrigatório.");
        }
        return valor.trim();
    }

    private String limpar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String normalizarEmail(String email) {
        return obrigatorio(email, "E-mail").toLowerCase(Locale.ROOT);
    }

    private java.util.Optional<Usuario> buscarPorEmailOuCpf(String identificador) {
        String valor = obrigatorio(identificador, "E-mail ou CPF");
        if (valor.contains("@")) {
            return repository.findByEmailIgnoreCase(normalizarEmail(valor));
        }
        return repository.findByCpf(normalizarNumeros(valor));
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

    private String normalizarUf(String valor) {
        String uf = limpar(valor).toUpperCase(Locale.ROOT);
        if (uf.isBlank()) {
            return null;
        }
        if (!UF_VALIDA.matcher(uf).matches()) {
            throw new RuntimeException("Informe uma UF válida com 2 letras.");
        }
        return uf;
    }

    private void validarEmail(String email) {
        if (!EMAIL_VALIDO.matcher(email).matches()) {
            throw new RuntimeException("Informe um e-mail válido.");
        }
    }

    private void validarSenha(String senha) {
        if (senha == null || !SENHA_FORTE.matcher(senha).matches()) {
            throw new RuntimeException("A senha deve ter pelo menos 8 caracteres, com letras e números.");
        }
    }

    private void validarCpf(String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}") || cpf.chars().distinct().count() == 1) {
            throw new RuntimeException("Informe um CPF válido com 11 números.");
        }

        int soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (10 - i);
        }
        int digito1 = 11 - (soma % 11);
        if (digito1 >= 10) {
            digito1 = 0;
        }

        soma = 0;
        for (int i = 0; i < 10; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (11 - i);
        }
        int digito2 = 11 - (soma % 11);
        if (digito2 >= 10) {
            digito2 = 0;
        }

        if (digito1 != Character.getNumericValue(cpf.charAt(9))
                || digito2 != Character.getNumericValue(cpf.charAt(10))) {
            throw new RuntimeException("Informe um CPF válido.");
        }
    }

    private String gerarHash(String senha) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(senha.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Não foi possível proteger a senha.");
        }
    }
}
