export interface User {
  id: number;
  nombre: string;
  email: string;
  rol: 'ADMIN' | 'RECEPCIONISTA';
  token?: string;
}

export interface LoginResponse {
  token: string;
  type: string;
  id: number;
  nombre: string;
  email: string;
  rol: 'ADMIN' | 'RECEPCIONISTA';
}
