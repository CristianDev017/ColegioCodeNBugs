
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Tarifas } from '../../services/tarifas';
import { Actividades } from '../../services/actividades';

import {
  Tarifa,
  PeticionTarifa,
  OpcionGradoTarifa
} from '../../models/tarifa';

import {
  ActividadExtra,
  PeticionActividadExtra
} from '../../models/actividad-extra';

@Component({
  selector: 'app-tarifas-actividades',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './tarifas-actividades.html'
})
export class TarifasActividadesPagina implements OnInit {

  tarifas: Tarifa[] = [];
  opciones: OpcionGradoTarifa[] = [];
  actividades: ActividadExtra[] = [];

  paginaTarifas = 1;
  tamanoTarifas = 10;
  totalTarifas = 0;

  paginaActividades = 1;
  tamanoActividades = 10;
  totalActividades = 0;

  get totalPaginasTarifas(): number {
    return Math.max(1, Math.ceil(this.totalTarifas / this.tamanoTarifas));
  }

  get totalPaginasActividades(): number {
    return Math.max(1, Math.ceil(this.totalActividades / this.tamanoActividades));
  }

  idTarifaEditar = 0;
  idCiclo = 0;
  idGrado = 0;
  montoInscripcion: number | null = null;
  montoMensualidad: number | null = null;
  diaVencimiento = 10;

  idActividadEditar = 0;
  nombreActividad = '';
  costoActividad: number | null = null;
  cupoActividad: number | null = null;

  mensajeTarifa = '';
  errorTarifa = '';
  mensajeActividad = '';
  errorActividad = '';

  cargandoTarifas = false;
  cargandoActividades = false;
  guardandoTarifa = false;
  guardandoActividad = false;

  constructor(
    private tarifasService: Tarifas,
    private actividadesService: Actividades,
    private detector: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.listarTarifas();
    this.cargarOpciones();
    this.listarActividades();
  }

  listarTarifas() {
    this.cargandoTarifas = true;
    this.detector.detectChanges();

    this.tarifasService.listar(
      this.paginaTarifas,
      this.tamanoTarifas
    ).subscribe({
      next: (respuesta) => {
        this.tarifas = respuesta.datos;
        this.totalTarifas = respuesta.total;
        this.cargandoTarifas = false;

        if (this.paginaTarifas > this.totalPaginasTarifas) {
          this.paginaTarifas = this.totalPaginasTarifas;
          this.listarTarifas();
          return;
        }

        this.detector.detectChanges();
      },
      error: (e) => {
        this.cargandoTarifas = false;
        this.errorTarifa = e.error?.mensaje ||
          'No se pudieron cargar las tarifas';
        this.detector.detectChanges();
      }
    });
  }

  cambiarPaginaTarifas(nuevaPagina: number) {
    if (this.cargandoTarifas ||
        nuevaPagina < 1 ||
        nuevaPagina > this.totalPaginasTarifas ||
        nuevaPagina === this.paginaTarifas) {
      return;
    }

    this.paginaTarifas = nuevaPagina;
    this.listarTarifas();
  }

  cargarOpciones() {
    this.tarifasService.listarOpciones().subscribe({
      next: (datos) => {
        this.opciones = datos;
        this.detector.detectChanges();
      },
      error: (e) => {
        this.errorTarifa = e.error?.mensaje ||
          'No se pudieron cargar los grados';
        this.detector.detectChanges();
      }
    });
  }

  ciclosDisponibles(): OpcionGradoTarifa[] {
    const ciclos: OpcionGradoTarifa[] = [];

    for (const opcion of this.opciones) {
      if (!ciclos.some(c => c.idCiclo === opcion.idCiclo)) {
        ciclos.push(opcion);
      }
    }

    return ciclos.sort((a, b) => b.anio - a.anio);
  }

  gradosDisponibles(): OpcionGradoTarifa[] {
    return this.opciones.filter(
      opcion => opcion.idCiclo === this.idCiclo
    );
  }

  cambiarCiclo() {
    this.idGrado = 0;
    this.detector.detectChanges();
  }

  guardarTarifa() {
    if (this.guardandoTarifa) {
      return;
    }

    this.mensajeTarifa = '';
    this.errorTarifa = '';

    if (this.idCiclo <= 0 ||
        this.idGrado <= 0 ||
        this.montoInscripcion === null ||
        this.montoMensualidad === null ||
        this.diaVencimiento === null ||
        this.montoInscripcion < 0 ||
        this.montoMensualidad < 0 ||
        this.diaVencimiento < 1 ||
        this.diaVencimiento > 31) {

      this.errorTarifa = 'Completa los datos de la tarifa correctamente';
      this.detector.detectChanges();
      return;
    }

    const datos: PeticionTarifa = {
      idGrado: this.idGrado,
      idCiclo: this.idCiclo,
      montoInscripcion: this.montoInscripcion,
      montoMensualidad: this.montoMensualidad,
      diaVencimiento: this.diaVencimiento
    };

    this.guardandoTarifa = true;
    this.detector.detectChanges();

    if (this.idTarifaEditar === 0) {

      this.tarifasService.crear(datos).subscribe({
        next: () => {
          this.guardandoTarifa = false;
          this.limpiarTarifa();
          this.mensajeTarifa = 'Tarifa creada correctamente';
          this.detector.detectChanges();
          this.listarTarifas();
        },
        error: (e) => {
          this.guardandoTarifa = false;
          this.errorTarifa = e.error?.mensaje ||
            'No se pudo crear la tarifa';
          this.detector.detectChanges();
        }
      });

    } else {

      this.tarifasService.editar(this.idTarifaEditar, datos).subscribe({
        next: () => {
          this.guardandoTarifa = false;
          this.limpiarTarifa();
          this.mensajeTarifa = 'Tarifa actualizada correctamente';
          this.detector.detectChanges();
          this.listarTarifas();
        },
        error: (e) => {
          this.guardandoTarifa = false;
          this.errorTarifa = e.error?.mensaje ||
            'No se pudo actualizar la tarifa';
          this.detector.detectChanges();
        }
      });
    }
  }

