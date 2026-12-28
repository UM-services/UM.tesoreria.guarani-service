package um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.domain.model.UbicacionGuarani;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.domain.model.UbicacionTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.domain.ports.out.UbicacionGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.infrastructure.persistence.entity.UbicacionGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.infrastructure.persistence.mapper.UbicacionGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.infrastructure.persistence.repository.JpaUbicacionGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacionTipo.domain.ports.in.GetAllUbicacionTiposUseCase;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaUbicacionGuaraniRepositoryAdapter implements UbicacionGuaraniRepository {

    private final JpaUbicacionGuaraniRepository jpaUbicacionGuaraniRepository;
    private final UbicacionGuaraniMapper mapper;
    private final GetAllUbicacionTiposUseCase getAllUbicacionTiposUseCase;

    @Override
    public Optional<UbicacionGuarani> findByUbicacionId(Integer ubicacionId) {
        return jpaUbicacionGuaraniRepository.findById(ubicacionId)
                .map(this::toDomain);
    }

    @Override
    public List<UbicacionGuarani> findAll() {
        return jpaUbicacionGuaraniRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<UbicacionGuarani> findAllByUbicacionTipo(Integer ubicacionTipo) {
        return jpaUbicacionGuaraniRepository.findAllByUbicacionTipo(ubicacionTipo).stream()
                .map(this::toDomain)
                .toList();
    }

    private UbicacionGuarani toDomain(UbicacionGuaraniEntity entity) {
        UbicacionGuarani domain = mapper.toDomain(entity);
        if (domain == null || domain.getUbicacionTipo() == null) {
            return domain;
        }
        for (var tipo : getAllUbicacionTiposUseCase.getAll()) {
            if (Objects.equals(tipo.getUbicacionTipo(), domain.getUbicacionTipo())) {
                domain.setUbicacionTipoRel(UbicacionTipoResumen.builder()
                        .ubicacionTipo(tipo.getUbicacionTipo())
                        .nombre(tipo.getNombre())
                        .descripcion(tipo.getDescripcion())
                        .build());
                break;
            }
        }
        return domain;
    }
}
