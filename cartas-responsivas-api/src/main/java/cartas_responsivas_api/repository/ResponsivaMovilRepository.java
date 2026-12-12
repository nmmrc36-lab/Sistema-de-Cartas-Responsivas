package cartas_responsivas_api.repository;

import cartas_responsivas_api.model.ResponsivaMovil;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResponsivaMovilRepository extends JpaRepository<ResponsivaMovil, Long> {
    List<ResponsivaMovil> findAllByOrderByCreadoEnDesc();
    List<ResponsivaMovil> findByNombreEmpleadoContainingIgnoreCaseOrderByCreadoEnDesc(String nombreEmpleado);
}