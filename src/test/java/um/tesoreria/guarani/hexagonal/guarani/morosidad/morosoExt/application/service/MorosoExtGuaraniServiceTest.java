package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.exception.MorosoExtGuaraniConflictException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.exception.MorosoExtGuaraniException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.usecases.*;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.out.MorosoExtGuaraniRepository;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MorosoExtGuaraniServiceTest {

    private MorosoExtGuaraniService service;

    @BeforeEach
    void setUp() {
        var repository = new InMemoryMorosoExtRepository();
        service = new MorosoExtGuaraniService(
                new GetMorosoExtGuaraniUseCaseImpl(repository),
                new GetAllMorososExtGuaraniUseCaseImpl(repository),
                new GetMorososExtGuaraniByIdMorosoUseCaseImpl(repository),
                new CreateMorosoExtGuaraniUseCaseImpl(repository),
                new UpdateMorosoExtGuaraniUseCaseImpl(repository),
                new DeleteMorosoExtGuaraniUseCaseImpl(repository));
    }

    @Test
    void creaYBuscasPorClaveCompuesta() {
        MorosoExtGuarani created = service.create(MorosoExtGuarani.builder()
                .idMorosoExt(56112).tipoDeuda((short) 1).deuda(new BigDecimal("150.25")).build());

        assertThat(created.getIdMorosoExt()).isEqualTo(56112);
        assertThat(created.getTipoDeuda()).isEqualTo((short) 1);
        assertThat(created.getDeuda()).isEqualByComparingTo("150.25");
        assertThat(service.getById(56112, (short) 1).getDeuda()).isEqualByComparingTo("150.25");
    }

    @Test
    void respetaElTipoDeDeudaEnLaClave() {
        service.create(MorosoExtGuarani.builder()
                .idMorosoExt(56112).tipoDeuda((short) 1).deuda(BigDecimal.ONE).build());
        service.create(MorosoExtGuarani.builder()
                .idMorosoExt(56112).tipoDeuda((short) 2).deuda(BigDecimal.TEN).build());
        service.create(MorosoExtGuarani.builder()
                .idMorosoExt(56113).tipoDeuda((short) 2).deuda(BigDecimal.ONE).build());

        assertThat(service.getAll()).hasSize(3);
        assertThat(service.getByIdMoroso(56112)).hasSize(2);
        assertThat(service.getByIdMoroso(null)).isEmpty();
    }

    @Test
    void rechazaDuplicado() {
        service.create(MorosoExtGuarani.builder()
                .idMorosoExt(56112).tipoDeuda((short) 2).deuda(BigDecimal.ONE).build());

        assertThatThrownBy(() -> service.create(MorosoExtGuarani.builder()
                .idMorosoExt(56112).tipoDeuda((short) 2).deuda(BigDecimal.TEN).build()))
                .isInstanceOf(MorosoExtGuaraniConflictException.class);
    }

    @Test
    void actualizaDeudaYElimina() {
        service.create(MorosoExtGuarani.builder()
                .idMorosoExt(56112).tipoDeuda((short) 2).deuda(new BigDecimal("1.00")).build());

        MorosoExtGuarani updated = service.update(56112, (short) 2, new BigDecimal("99.90"));
        assertThat(updated.getDeuda()).isEqualByComparingTo("99.90");

        service.delete(56112, (short) 2);
        assertThat(service.getAll()).isEmpty();
        assertThatThrownBy(() -> service.getById(56112, (short) 2))
                .isInstanceOf(MorosoExtGuaraniException.class);
        assertThatThrownBy(() -> service.update(56112, (short) 2, BigDecimal.ONE))
                .isInstanceOf(MorosoExtGuaraniException.class);
        assertThatThrownBy(() -> service.delete(56112, (short) 2))
                .isInstanceOf(MorosoExtGuaraniException.class);
    }

    private static final class InMemoryMorosoExtRepository implements MorosoExtGuaraniRepository {

        private final Map<String, MorosoExtGuarani> data = new LinkedHashMap<>();

        @Override
        public Optional<MorosoExtGuarani> findById(Integer idMorosoExt, Short tipoDeuda) {
            return Optional.ofNullable(data.get(key(idMorosoExt, tipoDeuda)));
        }

        @Override
        public List<MorosoExtGuarani> findAll() {
            return List.copyOf(data.values());
        }

        @Override
        public List<MorosoExtGuarani> findAllByIdMorosoExt(Integer idMorosoExt) {
            return data.values().stream()
                    .filter(m -> Objects.equals(m.getIdMorosoExt(), idMorosoExt))
                    .toList();
        }

        @Override
        public MorosoExtGuarani save(MorosoExtGuarani morosoExt) {
            data.put(key(morosoExt.getIdMorosoExt(), morosoExt.getTipoDeuda()), morosoExt);
            return morosoExt;
        }

        @Override
        public void deleteById(Integer idMorosoExt, Short tipoDeuda) {
            data.remove(key(idMorosoExt, tipoDeuda));
        }

        private String key(Integer idMorosoExt, Short tipoDeuda) {
            return idMorosoExt + ":" + tipoDeuda;
        }
    }
}
