package es.biblioteca.prestamos.persistence;

import es.biblioteca.prestamos.domain.Prestamo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {
    @Override
    @EntityGraph(attributePaths = {"libro", "prestatario"})
    Optional<Prestamo> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"libro", "prestatario"})
    List<Prestamo> findAll();

    boolean existsByLibro_Id(Long libroId);

    boolean existsByPrestatario_Id(Long prestatarioId);

    boolean existsByLibro_IdAndFechaDevolucionIsNull(Long libroId);
}
