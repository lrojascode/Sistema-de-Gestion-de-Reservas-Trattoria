import { Routes } from '@angular/router';
import { ReservaClienteComponent } from './features/cliente/reserva/reserva';
import { LoginComponent } from './features/auth/login/login';
import { DashboardComponent } from './features/dashboard/dashboard';
import { CosteoComponent } from './features/costeo/costeo';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: '', component: ReservaClienteComponent },
  { path: 'login', component: LoginComponent },
  { path: 'dashboard', component: DashboardComponent, canActivate: [authGuard] },
  { path: 'costeo', component: CosteoComponent, canActivate: [authGuard] },
  { path: '**', redirectTo: '' }
];

