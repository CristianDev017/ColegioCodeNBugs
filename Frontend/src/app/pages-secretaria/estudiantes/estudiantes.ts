import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Estudiantes } from '../../services/estudiantes';
import { Estudiante, PeticionEstudiante } from '../../models/estudiante';

@Component({
  selector: 'app-estudiantes',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './estudiantes.html'
})
export class EstudiantesPagina implements OnInit {

  estudiantes: Estudiante[] = [];
  pagina = 1;
  tamano = 10;
  total = 0;
  buscar = '';

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  hoy = new Date().toISOString().substring(0, 10);

  idEditar = 0;
  carnet = '';

  nombres = '';
  apellidos = '';
  dpi = '';
  fechaNacimiento = '';
  genero = '';
  direccion = '';

  correo = '';

  alergias = '';
  condiciones = '';
  contactoEmergencia = '';
  telefonoEmergencia = '';

  encargadoNombres = '';
  encargadoApellidos = '';
  encargadoDpi = '';
  encargadoTelefono = '';
  encargadoCorreo = '';
  encargadoDireccion = '';
  encargadoParentesco = '';

  mensaje = '';
  error = '';
  cargando = false;
  guardando = false;

  constructor(
    private estudiantesService: Estudiantes,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.listar();
  }

  listar() {
    this.cargando = true;
    this.detector.detectChanges();

    this.estudiantesService.listar(this.buscar.trim(), this.pagina, this.tamano).subscribe({
      next: (respuesta) => {
        this.estudiantes = respuesta.datos;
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
        this.error = e.error?.mensaje || 'No se pudieron cargar los estudiantes';
        this.cargando = false;
        this.detector.detectChanges();
      }
    });
  }

  buscarEstudiantes() {
    this.pagina = 1;
    this.listar();
  }

  limpiarBusqueda() {
    this.buscar = '';
    this.buscarEstudiantes();
  }

  cambiarPagina(nuevaPagina: number) {
    if (this.cargando || nuevaPagina < 1 || nuevaPagina > this.totalPaginas ||
        nuevaPagina === this.pagina) {
      return;
    }
    this.pagina = nuevaPagina;
    this.listar();
  }

  soloDigitos(evento: KeyboardEvent) {
    if (evento.key.length === 1 && !/\d/.test(evento.key)) {
      evento.preventDefault();
    }
  }

  guardar() {
    if (this.guardando) {
      return;
    }

    this.mensaje = '';
    this.error = '';

    if (!this.nombres.trim() ||
        !this.apellidos.trim() ||
        !this.fechaNacimiento ||
        !this.genero ||
        !this.contactoEmergencia.trim() ||
        !this.telefonoEmergencia.trim()) {

      this.error = 'Completa los datos obligatorios del estudiante';
      this.detector.detectChanges();
      return;
    }

    if (this.dpi.trim() && !/^\d{13}$/.test(this.dpi.trim())) {
      this.error = 'El DPI debe tener exactamente 13 dígitos';
      this.detector.detectChanges();
      return;
    }

    if (this.fechaNacimiento > this.hoy) {
      this.error = 'La fecha de nacimiento no puede ser futura';
      this.detector.detectChanges();
      return;
    }

    if (this.idEditar === 0) {
      if (!this.correo.trim() || !this.correo.includes('@')) {
        this.error = 'Ingresa un correo válido para la cuenta del estudiante';
        this.detector.detectChanges();
        return;
      }

      if (!this.encargadoNombres.trim() ||
          !this.encargadoApellidos.trim() ||
          !this.encargadoTelefono.trim() ||
          !this.encargadoParentesco.trim()) {

        this.error = 'Completa los datos obligatorios del encargado';
        this.detector.detectChanges();
        return;
      }

      if (!/^\d{13}$/.test(this.encargadoDpi.trim())) {
        this.error = 'El DPI del encargado debe tener exactamente 13 dígitos';
        this.detector.detectChanges();
        return;
      }

      if (this.encargadoCorreo.trim() && !this.encargadoCorreo.includes('@')) {
        this.error = 'El correo del encargado no es válido';
        this.detector.detectChanges();
        return;
      }
    }

    const datos: PeticionEstudiante = {
      nombres: this.nombres.trim(),
      apellidos: this.apellidos.trim(),
      dpi: this.dpi.trim(),
      fechaNacimiento: this.fechaNacimiento,
      genero: this.genero,
      direccion: this.direccion.trim(),
      alergias: this.alergias.trim(),
      condiciones: this.condiciones.trim(),
      contactoEmergencia: this.contactoEmergencia.trim(),
      telefonoEmergencia: this.telefonoEmergencia.trim()
    };

    this.guardando = true;
    this.detector.detectChanges();

    if (this.idEditar === 0) {
      datos.correo = this.correo.trim();
      datos.encargado = {
        nombres: this.encargadoNombres.trim(),
        apellidos: this.encargadoApellidos.trim(),
        dpi: this.encargadoDpi.trim(),
        telefono: this.encargadoTelefono.trim(),
        correo: this.encargadoCorreo.trim(),
        direccion: this.encargadoDireccion.trim(),
        parentesco: this.encargadoParentesco.trim()
      };

      this.estudiantesService.crear(datos).subscribe({
        next: (respuesta) => {
          this.guardando = false;
          this.limpiar();
          this.mensaje = 'Estudiante registrado. Carné: ' + respuesta.carnet +
            ' (es su usuario y su contraseña inicial)';
          this.detector.detectChanges();
          this.listar();
        },
        error: (e) => {
          this.guardando = false;
          this.error = e.error?.mensaje || 'No se pudo registrar el estudiante';
          this.detector.detectChanges();
        }
      });
    } else {
      this.estudiantesService.editar(this.idEditar, datos).subscribe({
        next: () => {
          this.guardando = false;
          this.limpiar();
          this.mensaje = 'Estudiante actualizado correctamente';
          this.detector.detectChanges();
          this.listar();
        },
        error: (e) => {
          this.guardando = false;
          this.error = e.error?.mensaje || 'No se pudo actualizar el estudiante';
          this.detector.detectChanges();
        }
      });
    }
  }

