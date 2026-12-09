import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import {
  FilaRendimiento, FiltrosRendimiento, ResumenRendimiento
} from '../models/rendimiento';

@Injectable({
  providedIn: 'root'
})
export class Rendimiento {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api/reportes/rendimiento';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  filtros() {
    return this.http.get<FiltrosRendimiento>(this.url + '/filtros', {
      headers: this.obtenerHeaders()
    });
  }

  listar(idCiclo = 0, idGrado = 0, idSeccion = 0, idCurso = 0, pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: FilaRendimiento[];
      total: number;
      pagina: number;
      tamano: number;
      resumen: ResumenRendimiento;
    }>(this.url, {
      headers: this.obtenerHeaders(),
      params: {
        idCiclo: String(idCiclo),
        idGrado: String(idGrado),
        idSeccion: String(idSeccion),
        idCurso: String(idCurso),
        pagina: String(pagina),
        tamano: String(tamano)
      }
    });
  }

  // Descarga el PDF con todos los registros del filtro
  pdf(idCiclo = 0, idGrado = 0, idSeccion = 0, idCurso = 0) {
    return this.http.get(this.url + '/pdf', {
      headers: this.obtenerHeaders(),
      params: {
        idCiclo: String(idCiclo),
        idGrado: String(idGrado),
        idSeccion: String(idSeccion),
        idCurso: String(idCurso)
      },
      responseType: 'blob'
    });
  }
}
