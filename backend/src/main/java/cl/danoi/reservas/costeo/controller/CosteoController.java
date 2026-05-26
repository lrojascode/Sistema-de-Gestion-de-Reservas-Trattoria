package cl.danoi.reservas.costeo.controller;

import cl.danoi.reservas.costeo.dto.CosteoSimulacionDTO;
import cl.danoi.reservas.costeo.service.CosteoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/costeo")
@RequiredArgsConstructor
@Tag(name = "Costeo Culinario", description = "Endpoints para la simulacion financiera de recetas segun margen objetivo")
public class CosteoController {

    private final CosteoService costeoService;

    @PostMapping("/simular")
    @Operation(summary = "Simular precio de venta", description = "Calcula el precio de venta sugerido para una receta ingresando unicamente el costo primo de ingredientes, aplicando el factor de margen del 70% de Da Noi.")
    public ResponseEntity<CosteoSimulacionDTO> simularReceta(@Valid @RequestBody CosteoSimulacionDTO request) {
        return ResponseEntity.ok(costeoService.simularPrecioVenta(request));
    }
}