  seleccionarTarifa(tarifa: Tarifa) {
    if (this.guardandoTarifa) {
      return;
    }

    this.idTarifaEditar = tarifa.idTarifa;
    this.idCiclo = tarifa.idCiclo;
    this.idGrado = tarifa.idGrado;
    this.montoInscripcion = tarifa.montoInscripcion;
    this.montoMensualidad = tarifa.montoMensualidad;
    this.diaVencimiento = tarifa.diaVencimiento;

    this.mensajeTarifa = '';
    this.errorTarifa = '';
    this.detector.detectChanges();
  }

  limpiarTarifa() {
    this.idTarifaEditar = 0;
    this.idCiclo = 0;
    this.idGrado = 0;
    this.montoInscripcion = null;
    this.montoMensualidad = null;
    this.diaVencimiento = 10;
    this.detector.detectChanges();
  }

  listarActividades() {
    this.cargandoActividades = true;
    this.detector.detectChanges();

    this.actividadesService.listar(
      this.paginaActividades,
      this.tamanoActividades
    ).subscribe({
      next: (respuesta) => {
        this.actividades = respuesta.datos;
        this.totalActividades = respuesta.total;
        this.cargandoActividades = false;

        if (this.paginaActividades > this.totalPaginasActividades) {
          this.paginaActividades = this.totalPaginasActividades;
          this.listarActividades();
          return;
        }

        this.detector.detectChanges();
      },
      error: (e) => {
        this.cargandoActividades = false;
        this.errorActividad = e.error?.mensaje ||
          'No se pudieron cargar las actividades';
        this.detector.detectChanges();
      }
    });
  }

  cambiarPaginaActividades(nuevaPagina: number) {
    if (this.cargandoActividades ||
        nuevaPagina < 1 ||
        nuevaPagina > this.totalPaginasActividades ||
        nuevaPagina === this.paginaActividades) {
      return;
    }

    this.paginaActividades = nuevaPagina;
    this.listarActividades();
  }

  guardarActividad() {
    if (this.guardandoActividad) {
      return;
    }

    this.mensajeActividad = '';
    this.errorActividad = '';

    if (!this.nombreActividad.trim() ||
        this.costoActividad === null ||
        this.cupoActividad === null ||
        this.costoActividad < 0 ||
        this.cupoActividad <= 0) {

      this.errorActividad = 'Completa los datos de la actividad correctamente';
      this.detector.detectChanges();
      return;
    }

    const datos: PeticionActividadExtra = {
      nombre: this.nombreActividad.trim(),
      costo: this.costoActividad,
      cupoTotal: this.cupoActividad
    };

    this.guardandoActividad = true;
    this.detector.detectChanges();

    if (this.idActividadEditar === 0) {

      this.actividadesService.crear(datos).subscribe({
        next: () => {
          this.guardandoActividad = false;
          this.limpiarActividad();
          this.mensajeActividad = 'Actividad creada correctamente';
          this.detector.detectChanges();
          this.listarActividades();
        },
        error: (e) => {
          this.guardandoActividad = false;
          this.errorActividad = e.error?.mensaje ||
            'No se pudo crear la actividad';
          this.detector.detectChanges();
        }
      });

    } else {

      this.actividadesService.editar(this.idActividadEditar, datos).subscribe({
        next: () => {
          this.guardandoActividad = false;
          this.limpiarActividad();
          this.mensajeActividad = 'Actividad actualizada correctamente';
          this.detector.detectChanges();
          this.listarActividades();
        },
        error: (e) => {
          this.guardandoActividad = false;
          this.errorActividad = e.error?.mensaje ||
            'No se pudo actualizar la actividad';
          this.detector.detectChanges();
        }
      });
    }
  }

  seleccionarActividad(actividad: ActividadExtra) {
    if (this.guardandoActividad) {
      return;
    }

    this.idActividadEditar = actividad.idActividad;
    this.nombreActividad = actividad.nombre;
    this.costoActividad = actividad.costo;
    this.cupoActividad = actividad.cupoTotal;

    this.mensajeActividad = '';
    this.errorActividad = '';
    this.detector.detectChanges();
  }

  cambiarEstadoActividad(actividad: ActividadExtra) {
    if (this.guardandoActividad) {
      return;
    }

    const activo = !actividad.activo;
    const accion = activo ? 'activar' : 'desactivar';

    if (!confirm(
      '¿Quieres ' + accion + ' la actividad ' + actividad.nombre + '?'
    )) {
      return;
    }

    this.mensajeActividad = '';
    this.errorActividad = '';
    this.guardandoActividad = true;
    this.detector.detectChanges();

    this.actividadesService.cambiarEstado(
      actividad.idActividad, activo
    ).subscribe({
      next: () => {
        this.guardandoActividad = false;
        this.mensajeActividad = 'Estado actualizado correctamente';
        this.detector.detectChanges();
        this.listarActividades();
      },
      error: (e) => {
        this.guardandoActividad = false;
        this.errorActividad = e.error?.mensaje ||
          'No se pudo cambiar el estado';
        this.detector.detectChanges();
      }
    });
  }

  limpiarActividad() {
    this.idActividadEditar = 0;
    this.nombreActividad = '';
    this.costoActividad = null;
    this.cupoActividad = null;
    this.detector.detectChanges();
  }
}
