import { Component, signal, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { form, FormField, submit, required, email } from '@angular/forms/signals';
import { Router, RouterModule } from '@angular/router';
import { MesaService, MesaResponse } from '../../../core/services/mesa.service';
import { ReservaService } from '../../../core/services/reserva.service';
import { ZonaEnum } from '../../../core/models/reserva.model';

@Component({
  selector: 'app-reserva-cliente',
  standalone: true,
  imports: [CommonModule, FormField, RouterModule],
  templateUrl: './reserva.html'
})
export class ReservaClienteComponent {
  private mesaService = inject(MesaService);
  private reservaService = inject(ReservaService);
  private router = inject(Router);

  zonas = [
    {
      id: 'COMEDOR_NONNA' as ZonaEnum,
      nombre: "Comedor de la Nonna",
      subtitulo: "Zona Historica - Premium",
      descripcion: "6 mesas de madera noble. Rodeado de decoracion de epoca y recuerdos familiares. Requiere confirmacion manual del personal para evitar sobre-reservas.",
      capacidad: "Capacidad intima (6 mesas)"
    },
    {
      id: 'SALON_PRINCIPAL' as ZonaEnum,
      nombre: "Salon Principal",
      subtitulo: "Zona de Arte - Dinamica",
      descripcion: "12 mesas rodeadas de las majestuosas obras del pintor Santos Guerra. Reservas 100% automatizadas e instantaneas.",
      capacidad: "Capacidad media (12 mesas)"
    },
    {
      id: 'TERRAZA_EMPORIO' as ZonaEnum,
      nombre: "Terraza y Emporio",
      subtitulo: "Zona Casual - Take Away",
      descripcion: "8 mesas en el exterior conectadas directamente con el Emporio gastronómico de pastas frescas artesanales fabricadas en casa.",
      capacidad: "Capacidad exterior (8 mesas)"
    }
  ];

  zonaSeleccionada = signal<ZonaEnum>('SALON_PRINCIPAL');
  fechaSeleccionada = signal<string>(this.getTodayDateString());
  horaSeleccionada = signal<string>('20:30');
  
  mesas = signal<MesaResponse[]>([]);
  mesasOcupadasIds = signal<number[]>([]);
  mesaSeleccionadaId = signal<number | null>(null);

  esDiaDelGnocchi = computed(() => {
    const fecha = this.fechaSeleccionada();
    if (!fecha) return false;
    const dia = new Date(fecha + 'T00:00:00').getDate();
    return dia === 29;
  });

  model = signal({
    clienteNombre: '',
    clienteTelefono: '',
    clienteEmail: '',
    unirseClub: false,
    preseleccionaGnocchi: false
  });

  bookingForm = form(this.model, (s) => {
    required(s.clienteNombre, { message: 'El nombre es obligatorio' });
    required(s.clienteTelefono, { message: 'El telefono es obligatorio' });
    required(s.clienteEmail, { message: 'El email es obligatorio' });
    email(s.clienteEmail, { message: 'Formato de email no valido' });
  });

  constructor() {
    this.cargarMesasYEstado();
  }

  getTodayDateString(): string {
    const today = new Date();
    const yyyy = today.getFullYear();
    const mm = String(today.getMonth() + 1).padStart(2, '0');
    const dd = String(today.getDate()).padStart(2, '0');
    return `${yyyy}-${mm}-${dd}`;
  }

  cargarMesasYEstado() {
    this.mesaSeleccionadaId.set(null);
    this.mesaService.getMesas(this.zonaSeleccionada()).subscribe({
      next: (mesasData) => {
        this.mesas.set(mesasData);
        this.cargarMesasOcupadas();
      }
    });
  }

  cargarMesasOcupadas() {
    const fechaFiltro = this.fechaSeleccionada();
    if (!fechaFiltro) return;

    this.reservaService.getReservas(fechaFiltro).subscribe({
      next: (reservas) => {
        const checkHora = this.horaSeleccionada();
        const dateNew = new Date(`${fechaFiltro}T${checkHora}:00`);

        const ocupadas: number[] = [];
        reservas.forEach((r) => {
          if (r.estado !== 'CANCELADA') {
            const dateExisting = new Date(r.fechaHora);
            const diffMs = Math.abs(dateNew.getTime() - dateExisting.getTime());
            const diffHours = diffMs / (1000 * 60 * 60);

            if (diffHours < 2) {
              ocupadas.push(r.mesaId);
            }
          }
        });
        this.mesasOcupadasIds.set(ocupadas);
      }
    });
  }

  seleccionarZona(zonaId: ZonaEnum) {
    this.zonaSeleccionada.set(zonaId);
    this.cargarMesasYEstado();
  }

  onFechaHoraCambia() {
    this.cargarMesasYEstado();
  }

  seleccionarMesa(mesaId: number) {
    if (this.mesasOcupadasIds().includes(mesaId)) return;
    this.mesaSeleccionadaId.set(mesaId);
  }

  onSubmit() {
    if (this.mesaSeleccionadaId() === null) {
      alert('Por favor, selecciona una mesa disponible en el mapa de mesas para continuar.');
      return;
    }

    submit(this.bookingForm, async () => {
      const formVal = this.model();
      const fechaHoraIso = `${this.fechaSeleccionada()}T${this.horaSeleccionada()}:00`;

      const request = {
        clienteNombre: formVal.clienteNombre,
        clienteTelefono: formVal.clienteTelefono,
        clienteEmail: formVal.clienteEmail,
        fechaHora: fechaHoraIso,
        mesaId: this.mesaSeleccionadaId()!,
        unirseClub: formVal.unirseClub,
        preseleccionaGnocchi: this.esDiaDelGnocchi() ? formVal.preseleccionaGnocchi : false
      };

      this.reservaService.crearReserva(request).subscribe({
        next: (res) => {
          const msg = res.estado === 'PENDIENTE' 
            ? '¡Reserva Registrada! Al estar en el Comedor de la Nonna se encuentra PENDIENTE de confirmacion por el recepcionista. Te enviaremos un email en breve.'
            : '¡Reserva Confirmada! Te esperamos para disfrutar de "L\'arte di mangiare bene".';
          alert(msg);
          this.model.set({
            clienteNombre: '',
            clienteTelefono: '',
            clienteEmail: '',
            unirseClub: false,
            preseleccionaGnocchi: false
          });
          this.mesaSeleccionadaId.set(null);
          this.cargarMesasYEstado();
        },
        error: (err) => {
          const msg = err.error?.message || 'Error al procesar la reserva';
          alert(msg);
        }
      });
    });
  }
}
