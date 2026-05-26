import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ZonaEnum } from '../models/reserva.model';

export interface MesaResponse {
  id: number;
  numeroMesa: number;
  capacidad: number;
  zona: ZonaEnum;
  zonaDescripcion: string;
  activa: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class MesaService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/mesas';

  public getMesas(zona?: ZonaEnum): Observable<MesaResponse[]> {
    const url = zona ? `${this.apiUrl}?zona=${zona}` : this.apiUrl;
    return this.http.get<MesaResponse[]>(url);
  }
}
