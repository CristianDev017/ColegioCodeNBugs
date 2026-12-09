
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Usuarios } from '../../services/usuarios';
import {
  Usuario,
  RolUsuario,
  PeticionEditarUsuario
} from '../../models/usuarios';

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './usuarios.html'
})
export class UsuariosPagina implements OnInit {

  usuarios: Usuario[] = [];

  pagina = 1;
  tamano = 10;
  total = 0;
  cargando = false;

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  username = '';
  correo = '';
  password = '';
  idRol = 0;
  idEditar = 0;

  mensaje = '';
  error = '';
  guardando = false;

  roles: RolUsuario[] = [];

  constructor(
    private usuariosService: Usuarios,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.listarRoles();
    this.listar();
  }

  listarRoles() {
    this.usuariosService.listarRoles().subscribe({
      next: (roles) => {
        this.roles = roles.filter(
          (rol) => rol.nombre === 'SUPER_ADMIN' || rol.nombre === 'ADMIN'
        );
        this.detector.detectChanges();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudieron cargar los roles';
        this.detector.detectChanges();
      }
    });
  }

  listar() {
    this.cargando = true;
    this.detector.detectChanges();

    this.usuariosService.listar(this.pagina, this.tamano).subscribe({
      next: (respuesta) => {
        this.usuarios = respuesta.datos;
        this.total = respuesta.total;
        this.cargando = false;

        if (this.pagina > this.totalPaginas) {
          this.pagina = this.totalPaginas;
          this.listar();
          return;
        }

        this.detector.detectChanges();
      },
      error: (e) => {
        this.cargando = false;
        this.error = e.error?.mensaje || 'No se pudieron cargar los usuarios';
        this.detector.detectChanges();
      }
    });
  }

  cambiarPagina(nuevaPagina: number) {
    if (this.cargando ||
        nuevaPagina < 1 ||
        nuevaPagina > this.totalPaginas ||
        nuevaPagina === this.pagina) {
      return;
    }

    this.pagina = nuevaPagina;
    this.listar();
  }

  guardar() {
    if (this.guardando) {
      return;
    }

    this.mensaje = '';
    this.error = '';

    const username = this.username.trim();
    const correo = this.correo.trim();

    if (!username || !correo || this.idRol === 0) {
      this.error = 'Completa los campos obligatorios';
      this.detector.detectChanges();
      return;
    }

    if (!this.correoValido(correo)) {
      this.error = 'Ingresa un correo electrónico válido';
      this.detector.detectChanges();
      return;
    }

    if (this.idEditar === 0 && !this.password.trim()) {
      this.error = 'La contraseña es obligatoria';
      this.detector.detectChanges();
      return;
    }

    this.guardando = true;
    this.detector.detectChanges();

    if (this.idEditar === 0) {
      const datos = {
        username: username,
        correo: correo,
        password: this.password,
        idRol: this.idRol
      };

      this.usuariosService.crear(datos).subscribe({
        next: () => {
          this.limpiar();
          this.mensaje = 'Usuario creado correctamente';
          this.guardando = false;
          this.detector.detectChanges();
          this.listar();
        },
        error: (e) => {
          this.error = e.error?.mensaje || 'No se pudo crear el usuario';
          this.guardando = false;
          this.detector.detectChanges();
        }
      });
    } else {
      const datos: PeticionEditarUsuario = {
        username: username,
        correo: correo,
        idRol: this.idRol
      };

      if (this.password.trim()) {
        datos.password = this.password;
      }

      this.usuariosService.editar(this.idEditar, datos).subscribe({
        next: () => {
          this.limpiar();
          this.mensaje = 'Usuario actualizado correctamente';
          this.guardando = false;
          this.detector.detectChanges();
          this.listar();
        },
        error: (e) => {
          this.error = e.error?.mensaje || 'No se pudo actualizar el usuario';
          this.guardando = false;
          this.detector.detectChanges();
        }
      });
    }
  }

  private correoValido(correo: string): boolean {
    const arroba = correo.indexOf('@');
    const punto = correo.lastIndexOf('.');
    return correo.length <= 100 &&
      arroba > 0 &&
      punto > arroba + 1 &&
      punto < correo.length - 1 &&
      !correo.includes(' ');
  }

  seleccionar(usuario: Usuario) {
    this.idEditar = usuario.id;
    this.username = usuario.username;
    this.correo = usuario.correo;
    this.password = '';
    this.idRol = usuario.idRol;
    this.mensaje = '';
    this.error = '';

    this.detector.detectChanges();
  }

  cambiarEstado(usuario: Usuario) {
    if (this.guardando) {
      return;
    }

    const nuevoEstado = usuario.estado === 'ACTIVO' ? 'INACTIVO' : 'ACTIVO';
    const accion = nuevoEstado === 'ACTIVO' ? 'activar' : 'desactivar';

    if (!confirm('¿Quieres ' + accion + ' al usuario ' + usuario.username + '?')) {
      return;
    }

    this.mensaje = '';
    this.error = '';
    this.guardando = true;

    this.usuariosService.cambiarEstado(usuario.id, nuevoEstado).subscribe({
      next: () => {
        this.mensaje = 'Estado actualizado correctamente';
        this.guardando = false;
        this.detector.detectChanges();
        this.listar();
      },
      error: (e) => {
        this.error = e.error?.mensaje || 'No se pudo cambiar el estado';
        this.guardando = false;
        this.detector.detectChanges();
      }
    });
  }

  limpiar() {
    this.idEditar = 0;
    this.username = '';
    this.correo = '';
    this.password = '';
    this.idRol = 0;
    this.detector.detectChanges();
  }
}
