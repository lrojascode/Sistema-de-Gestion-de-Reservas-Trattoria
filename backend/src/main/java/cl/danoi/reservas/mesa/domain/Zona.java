package cl.danoi.reservas.mesa.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "zonas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Zona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 50)
    private ZonaEnum nombre;

    @Column(length = 255)
    private String descripcion;

    @Column(name = "capacidad_total", nullable = false)
    private Integer capacidadTotal;
}
