package cl.danoi.reservas.mesa.repository;

import cl.danoi.reservas.mesa.domain.Mesa;
import cl.danoi.reservas.mesa.domain.ZonaEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MesaRepository extends JpaRepository<Mesa, Long> {
    List<Mesa> findByZonaNombreAndActivaTrue(ZonaEnum zonaNombre);
    List<Mesa> findByActivaTrue();
    Optional<Mesa> findByNumeroMesa(Integer numeroMesa);
}
