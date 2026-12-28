package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.out.MorosoGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.persistence.entity.MorosoGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.persistence.mapper.MorosoGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.persistence.repository.JpaMorosoGuaraniRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaMorosoGuaraniRepositoryAdapter implements MorosoGuaraniRepository {

    private final JpaMorosoGuaraniRepository jpaMorosoGuaraniRepository;
    private final MorosoGuaraniMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<MorosoGuarani> findById(Integer idMoroso) {
        return jpaMorosoGuaraniRepository.findById(idMoroso)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MorosoGuarani> findAll() {
        return jpaMorosoGuaraniRepository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MorosoGuarani> findAllByAlumno(Integer alumno) {
        return jpaMorosoGuaraniRepository.findAllByAlumnoOrderByIdMorosoAsc(alumno).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MorosoGuarani> findByNroTransaccion(Integer nroTransaccion) {
        return jpaMorosoGuaraniRepository.findByNroTransaccion(nroTransaccion)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional
    public MorosoGuarani save(MorosoGuarani moroso) {
        MorosoGuaraniEntity saved = jpaMorosoGuaraniRepository.save(mapper.toEntity(moroso));
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional
    public void deleteById(Integer idMoroso) {
        jpaMorosoGuaraniRepository.deleteById(idMoroso);
    }
}
