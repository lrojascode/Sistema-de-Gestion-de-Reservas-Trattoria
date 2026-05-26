export type ZonaEnum = 'COMEDOR_NONNA' | 'SALON_PRINCIPAL' | 'TERRAZA_EMPORIO';

export type EstadoReservaEnum = 'PENDIENTE' | 'CONFIRMADA' | 'CANCELADA' | 'ASISTIDA';

export interface ReservaRequest {
  clienteNombre: string;
  clienteTelefono: string;
  clienteEmail: string;
  fechaHora: string; // ISO 8601 string: YYYY-MM-DDTHH:mm:ss
  mesaId: number;
  unirseClub: boolean;
  preseleccionaGnocchi: boolean;
}

export interface ReservaResponse {
  id: number;
  clienteNombre: string;
  clienteTelefono: string;
  clienteEmail: string;
  fechaHora: string;
  mesaId: number;
  numeroMesa: number;
  capacidadMesa: number;
  zona: ZonaEnum;
  zonaDescripcion: string;
  unirseClub: boolean;
  preseleccionaGnocchi: boolean;
  estado: EstadoReservaEnum;
  creadoEn: string;
}
