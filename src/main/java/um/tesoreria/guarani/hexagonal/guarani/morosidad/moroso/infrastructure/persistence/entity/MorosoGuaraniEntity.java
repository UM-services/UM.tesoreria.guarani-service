package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "int_sq_morosos", schema = "negocio")
public class MorosoGuaraniEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "morosoGuaraniSeq")
    @SequenceGenerator(name = "morosoGuaraniSeq", sequenceName = "negocio.int_sq_morosos_seq", allocationSize = 1)
    @Column(name = "id_moroso", nullable = false)
    private Integer idMoroso;

    @Column(name = "alumno", nullable = false)
    private Integer alumno;

    @Column(name = "nro_transaccion", nullable = false)
    private Integer nroTransaccion;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;
}
