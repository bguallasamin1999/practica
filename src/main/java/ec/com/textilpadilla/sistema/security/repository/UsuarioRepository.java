package ec.com.textilpadilla.sistema.security.repository;

import ec.com.textilpadilla.sistema.security.entity.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer>, JpaSpecificationExecutor<Usuario> {
    @EntityGraph(attributePaths = "rol")
    Optional<Usuario> findByUsername(String username);

    @Query("select u from Usuario u join fetch u.rol")
    List<Usuario> findAllWithRol();

    @Override
    @EntityGraph(attributePaths = "rol")
    Page<Usuario> findAll(Specification<Usuario> spec, Pageable pageable);

    boolean existsByUsername(String username);
}
