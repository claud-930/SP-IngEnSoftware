import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {
  private authService = inject(AuthService);
  private router = inject(Router);

  isRegisterMode = signal<boolean>(false);
  loading = signal<boolean>(false);
  errorMessage = signal<string>('');

  name = '';
  email = '';
  password = '';
  confirmPassword = '';

  showSsoModal = signal<boolean>(false);
  ssoProvider = signal<'GOOGLE' | 'ICLOUD' | null>(null);
  ssoEmail = '';
  ssoName = '';
  ssoLoading = signal<boolean>(false);

  toggleMode() {
    this.isRegisterMode.update(val => !val);
    this.errorMessage.set('');
    this.clearForm();
  }

  clearForm() {
    this.name = '';
    this.email = '';
    this.password = '';
    this.confirmPassword = '';
  }

  onSubmit() {
    if (this.isRegisterMode()) {
      this.handleRegister();
    } else {
      this.handleLogin();
    }
  }

  private handleLogin() {
    if (!this.email || !this.password) {
      this.errorMessage.set('Por favor, completa todos los campos.');
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');

    this.authService.login(this.email, this.password).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/diagram']);
      },
      error: (err) => {
        this.loading.set(false);
        this.errorMessage.set(err.error?.message || 'Error de conexión con el servidor.');
      }
    });
  }

  private handleRegister() {
    if (!this.name || !this.email || !this.password || !this.confirmPassword) {
      this.errorMessage.set('Por favor, completa todos los campos.');
      return;
    }

    if (this.password !== this.confirmPassword) {
      this.errorMessage.set('Las contraseñas no coinciden.');
      return;
    }

    if (this.password.length < 6) {
      this.errorMessage.set('La contraseña debe tener al menos 6 caracteres.');
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');

    this.authService.register(this.name, this.email, this.password).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/diagram']);
      },
      error: (err) => {
        this.loading.set(false);
        this.errorMessage.set(err.error?.message || 'Error de conexión con el servidor.');
      }
    });
  }

  openSsoPopup(provider: 'GOOGLE' | 'ICLOUD') {
    this.ssoProvider.set(provider);
    this.showSsoModal.set(true);
    this.ssoLoading.set(false);
    
    if (provider === 'GOOGLE') {
      this.ssoEmail = 'usuario.google@gmail.com';
      this.ssoName = 'Google User Test';
    } else {
      this.ssoEmail = 'usuario.icloud@icloud.com';
      this.ssoName = 'iCloud User Test';
    }
  }

  closeSsoPopup() {
    this.showSsoModal.set(false);
    this.ssoProvider.set(null);
  }

  confirmSsoLogin() {
    if (!this.ssoEmail || !this.ssoName) {
      alert('Por favor completa los campos para continuar con la simulación SSO.');
      return;
    }

    this.ssoLoading.set(true);
    const provider = this.ssoProvider()!;

    setTimeout(() => {
      this.authService.ssoLogin(this.ssoName, this.ssoEmail, provider).subscribe({
        next: () => {
          this.ssoLoading.set(false);
          this.closeSsoPopup();
          this.router.navigate(['/diagram']);
        },
        error: (err) => {
          this.ssoLoading.set(false);
          alert(err.error?.message || 'Error al iniciar sesión vía SSO.');
        }
      });
    }, 1000);
  }
}
