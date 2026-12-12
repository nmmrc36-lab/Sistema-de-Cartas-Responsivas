package cartas_responsivas_api.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "responsivas_movil")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponsivaMovil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 80)
    private String compania;

    @Column(length = 40)
    private String numeroTelefono;

    @Column(length = 80)
    private String marca;

    @Column(length = 100)
    private String modelo;

    @Column(length = 80)
    private String idEquipo;

    @Column(length = 80)
    private String sim;

    @Column(length = 100)
    private String serie;

    @Column(length = 60)
    private String imei;

    @Column(nullable = false)
    private LocalDate fechaEntrega;

    @Column(length = 140)
    private String planAsignado;

    @Column(length = 300)
    private String caracteristicasPlan;

    private boolean bateriaOriginal;
    private boolean cargadorUsb;
    private boolean documentacion;
    private boolean funda;
    private boolean audifonos;

    @Column(length = 500)
    private String comentarios;

    @Column(nullable = false, length = 160)
    private String nombreEmpleado;

    @Column(length = 160)
    private String jefeDirecto;

    @Column(length = 60)
    private String numeroEmpleado;

    @Column(length = 120)
    private String puesto;

    @Column(length = 120)
    private String departamento;

    // Ciclo de vida del activo móvil: ASIGNADO | LIBERADO
    @Builder.Default
    @Column(length = 30)
    private String estado = "ASIGNADO";

    private LocalDateTime fechaLiberacion;

    @Column(length = 250)
    private String motivoLiberacion;

    @Column(length = 120)
    private String liberadoPor;

    @Column(nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    @PrePersist
    protected void onCreate() {
        this.creadoEn = LocalDateTime.now();
        if (this.fechaEntrega == null) {
            this.fechaEntrega = LocalDate.now();
        }
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "ASIGNADO";
        }
    }
}