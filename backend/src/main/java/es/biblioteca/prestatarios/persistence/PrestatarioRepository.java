package es.biblioteca.prestatarios.persistence;

import es.biblioteca.prestatarios.domain.Prestatario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrestatarioRepository extends JpaRepository<Prestatario, Long> {
    boolean existsByCorreo(String correo);

    boolean existsByCorreoAndIdNot(String correo, Long id);
}
