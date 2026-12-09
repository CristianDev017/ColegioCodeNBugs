import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import {
  EstudianteFiltro, FilaPago, FilaSolvente, GradoFiltro, ResumenIngresos, ResumenPagos,
  SeccionFiltro
} from '../models/reporte';

@Injectable({
  providedIn: 'root'
})
export class Reportes {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api/reportes';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  filtrosSolventes() {
    return this.http.get<{ grados: GradoFiltro[]; secciones: SeccionFiltro[] }>(
      this.url + '/solventes/filtros',
      { headers: this.obtenerHeaders() }
    );
  }

  solventes(idGrado = 0, idSeccion = 0, pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: FilaSolvente[];
      total: number;
      pagina: number;
      tamano: number;
    }>(this.url + '/solventes', {
      headers: this.obtenerHeaders(),
      params: {
        idGrado: String(idGrado),
        idSeccion: String(idSeccion),
        pagina: String(pagina),
        tamano: String(tamano)
      }
    });
  }

  // Descarga el PDF con todos los registros del filtro
  solventesPdf(idGrado = 0, idSeccion = 0) {
    return this.http.get(this.url + '/solventes/pdf', {
      headers: this.obtenerHeaders(),
      params: {
        idGrado: String(idGrado),
        idSeccion: String(idSeccion)
      },
      responseType: 'blob'
    });
  }

  filtrosPagos() {
    return this.http.get<{ estudiantes: EstudianteFiltro[] }>(
      this.url + '/pagos/filtros',
      { headers: this.obtenerHeaders() }
    );
  }

  pagos(idEstudiante = 0, desde = '', hasta = '', concepto = '', pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: FilaPago[];
      total: number;
      pagina: number;
      tamano: number;
      resumen: ResumenPagos;
    }>(this.url + '/pagos', {
      headers: this.obtenerHeaders(),
      params: {
        idEstudiante: String(idEstudiante),
        desde: desde,
        hasta: hasta,
        concepto: concepto,
        pagina: String(pagina),
        tamano: String(tamano)
      }
    });
  }

  // Descarga el PDF con todos los pagos del filtro
  pagosPdf(idEstudiante = 0, desde = '', hasta = '', concepto = '') {
    return this.http.get(this.url + '/pagos/pdf', {
      headers: this.obtenerHeaders(),
      params: {
        idEstudiante: String(idEstudiante),
        desde: desde,
        hasta: hasta,
        concepto: concepto
      },
      responseType: 'blob'
    });
  }

  ingresos(desde = '', hasta = '', concepto = '', pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: FilaPago[];
      total: number;
      pagina: number;
      tamano: number;
      resumen: ResumenIngresos;
    }>(this.url + '/ingresos', {
      headers: this.obtenerHeaders(),
      params: {
        desde: desde,
        hasta: hasta,
        concepto: concepto,
        pagina: String(pagina),
        tamano: String(tamano)
      }
    });
  }

  // Descarga el PDF con todos los ingresos del filtro
  ingresosPdf(desde = '', hasta = '', concepto = '') {
    return this.http.get(this.url + '/ingresos/pdf', {
      headers: this.obtenerHeaders(),
      params: {
        desde: desde,
        hasta: hasta,
        concepto: concepto
      },
      responseType: 'blob'
    });
  }
}