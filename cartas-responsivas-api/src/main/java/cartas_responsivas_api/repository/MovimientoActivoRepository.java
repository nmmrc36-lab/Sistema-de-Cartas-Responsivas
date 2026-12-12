package cartas_responsivas_api.repository;

import cartas_responsivas_api.model.MovimientoActivo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoActivoRepository extends JpaRepository<MovimientoActivo,Long> {

    List<MovimientoActivo> findByNumeroSerieIgnoreCaseOrderByFechaMovimientoDescIdDesc(String numeroSerie);

    List<MovimientoActivo> findByImeiIgnoreCaseOrderByFechaMovimientoDescIdDesc(String imei);

    List<MovimientoActivo> findByEquipoItemIdOrderByFechaMovimientoDescIdDesc(Long equipoItemId);

    List<MovimientoActivo> findByMovilIdOrderByFechaMovimientoDescIdDesc(Long movilId);

    List<MovimientoActivo> findAllByOrderByFechaMovimientoDescIdDesc();
}
