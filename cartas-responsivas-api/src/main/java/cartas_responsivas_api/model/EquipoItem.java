package cartas_responsivas_api.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "equipos_item")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EquipoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String tipo;

    @Column(length = 100)
    private String marca;

    @Column(length = 120)
    private String modelo;

    @Column(length = 120)
    private String numeroSerie;

    @Column(length = 120)
    private String hostname;

    @Column(length = 500)
    private String detalles;

    // Ficha técnica para Sistemas (no se muestra en la carta del usuario)
    @Column(length = 140)
    private String procesador;

    @Column(length = 60)
    private String memoriaRam;

    @Column(length = 140)
    private String discoDuro;

    @Column(length = 120)
    private String sistemaOperativo;

    @Column(length = 60)
    private String ip;

    @Column(length = 60)
    private String mac;

    @Column(length = 80)
    private String dominio;

    @Column(length = 80)
    private String usuarioAd;

    // Ciclo de vida del activo: ASIGNADO | LIBERADO
    @Builder.Default
    @Column(length = 30)
    private String estado = "ASIGNADO";

    private LocalDateTime fechaLiberacion;

    @Column(length = 250)
    private String motivoLiberacion;

    @Column(length = 120)
    private String liberadoPor;

    @PrePersist
    protected void onCreateItem() {
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "ASIGNADO";
        }
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsiva_id", nullable = false)
    @JsonBackReference
    private ResponsivaComputo responsiva;
}