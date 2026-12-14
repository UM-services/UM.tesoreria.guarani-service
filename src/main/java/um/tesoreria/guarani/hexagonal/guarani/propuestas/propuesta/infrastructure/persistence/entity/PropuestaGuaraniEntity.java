package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaTipo.infrastructure.persistence.entity.PropuestaTipoGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.persistence.entity.PropuestaResponsableAcademicaGuaraniEntity;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sga_propuestas", schema = "negocio")
public class PropuestaGuaraniEntity {

    @Id
    private Integer propuesta;

    private String nombre;
    private String nombreAbreviado;
    private String codigo;
    private Integer propuestaTipo;

    @OneToOne(optional = true)
    @JoinColumn(name = "propuestaTipo", referencedColumnName = "propuestaTipo", insertable = false, updatable = false)
    private PropuestaTipoGuaraniEntity propuestaTipoRel;

    @Column(columnDefinition = "bpchar")
    private String publica;

    private Integer documentoAlta;
    private LocalDate fechaAlta;
    private Integer campoDisciplinar;
    private Integer escalaCumplimiento;
    private Integer documentoBaja;
    private LocalDate fechaBaja;
        private Short aTermino;
    private Integer entidad;

    @Column(columnDefinition = "bpchar")
    private String estado;

    @OneToMany(mappedBy = "propuestaRel")
    private List<PropuestaResponsableAcademicaGuaraniEntity> responsablesAcademicas;

}
