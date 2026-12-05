import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import { AsistenciaAlumno, HistorialAsistencia, RegistroAsistencia } from '../models/asistencia';

@Injectable({
  providedIn: 'root'
})
export class Asistencia {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api/asistencia';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(idAsignacion: number, buscar = '', pagina = 1, tamano = 50) {
    return this.http.get<{
      datos: AsistenciaAlumno[];
      total: number;
      pagina: number;
      tamano: number;
      fecha: string;
    }>(this.url, {
      headers: this.obtenerHeaders(),
      params: {
        idAsignacion: String(idAsignacion),
        buscar,
        pagina: String(pagina),
        tamano: String(tamano)
      }
    });
  }

  historial(idAsignacion: number, buscar = '', pagina = 1, tamano = 20) {
    return this.http.get<{
      datos: HistorialAsistencia[];
      total: number;
      pagina: number;
      tamano: number;
    }>(this.url + '/historial', {
      headers: this.obtenerHeaders(),
      params: {
        idAsignacion: String(idAsignacion),
        buscar,
        pagina: String(pagina),
        tamano: String(tamano)
      }
    });
  }

  guardar(idAsignacion: number, registros: RegistroAsistencia[]) {
    return this.http.post<{ mensaje: string }>(
      this.url,
      { idAsignacion, registros },
      { headers: this.obtenerHeaders() }
    );
  }
}