import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface CosteoRequest {
  nombreReceta: string;
  ingredienteCosto: number;
}

export interface CosteoResponse {
  nombreReceta: string;
  ingredienteCosto: number;
  precioVentaSugerido: number;
  margenBruto: number;
  foodCostPercentage: number;
}

@Injectable({
  providedIn: 'root'
})
export class CosteoService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/costeo/simular';

  public simularPrecio(request: CosteoRequest): Observable<CosteoResponse> {
    return this.http.post<CosteoResponse>(this.apiUrl, request);
  }
}
