package um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.entity.PeriodoGuaraniEntity;

import java.util.List;

@Repository
public interface JpaPeriodoGuaraniRepository extends JpaRepository<PeriodoGuaraniEntity, Integer> {
    List<PeriodoGuaraniEntity> findAllByPeriodoGenerico(Integer periodoGenerico);
}
