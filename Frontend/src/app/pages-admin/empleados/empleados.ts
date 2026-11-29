
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Empleados } from '../../services/empleados';
import { Empleado, PeticionEmpleado } from '../../models/empleado';

@Component({
  selector: 'app-empleados',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './empleados.html'
})
export class EmpleadosPagina implements OnInit {

  empleados: Empleado[] = [];
  pagina = 1;
  tamano = 10;
  total = 0;

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total / this.tamano));
  }

  puestos = [
    'Maestro',
    'Secretaría',
    'Biblioteca',
    'Limpieza',
    'Mantenimiento',
    'Administrativo'
  ];

  idEditar = 0;
  idUsuario: number | null = null;

  nombres = '';
  apellidos = '';
  dpi = '';
  fechaNacimiento = '';
  telefono = '';
  direccion = '';
  puesto = '';
  fechaContratacion = '';
  salario: number | null = null;

  username = '';
  correo = '';
  password = '';
  crearCuenta = true;

  mensaje = '';
  error = '';
  cargando = false;
  guardando = false;

  constructor(
    private empleadosService: Empleados,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.listar();
  }

  listar() {
    this.cargando = true;
    this.detector.detectChanges();

    this.empleadosService.listar(this.pagina, this.tamano).subscribe({
      next: (respuesta) => {
        this.empleados = respuesta.datos;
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
        this.error = e.error?.mensaje || 'No se pudieron cargar los empleados';
        this.cargando = false;
        this.detector.detectChanges();
      }
    });
  }

  cambiarPagina(nuevaPagina: number) {
    if (this.cargando || nuevaPagina < 1 || nuevaPagina > this.totalPaginas ||
        nuevaPagina === this.pagina) {
      return;
    }
    this.pagina = nuevaPagina;
    this.listar();
  }

  necesitaCuenta(): boolean {
    return this.idEditar === 0 &&
      (this.puesto !== 'Limpieza' || this.crearCuenta);
  }

  guardar() {
    if (this.guardando) {
      return;
    }

    this.mensaje = '';
    this.error = '';

    if (!this.nombres.trim() ||
        !this.apellidos.trim() ||
        !this.dpi.trim() ||
        !this.fechaNacimiento ||
        !this.puesto ||
        !this.fechaContratacion ||
        this.salario === null ||
        this.salario < 0) {

      this.error = 'Completa los datos obligatorios del empleado';
      this.detector.detectChanges();
      return;
    }

    if (!/^\d{13}$/.test(this.dpi.trim())) {
      this.error = 'El DPI debe tener exactamente 13 dígitos';
      this.detector.detectChanges();
      return;
    }

    if (this.necesitaCuenta()) {
      if (!this.username.trim() ||
          !this.correo.trim() ||
          !this.password.trim()) {

        this.error = 'Completa el usuario, correo y contraseña';
        this.detector.detectChanges();
        return;
      }
    }

    const datos: PeticionEmpleado = {
      idUsuario: this.idEditar === 0 ? null : this.idUsuario,
      nombres: this.nombres.trim(),
      apellidos: this.apellidos.trim(),
      dpi: this.dpi.trim(),
      fechaNacimiento: this.fechaNacimiento,
      telefono: this.telefono.trim(),
      direccion: this.direccion.trim(),
      puesto: this.puesto,
      fechaContratacion: this.fechaContratacion,
      salario: this.salario
    };

    if (this.necesitaCuenta()) {
      datos.username = this.username.trim();
      datos.correo = this.correo.trim();
      datos.password = this.password;
    }

    this.guardando = true;
    this.detector.detectChanges();

    if (this.idEditar === 0) {
      this.empleadosService.crear(datos).subscribe({
        next: () => {
          this.guardando = false;
          this.limpiar();
          this.mensaje = 'Empleado creado correctamente';
          this.detector.detectChanges();
          this.listar();
        },
        error: (e) => {
          this.guardando = false;
          this.error = e.error?.mensaje || 'No se pudo crear el empleado';
          this.detector.detectChanges();
        }
      });
    } else {
      this.empleadosService.editar(this.idEditar, datos).subscribe({
        next: () => {
          this.guardando = false;
          this.limpiar();
          this.mensaje = 'Empleado actualizado correctamente';
          this.detector.detectChanges();
          this.listar();
        },
        error: (e) => {
          this.guardando = false;
          this.error = e.error?.mensaje || 'No se pudo actualizar el empleado';
          this.detector.detectChanges();
        }
      });
    }
  }

  seleccionar(empleado: Empleado) {
    if (this.guardando) {
      return;
    }

    this.idEditar = empleado.idEmpleado;
    this.idUsuario = empleado.idUsuario;

    this.nombres = empleado.nombres;
    this.apellidos = empleado.apellidos;
    this.dpi = empleado.dpi;
    this.fechaNacimiento = empleado.fechaNacimiento;
    this.telefono = empleado.telefono || '';
    this.direccion = empleado.direccion || '';
    this.puesto = empleado.puesto;
    this.fechaContratacion = empleado.fechaContratacion;
    this.salario = empleado.salario;

    this.username = '';
    this.correo = '';
    this.password = '';

    this.mensaje = '';
    this.error = '';
    this.detector.detectChanges();

    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  cambiarEstado(empleado: Empleado) {
    if (this.guardando) {
      return;
    }

    const nuevoEstado = empleado.estado === 'ACTIVO'
      ? 'INACTIVO'
      : 'ACTIVO';

    const accion = nuevoEstado === 'ACTIVO'
      ? 'activar'
      : 'desactivar';

    if (!confirm(
      '¿Quieres ' + accion + ' a ' +
      empleado.nombres + ' ' + empleado.apellidos + '?'
    )) {
      return;
    }

    this.mensaje = '';
    this.error = '';
    this.guardando = true;
    this.detector.detectChanges();

    this.empleadosService.cambiarEstado(
      empleado.idEmpleado, nuevoEstado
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
    this.idUsuario = null;

    this.nombres = '';
    this.apellidos = '';
    this.dpi = '';
    this.fechaNacimiento = '';
    this.telefono = '';
    this.direccion = '';
    this.puesto = '';
    this.fechaContratacion = '';
    this.salario = null;

    this.username = '';
    this.correo = '';
    this.password = '';
    this.crearCuenta = true;

    this.detector.detectChanges();
  }
}
