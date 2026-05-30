package br.com.iluminacaopublica.repository;

import br.com.iluminacaopublica.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCpf(String cpf);
    Optional<Usuario> findByEmailIgnoreCase(String email);
    List<Usuario> findAllByOrderByNomeAsc();
}
