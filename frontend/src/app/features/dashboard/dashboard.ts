import { Component, signal, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { ReservaService } from '../../core/services/reserva.service';
import { MesaService, MesaResponse } from '../../core/services/mesa.service';
import { ReservaResponse, EstadoReservaEnum, ZonaEnum } from '../../core/models/reserva.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './dashboard.html'
})
export class DashboardComponent {
  public authService = inject(AuthService);
  private reservaService = inject(ReservaService);
  private mesaService = inject(MesaService);
  private router = inject(Router);

  fechaFiltro = signal<string>(this.getTodayDateString());

  reservas = signal<ReservaResponse[]>([]);
  mesas = signal<MesaResponse[]>([]);

  esDiaDelGnocchi = computed(() => {
    const dateStr = this.fechaFiltro();
    if (!dateStr) return false;
    return new Date(dateStr + 'T00:00:00').getDate() === 29;
  });

  totalReservas = computed(() => this.reservas().length);
  reservasConfirmadas = computed(() => this.reservas().filter(r => r.estado === 'CONFIRMADA' || r.estado === 'ASISTIDA').length);
  reservasPendientes = computed(() => this.reservas().filter(r => r.estado === 'PENDIENTE').length);
  fidelizadosClub = computed(() => this.reservas().filter(r => r.unirseClub).length);
  preseleccionadosGnocchi = computed(() => this.reservas().filter(r => r.preseleccionaGnocchi).length);

  constructor() {
    this.cargarDatos();
  }

  getTodayDateString(): string {
    const today = new Date();
    const yyyy = today.getFullYear();
    const mm = String(today.getMonth() + 1).padStart(2, '0');
    const dd = String(today.getDate()).padStart(2, '0');
    return `${yyyy}-${mm}-${dd}`;
  }

  cargarDatos() {
    this.reservaService.getReservas(this.fechaFiltro()).subscribe({
      next: (res) => {
        this.reservas.set(res);
      }
    });

    this.mesaService.getMesas().subscribe({
      next: (res) => {
        this.mesas.set(res);
      }
    });
  }

  onFechaCambia(nuevaFecha: string) {
    this.fechaFiltro.set(nuevaFecha);
    this.cargarDatos();
  }

  confirmarReserva(id: number) {
    this.reservaService.cambiarEstado(id, 'CONFIRMADA').subscribe({
      next: () => {
        this.cargarDatos();
      }
    });
  }

  marcarAsistencia(id: number) {
    this.reservaService.cambiarEstado(id, 'ASISTIDA').subscribe({
      next: () => {
        this.cargarDatos();
      }
    });
  }

  cancelarReserva(id: number) {
    if (confirm('¿Está seguro de que desea cancelar esta reserva?')) {
      this.reservaService.cambiarEstado(id, 'CANCELADA').subscribe({
        next: () => {
          this.cargarDatos();
        }
      });
    }
  }

  getMesaStatus(mesaId: number): 'FREE' | 'PENDING' | 'CONFIRMED' {
    const reservasMesa = this.reservas().filter(r => r.mesaId === mesaId && r.estado !== 'CANCELADA');
    if (reservasMesa.length === 0) return 'FREE';
    
    const tienePendiente = reservasMesa.some(r => r.estado === 'PENDIENTE');
    return tienePendiente ? 'PENDING' : 'CONFIRMED';
  }

  getMesaBookingDetails(mesaId: number): string {
    const reservasMesa = this.reservas().filter(r => r.mesaId === mesaId && r.estado !== 'CANCELADA');
    if (reservasMesa.length === 0) return 'Disponible';
    
    return reservasMesa.map(r => {
      const hora = new Date(r.fechaHora).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
      return `${hora} - ${r.clienteNombre} (${r.estado})`;
    }).join(' | ');
  }

  logout() {
    this.authService.logout();
  }
}
