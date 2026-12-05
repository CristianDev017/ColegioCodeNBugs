import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import { AlumnoSeccion, CursoDocente } from '../models/curso-docente';

@Injectable({
  providedIn: 'root'
})
export class MisCursos {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api/mis-cursos';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: CursoDocente[];
      total: number;
      pagina: number;
      tamano: number;
    }>(this.url, {
      headers: this.obtenerHeaders(),
      params: { pagina: String(pagina), tamano: String(tamano) }
    });
  }

  listarAlumnos(idAsignacion: number, buscar = '', pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: AlumnoSeccion[];
      total: number;
      pagina: number;
      tamano: number;
    }>(`${this.url}/alumnos`, {
      headers: this.obtenerHeaders(),
      params: {
        idAsignacion: String(idAsignacion),
        buscar,
        pagina: String(pagina),
        tamano: String(tamano)
      }
    });
  }
}