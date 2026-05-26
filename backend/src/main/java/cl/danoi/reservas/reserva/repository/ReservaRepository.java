package cl.danoi.reservas.reserva.repository;

import cl.danoi.reservas.reserva.domain.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    @Query("SELECT r FROM Reserva r WHERE r.fechaHora BETWEEN :start AND :end AND r.estado <> 'CANCELADA'")
    List<Reserva> findActiveReservationsBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("SELECT r FROM Reserva r WHERE r.mesa.id = :mesaId AND r.estado <> 'CANCELADA' AND r.fechaHora > :startLimit AND r.fechaHora < :endLimit")
    List<Reserva> findConflictingReservations(
            @Param("mesaId") Long mesaId,
            @Param("startLimit") LocalDateTime startLimit,
            @Param("endLimit") LocalDateTime endLimit
    );

    @Query("SELECT r FROM Reserva r WHERE r.fechaHora BETWEEN :startOfDay AND :endOfDay ORDER BY r.fechaHora ASC")
    List<Reserva> findByFecha(
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
    );
}
