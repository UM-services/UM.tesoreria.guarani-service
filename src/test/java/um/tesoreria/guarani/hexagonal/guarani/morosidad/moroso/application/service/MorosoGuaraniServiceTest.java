package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.exception.MorosoGuaraniConflictException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.exception.MorosoGuaraniException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.usecases.*;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.out.MorosoGuaraniRepository;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MorosoGuaraniServiceTest {

    private InMemoryMorosoRepository repository;
    private MorosoGuaraniService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryMorosoRepository();
        service = new MorosoGuaraniService(
                new GetMorosoGuaraniUseCaseImpl(repository),
                new GetAllMorososGuaraniUseCaseImpl(repository),
                new GetMorososGuaraniByAlumnoUseCaseImpl(repository),
                new GetMorosoGuaraniByNroTransaccionUseCaseImpl(repository),
                new CreateMorosoGuaraniUseCaseImpl(repository),
                new UpdateMorosoGuaraniUseCaseImpl(repository),
                new DeleteMorosoGuaraniUseCaseImpl(repository));
    }

    @Test
    void creaMorosoConFechaPorDefectoYAsignaId() {
        MorosoGuarani created = service.create(MorosoGuarani.builder()
                .alumno(4353).nroTransaccion(56112).build());

        assertThat(created.getIdMoroso()).isNotNull();
        assertThat(created.getAlumno()).isEqualTo(4353);
        assertThat(created.getNroTransaccion()).isEqualTo(56112);
        assertThat(created.getFecha()).isEqualTo(LocalDate.now());
        assertThat(service.getById(created.getIdMoroso())).isEqualTo(created);
    }

    @Test
    void respetaFechaExplicitaYRechazaTransaccionDuplicada() {
        MorosoGuarani created = service.create(MorosoGuarani.builder()
                .alumno(1).nroTransaccion(100).fecha(LocalDate.of(2026, 12, 17)).build());
        assertThat(created.getFecha()).isEqualTo(LocalDate.of(2026, 12, 17));

        assertThatThrownBy(() -> service.create(MorosoGuarani.builder()
                .alumno(2).nroTransaccion(100).build()))
                .isInstanceOf(MorosoGuaraniConflictException.class);
    }

    @Test
    void listaPorAlumnoYPorTransaccion() {
        service.create(MorosoGuarani.builder().alumno(10).nroTransaccion(1).build());
        service.create(MorosoGuarani.builder().alumno(10).nroTransaccion(2).build());
        service.create(MorosoGuarani.builder().alumno(20).nroTransaccion(3).build());

        assertThat(service.getAll()).hasSize(3);
        assertThat(service.getByAlumno(10)).hasSize(2);
        assertThat(service.getByNroTransaccion(3).getAlumno()).isEqualTo(20);
        assertThat(service.getByAlumno(null)).isEmpty();
    }

    @Test
    void actualizaConservaFechaSiNoSeEnviaYValidaUnicidad() {
        MorosoGuarani created = service.create(MorosoGuarani.builder()
                .alumno(10).nroTransaccion(1).fecha(LocalDate.of(2026, 12, 17)).build());
        service.create(MorosoGuarani.builder().alumno(20).nroTransaccion(2).build());

        MorosoGuarani updated = service.update(created.getIdMoroso(), MorosoGuarani.builder()
                .alumno(11).nroTransaccion(1).build());
        assertThat(updated.getAlumno()).isEqualTo(11);
        assertThat(updated.getFecha()).isEqualTo(LocalDate.of(2026, 12, 17));

        assertThatThrownBy(() -> service.update(created.getIdMoroso(), MorosoGuarani.builder()
                .alumno(11).nroTransaccion(2).build()))
                .isInstanceOf(MorosoGuaraniConflictException.class);
        assertThatThrownBy(() -> service.update(999, MorosoGuarani.builder()
                .alumno(11).nroTransaccion(1).build()))
                .isInstanceOf(MorosoGuaraniException.class);
    }

    @Test
    void eliminaYFallaSiNoExiste() {
        MorosoGuarani created = service.create(MorosoGuarani.builder()
                .alumno(10).nroTransaccion(1).build());

        service.delete(created.getIdMoroso());

        assertThat(service.getAll()).isEmpty();
        assertThatThrownBy(() -> service.getById(created.getIdMoroso()))
                .isInstanceOf(MorosoGuaraniException.class);
        assertThatThrownBy(() -> service.delete(created.getIdMoroso()))
                .isInstanceOf(MorosoGuaraniException.class);
        assertThatThrownBy(() -> service.getByNroTransaccion(1))
                .isInstanceOf(MorosoGuaraniException.class);
    }

    private static final class InMemoryMorosoRepository implements MorosoGuaraniRepository {

        private final Map<Integer, MorosoGuarani> data = new LinkedHashMap<>();
        private int nextId = 1;

        @Override
        public Optional<MorosoGuarani> findById(Integer idMoroso) {
            return Optional.ofNullable(data.get(idMoroso));
        }

        @Override
        public List<MorosoGuarani> findAll() {
            return List.copyOf(data.values());
        }

        @Override
        public List<MorosoGuarani> findAllByAlumno(Integer alumno) {
            return data.values().stream().filter(m -> Objects.equals(m.getAlumno(), alumno)).toList();
        }

        @Override
        public Optional<MorosoGuarani> findByNroTransaccion(Integer nroTransaccion) {
            return data.values().stream()
                    .filter(m -> Objects.equals(m.getNroTransaccion(), nroTransaccion))
                    .findFirst();
        }

        @Override
        public MorosoGuarani save(MorosoGuarani moroso) {
            if (moroso.getIdMoroso() == null) {
                moroso.setIdMoroso(nextId++);
            }
            data.put(moroso.getIdMoroso(), moroso);
            return moroso;
        }

        @Override
        public void deleteById(Integer idMoroso) {
            data.remove(idMoroso);
        }
    }
}
