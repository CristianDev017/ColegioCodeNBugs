import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-panel-reportes',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './reportes.html'
})
export class PanelReportes {

  rol = sessionStorage.getItem('rol') || '';

  get inicio(): string {
    if (this.rol === 'SUPER_ADMIN') {
      return '/superadmin';
    }
    if (this.rol === 'ADMIN') {
      return '/admin';
    }
    if (this.rol === 'SECRETARIA') {
      return '/secretaria';
    }
    if (this.rol === 'BIBLIOTECARIO') {
      return '/bibliotecario';
    }
    return '/login';
  }

  get verSolventes(): boolean {
    return ['SECRETARIA', 'ADMIN', 'SUPER_ADMIN'].includes(this.rol);
  }

  get verHistorialPagos(): boolean {
    return ['ADMIN', 'SUPER_ADMIN'].includes(this.rol);
  }

  get verIngresos(): boolean {
    return this.rol === 'SUPER_ADMIN';
  }

  get verRendimiento(): boolean {
    return ['ADMIN', 'SUPER_ADMIN'].includes(this.rol);
  }

  get verMora(): boolean {
    return ['BIBLIOTECARIO', 'ADMIN', 'SUPER_ADMIN'].includes(this.rol);
  }
}
