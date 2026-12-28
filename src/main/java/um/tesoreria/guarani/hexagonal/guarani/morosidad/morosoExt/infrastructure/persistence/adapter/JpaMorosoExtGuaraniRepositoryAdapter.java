package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.out.MorosoExtGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.persistence.entity.MorosoExtGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.persistence.mapper.MorosoExtGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.persistence.repository.JpaMorosoExtGuaraniRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaMorosoExtGuaraniRepositoryAdapter implements MorosoExtGuaraniRepository {

    private final JpaMorosoExtGuaraniRepository jpaMorosoExtGuaraniRepository;
    private final MorosoExtGuaraniMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<MorosoExtGuarani> findById(Integer idMorosoExt, Short tipoDeuda) {
        return jpaMorosoExtGuaraniRepository
                .findById(new MorosoExtGuaraniEntity.CompositeId(idMorosoExt, tipoDeuda))
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MorosoExtGuarani> findAll() {
        return jpaMorosoExtGuaraniRepository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MorosoExtGuarani> findAllByIdMorosoExt(Integer idMorosoExt) {
        return jpaMorosoExtGuaraniRepository.findAllByIdMorosoExtOrderByTipoDeudaAsc(idMorosoExt).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public MorosoExtGuarani save(MorosoExtGuarani morosoExt) {
        MorosoExtGuaraniEntity saved = jpaMorosoExtGuaraniRepository.save(mapper.toEntity(morosoExt));
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional
    public void deleteById(Integer idMorosoExt, Short tipoDeuda) {
        jpaMorosoExtGuaraniRepository.deleteById(
                new MorosoExtGuaraniEntity.CompositeId(idMorosoExt, tipoDeuda));
    }
}
