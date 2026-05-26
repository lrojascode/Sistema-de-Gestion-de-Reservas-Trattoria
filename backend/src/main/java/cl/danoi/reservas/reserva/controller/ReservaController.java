package cl.danoi.reservas.reserva.controller;

import cl.danoi.reservas.reserva.domain.EstadoReservaEnum;
import cl.danoi.reservas.reserva.dto.ReservaRequestDTO;
import cl.danoi.reservas.reserva.dto.ReservaResponseDTO;
import cl.danoi.reservas.reserva.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
@Tag(name = "Reservas", description = "Endpoints para la creacion y gestion de las reservas del restobar")
public class ReservaController {

    private final ReservaService reservaService;

    @PostMapping
    @Operation(summary = "Crear reserva", description = "Permite registrar una nueva reserva para un cliente. Realiza validaciones automaticas de disponibilidad, CRM y regla del Dia del Gnocchi.")
    public ResponseEntity<ReservaResponseDTO> crearReserva(@Valid @RequestBody ReservaRequestDTO request) {
        return ResponseEntity.ok(reservaService.crearReserva(request));
    }

    @GetMapping
    @Operation(summary = "Listar reservas por fecha", description = "Obtiene la lista completa de reservas asociadas a una fecha determinada (Por defecto usa el dia actual. Solo accesible para RECEPCIONISTA o ADMIN).")
    public ResponseEntity<List<ReservaResponseDTO>> getReservas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        LocalDate fechaFiltro = (fecha != null) ? fecha : LocalDate.now();
        return ResponseEntity.ok(reservaService.getReservasPorFecha(fechaFiltro));
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado de reserva", description = "Permite cambiar el estado de una reserva (CONFIRMADA, ASISTIDA, CANCELADA). Solo accesible para RECEPCIONISTA o ADMIN.")
    public ResponseEntity<ReservaResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        String estadoStr = request.get("estado");
        if (estadoStr == null) {
            throw new IllegalArgumentException("El campo 'estado' es obligatorio.");
        }
        EstadoReservaEnum estado = EstadoReservaEnum.valueOf(estadoStr.toUpperCase());
        return ResponseEntity.ok(reservaService.cambiarEstado(id, estado));
    }
}
