package cartas_responsivas_api.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Tabla de auditoría para registrar cada movimiento interno de TI de un activo
 * (ASIGNACION, LIBERACION, MANTENIMIENTO, SCRAP, REASIGNACION) tanto en cómputo como en telefonía móvil.
 */
@Entity
@Table(
        name = "movimientos_activos",
        indexes = {
                @Index(name = "idx_mov_activo_serie", columnList = "numeroSerie"),
                @Index(name = "idx_mov_activo_fecha", columnList = "fechaMovimiento")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovimientoActivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // COMPUTO | MOVIL
    @Column(nullable = false, length = 30)
    private String categoriaActivo;

    // ASIGNACION | LIBERACION | MANTENIMIENTO | SCRAP | REASIGNACION
    @Column(nullable = false, length = 40)
    private String tipoMovimiento;

    // ASIGNADO | LIBERADO | MANTENIMIENTO | SCRAP
    @Column(nullable = false, length = 30)
    private String estadoResultante;

    // Identificadores del activo y folio origen
    private Long folioResponsivaId;
    private Long equipoItemId;
    private Long movilId;

    @Column(length = 80)
    private String tipoEquipo;

    @Column(length = 100)
    private String marca;

    @Column(length = 120)
    private String modelo;

    @Column(length = 120)
    private String numeroSerie;

    @Column(length = 60)
    private String imei;

    @Column(length = 120)
    private String hostname;

    @Column(length = 40)
    private String numeroTelefono;

    // Datos del colaborador o área involucrada
    @Column(length = 60)
    private String numeroEmpleado;

    @Column(length = 160)
    private String nombreColaborador;

    @Column(length = 120)
    private String departamento;

    @Column(length = 120)
    private String ubicacion;

    // Auditoría del movimiento
    @Column(length = 250)
    private String motivo;

    @Column(length = 120)
    private String realizadoPor;

    @Column(length = 500)
    private String detalle;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaMovimiento;

    @PrePersist
    protected void onCreateMovimiento() {
        if (this.fechaMovimiento == null) {
            this.fechaMovimiento = LocalDateTime.now();
        }
    }
}