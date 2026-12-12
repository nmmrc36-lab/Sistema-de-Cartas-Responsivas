package cartas_responsivas_api.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "responsivas_computo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponsivaComputo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String nombreUsuario;

    @Column(length = 120)
    private String departamento;

    @Column(length = 120)
    private String ubicacion;

    @Column(length = 120)
    private String puesto;

    @Column(length = 60)
    private String numeroEmpleado;

    @Column(length = 150)
    private String correo;

    @Column(nullable = false)
    private LocalDate fechaEntrega;

    @Column(length = 160)
    private String entregaSistemas;

    @Column(length = 600)
    private String observaciones;

    @Column(nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    @Builder.Default
    @OneToMany(mappedBy = "responsiva", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<EquipoItem> equipos = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.creadoEn = LocalDateTime.now();
        if (this.fechaEntrega == null) {
            this.fechaEntrega = LocalDate.now();
        }
        if (this.entregaSistemas == null || this.entregaSistemas.isBlank()) {
            this.entregaSistemas = "Sistemas";
        }
    }

    public void agregarEquipo(EquipoItem item) {
        if (item == null) return;
        if (this.equipos == null) {
            this.equipos = new ArrayList<>();
        }
        if (item.getTipo() == null || item.getTipo().isBlank()) {
            item.setTipo("Equipo");
        }
        item.setResponsiva(this);
        this.equipos.add(item);
    }

    public void setEquipos(List<EquipoItem> equipos) {
        if (this.equipos == null) {
            this.equipos = new ArrayList<>();
        } else {
            this.equipos.clear();
        }
        if (equipos != null) {
            equipos.forEach(this::agregarEquipo);
        }
    }
}
