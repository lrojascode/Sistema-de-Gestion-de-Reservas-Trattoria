import { Component, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { form, FormField, submit, required, email } from '@angular/forms/signals';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormField, RouterModule],
  templateUrl: './login.html'
})
export class LoginComponent {
  private authService = inject(AuthService);
  private router = inject(Router);

  errorMsg = signal<string | null>(null);

  model = signal({
    email: '',
    password: ''
  });

  loginForm = form(this.model, (s) => {
    required(s.email, { message: 'El email es obligatorio' });
    email(s.email, { message: 'Formato de email no valido' });
    required(s.password, { message: 'La contrasena es obligatoria' });
  });

  onSubmit() {
    this.errorMsg.set(null);

    submit(this.loginForm, async () => {
      const { email, password } = this.model();
      this.authService.login(email, password).subscribe({
        next: () => {
          this.router.navigate(['/dashboard']);
        },
        error: (err) => {
          const msg = err.error?.message || 'Credenciales incorrectas o error de conexión.';
          this.errorMsg.set(msg);
        }
      });
    });
  }
}
