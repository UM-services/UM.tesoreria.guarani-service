package um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.domain.model.RequisitoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.domain.model.RequisitoTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.domain.ports.out.RequisitoGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.infrastructure.persistence.entity.RequisitoGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.infrastructure.persistence.mapper.RequisitoGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.infrastructure.persistence.repository.JpaRequisitoGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoTipo.domain.ports.in.GetAllRequisitoTiposUseCase;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaRequisitoGuaraniRepositoryAdapter implements RequisitoGuaraniRepository {

    private final JpaRequisitoGuaraniRepository jpaRequisitoGuaraniRepository;
    private final RequisitoGuaraniMapper mapper;
    private final GetAllRequisitoTiposUseCase getAllRequisitoTiposUseCase;

    @Override
    public Optional<RequisitoGuarani> findByRequisitoId(Integer requisitoId) {
        return jpaRequisitoGuaraniRepository.findById(requisitoId)
                .map(this::toDomain);
    }

    @Override
    public List<RequisitoGuarani> findAll() {
        return jpaRequisitoGuaraniRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<RequisitoGuarani> findByRequisitoTipo(Integer requisitoTipo) {
        return jpaRequisitoGuaraniRepository.findByRequisitoTipo(requisitoTipo).stream()
                .map(this::toDomain)
                .toList();
    }

    private RequisitoGuarani toDomain(RequisitoGuaraniEntity entity) {
        RequisitoGuarani domain = mapper.toDomain(entity);
        if (domain == null || domain.getRequisitoTipo() == null) {
            return domain;
        }
        for (var tipo : getAllRequisitoTiposUseCase.getAll()) {
            if (Objects.equals(tipo.getRequisitoTipo(), domain.getRequisitoTipo())) {
                domain.setRequisitoTipoRel(RequisitoTipoResumen.builder()
                        .requisitoTipo(tipo.getRequisitoTipo())
                        .nombre(tipo.getNombre())
                        .descripcion(tipo.getDescripcion())
                        .regla(tipo.getRegla())
                        .publico(tipo.getPublico())
                        .icono(tipo.getIcono())
                        .build());
                break;
            }
        }
        return domain;
    }
}
