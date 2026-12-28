package um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.domain.ports.in.FindRequisitoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.domain.model.RequisitoPresentadoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.domain.model.RequisitoPresentadoRequisito;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.domain.model.RequisitoPresentadoTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.domain.ports.out.RequisitoPresentadoRepository;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.infrastructure.persistence.entity.RequisitoPresentadoGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.infrastructure.persistence.mapper.RequisitoPresentadoMapper;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.infrastructure.persistence.repository.JpaRequisitoPresentadoGuaraniRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaRequisitoPresentadoGuaraniRepositoryAdapter implements RequisitoPresentadoRepository {

    private final JpaRequisitoPresentadoGuaraniRepository jpaRequisitoPresentadoRepository;
    private final RequisitoPresentadoMapper mapper;
    private final FindRequisitoGuaraniUseCase findRequisitoGuaraniUseCase;

    @Override
    public Optional<RequisitoPresentadoGuarani> findByRequisitoPresentadoId(Integer requisitoPresentadoId) {
        return jpaRequisitoPresentadoRepository.findById(requisitoPresentadoId)
                .map(this::toDomain);
    }

    @Override
    public List<RequisitoPresentadoGuarani> findAll() {
        return jpaRequisitoPresentadoRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<RequisitoPresentadoGuarani> findAllByPersona(Integer persona) {
        return jpaRequisitoPresentadoRepository.findAllByPersona(persona).stream()
                .map(this::toDomain)
                .toList();
    }

    private RequisitoPresentadoGuarani toDomain(RequisitoPresentadoGuaraniEntity entity) {
        RequisitoPresentadoGuarani domain = mapper.toDomain(entity);
        if (domain == null || domain.getRequisito() == null) {
            return domain;
        }
        var requisitoOptional = findRequisitoGuaraniUseCase.findByRequisitoId(domain.getRequisito());
        if (requisitoOptional.isEmpty()) {
            return domain;
        }
        var requisito = requisitoOptional.get();
        var tipoValue = requisito.getRequisitoTipoRel();
        RequisitoPresentadoTipoResumen tipo = tipoValue == null ? null : RequisitoPresentadoTipoResumen.builder()
                .requisitoTipo(tipoValue.getRequisitoTipo())
                .nombre(tipoValue.getNombre())
                .descripcion(tipoValue.getDescripcion())
                .regla(tipoValue.getRegla())
                .publico(tipoValue.getPublico())
                .icono(tipoValue.getIcono())
                .build();
        domain.setRequisitoRel(RequisitoPresentadoRequisito.builder()
                .requisito(requisito.getRequisito())
                .nombre(requisito.getNombre())
                .requisitoTipo(requisito.getRequisitoTipo())
                .requisitoTipoRel(tipo)
                .requisitoSubordinadoDe(requisito.getRequisitoSubordinadoDe())
                .descripcion(requisito.getDescripcion())
                .regla(requisito.getRegla())
                .cacheable(requisito.getCacheable())
                .requisitoIngreso(requisito.getRequisitoIngreso())
                .activo(requisito.getActivo())
                .tipoDocumentoDigital(requisito.getTipoDocumentoDigital())
                .requisitoEgreso(requisito.getRequisitoEgreso())
                .aplicaABecas(requisito.getAplicaABecas())
                .build());
        return domain;
    }
}
