package cl.danoi.reservas.mesa.repository;

import cl.danoi.reservas.mesa.domain.Zona;
import cl.danoi.reservas.mesa.domain.ZonaEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ZonaRepository extends JpaRepository<Zona, Long> {
    Optional<Zona> findByNombre(ZonaEnum nombre);
}
