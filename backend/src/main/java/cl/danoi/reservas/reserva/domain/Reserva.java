package cl.danoi.reservas.reserva.domain;

import cl.danoi.reservas.mesa.domain.Mesa;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cliente_nombre", nullable = false)
    private String clienteNombre;

    @Column(name = "cliente_telefono", nullable = false)
    private String clienteTelefono;

    @Column(name = "cliente_email")
    private String clienteEmail;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "mesa_id", nullable = false)
    private Mesa mesa;

    @Column(name = "unirse_club", nullable = false)
    @Builder.Default
    private Boolean unirseClub = false;

    @Column(name = "preselecciona_gnocchi", nullable = false)
    @Builder.Default
    private Boolean preseleccionaGnocchi = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoReservaEnum estado;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    @PrePersist
    protected void onCreate() {
        creadoEn = LocalDateTime.now();
    }
}
