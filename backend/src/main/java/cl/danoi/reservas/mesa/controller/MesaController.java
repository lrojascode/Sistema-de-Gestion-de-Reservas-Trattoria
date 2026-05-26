package cl.danoi.reservas.mesa.controller;

import cl.danoi.reservas.mesa.domain.ZonaEnum;
import cl.danoi.reservas.mesa.dto.MesaRequestDTO;
import cl.danoi.reservas.mesa.dto.MesaResponseDTO;
import cl.danoi.reservas.mesa.service.MesaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/mesas")
@RequiredArgsConstructor
@Tag(name = "Mesas y Zonas", description = "Endpoints para la gestion del mapa de mesas del local")
public class MesaController {

    private final MesaService mesaService;

    @GetMapping
    @Operation(summary = "Listar mesas", description = "Obtiene la lista completa de mesas del restaurante, opcionalmente filtrada por zona.")
    public ResponseEntity<List<MesaResponseDTO>> getMesas(@RequestParam(required = false) ZonaEnum zona) {
        if (zona != null) {
            return ResponseEntity.ok(mesaService.getMesasByZona(zona));
        }
        return ResponseEntity.ok(mesaService.getAllMesas());
    }

    @PostMapping
    @Operation(summary = "Crear nueva mesa", description = "Registra una nueva mesa fisica en una de las tres zonas del restobar (Solo accesible por ADMIN).")
    public ResponseEntity<MesaResponseDTO> createMesa(@Valid @RequestBody MesaRequestDTO request) {
        return ResponseEntity.ok(mesaService.createMesa(request));
    }
}
