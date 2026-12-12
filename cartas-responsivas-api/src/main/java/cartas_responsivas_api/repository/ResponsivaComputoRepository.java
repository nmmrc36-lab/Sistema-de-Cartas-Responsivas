package cartas_responsivas_api.repository;

import cartas_responsivas_api.model.ResponsivaComputo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResponsivaComputoRepository extends JpaRepository<ResponsivaComputo, Long> {
    List<ResponsivaComputo> findAllByOrderByCreadoEnDesc();
    List<ResponsivaComputo> findByNombreUsuarioContainingIgnoreCaseOrderByCreadoEnDesc(String nombreUsuario);
}