  seleccionar(estudiante: Estudiante) {
    if (this.guardando) {
      return;
    }

    this.mensaje = '';
    this.error = '';
    this.guardando = true;
    this.detector.detectChanges();

    this.estudiantesService.buscarPorId(estudiante.idEstudiante).subscribe({
      next: (respuesta) => {
        const datos = respuesta.estudiante;
        const ficha = respuesta.ficha;

        this.idEditar = datos.idEstudiante;
        this.carnet = datos.carnet;

        this.nombres = datos.nombres;
        this.apellidos = datos.apellidos;
        this.dpi = datos.dpi || '';
        this.fechaNacimiento = datos.fechaNacimiento;
        this.genero = datos.genero;
        this.direccion = datos.direccion || '';

        this.alergias = ficha?.alergias || '';
        this.condiciones = ficha?.condiciones || '';
        this.contactoEmergencia = ficha?.contactoEmergencia || '';
        this.telefonoEmergencia = ficha?.telefonoEmergencia || '';

        this.guardando = false;
        this.detector.detectChanges();

        window.scrollTo({ top: 0, behavior: 'smooth' });
      },
      error: (e) => {
        this.guardando = false;
        this.error = e.error?.mensaje || 'No se pudo cargar el estudiante';
        this.detector.detectChanges();
      }
    });
  }

  cambiarEstado(estudiante: Estudiante, nuevoEstado: string) {
    if (this.guardando) {
      return;
    }

    const accion = nuevoEstado === 'ACTIVO'
      ? 'activar'
      : nuevoEstado === 'INACTIVO'
        ? 'desactivar'
        : 'marcar como graduado a';

    if (!confirm(
      '¿Quieres ' + accion + ' a ' +
      estudiante.nombres + ' ' + estudiante.apellidos + '?'
    )) {
      return;
    }

    this.mensaje = '';
    this.error = '';
    this.guardando = true;
    this.detector.detectChanges();

    this.estudiantesService.cambiarEstado(
      estudiante.idEstudiante, nuevoEstado
    ).subscribe({
      next: () => {
        this.guardando = false;
        this.mensaje = 'Estado actualizado correctamente';
        this.detector.detectChanges();
        this.listar();
      },
      error: (e) => {
        this.guardando = false;
        this.error = e.error?.mensaje || 'No se pudo cambiar el estado';
        this.detector.detectChanges();
      }
    });
  }

  limpiar() {
    this.idEditar = 0;
    this.carnet = '';

    this.nombres = '';
    this.apellidos = '';
    this.dpi = '';
    this.fechaNacimiento = '';
    this.genero = '';
    this.direccion = '';

    this.correo = '';

    this.alergias = '';
    this.condiciones = '';
    this.contactoEmergencia = '';
    this.telefonoEmergencia = '';

    this.encargadoNombres = '';
    this.encargadoApellidos = '';
    this.encargadoDpi = '';
    this.encargadoTelefono = '';
    this.encargadoCorreo = '';
    this.encargadoDireccion = '';
    this.encargadoParentesco = '';

    this.detector.detectChanges();
  }
}