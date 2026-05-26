import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ReservaRequest, ReservaResponse, EstadoReservaEnum } from '../models/reserva.model';

@Injectable({
  providedIn: 'root'
})
export class ReservaService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/reservas';

  public crearReserva(reserva: ReservaRequest): Observable<ReservaResponse> {
    return this.http.post<ReservaResponse>(this.apiUrl, reserva);
  }

  public getReservas(fecha?: string): Observable<ReservaResponse[]> {
    const url = fecha ? `${this.apiUrl}?fecha=${fecha}` : this.apiUrl;
    return this.http.get<ReservaResponse[]>(url);
  }

  public cambiarEstado(id: number, estado: EstadoReservaEnum): Observable<ReservaResponse> {
    return this.http.put<ReservaResponse>(`${this.apiUrl}/${id}/estado`, { estado });
  }
}
