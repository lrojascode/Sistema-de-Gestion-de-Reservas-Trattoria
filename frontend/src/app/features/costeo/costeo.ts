import { Component, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { form, FormField, submit, required, min } from '@angular/forms/signals';
import { RouterModule } from '@angular/router';
import { CosteoService, CosteoResponse } from '../../core/services/costeo.service';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-costeo',
  standalone: true,
  imports: [CommonModule, FormField, RouterModule],
  templateUrl: './costeo.html'
})
export class CosteoComponent {
  private costeoService = inject(CosteoService);
  public authService = inject(AuthService);

  resultadoSimulacion = signal<CosteoResponse | null>(null);
  
  // Historial de recetas simuladas en memoria para el chef
  historialRecetas = signal<CosteoResponse[]>([]);

  model = signal({
    nombreReceta: '',
    ingredienteCosto: 0
  });

  costeoForm = form(this.model, (s) => {
    required(s.nombreReceta, { message: 'El nombre de la receta es obligatorio' });
    required(s.ingredienteCosto, { message: 'El costo primo es obligatorio' });
    min(s.ingredienteCosto, 1, { message: 'El costo debe ser mayor a 0' });
  });

  onSubmit() {
    this.resultadoSimulacion.set(null);

    submit(this.costeoForm, async () => {
      const { nombreReceta, ingredienteCosto } = this.model();
      
      this.costeoService.simularPrecio({ nombreReceta, ingredienteCosto }).subscribe({
        next: (res) => {
          this.resultadoSimulacion.set(res);
        },
        error: (err) => {
          const msg = err.error?.message || 'Error al calcular la simulación';
          alert(msg);
        }
      });
    });
  }

  guardarEnHistorial() {
    const simulacion = this.resultadoSimulacion();
    if (simulacion) {
      this.historialRecetas.update((prev) => [simulacion, ...prev]);
      
      // Limpiar formulario
      this.model.set({
        nombreReceta: '',
        ingredienteCosto: 0
      });
      this.resultadoSimulacion.set(null);
    }
  }

  limpiarHistorial() {
    this.historialRecetas.set([]);
  }
}
