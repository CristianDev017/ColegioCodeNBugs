
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import {
  AsignacionMaestro,
  PeticionAsignacionMaestro,
  CursoAsignacion
} from '../models/asignacion-maestro';

import { Seccion } from '../models/seccion';

export interface MaestroOpcion {
  idEmpleado: number;
  nombres: string;
  apellidos: string;
}

@Injectable({
  providedIn: 'root'
})
export class Asignaciones {

  private url =
    'http://localhost:8080/ColegioBackend_war_exploded/api';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: AsignacionMaestro[];
      total: number;
      pagina: number;
      tamano: number;
    }>(`${this.url}/asignaciones`, {
      headers: this.obtenerHeaders(),
      params: {
        pagina: String(pagina),
        tamano: String(tamano)
      }
    });
  }

  listarMaestros() {
    return this.http.get<MaestroOpcion[]>(
      `${this.url}/asignaciones/maestros`,
      { headers: this.obtenerHeaders() }
    );
  }

  listarCursos() {
    return this.http.get<CursoAsignacion[]>(
      `${this.url}/asignaciones/cursos`,
      { headers: this.obtenerHeaders() }
    );
  }

  listarSecciones() {
    return this.http.get<Seccion[]>(
      `${this.url}/secciones/catalogo`,
      { headers: this.obtenerHeaders() }
    );
  }

  crear(datos: PeticionAsignacionMaestro) {
    return this.http.post(
      `${this.url}/asignaciones`,
      datos,
      { headers: this.obtenerHeaders() }
    );
  }

  editar(id: number, datos: PeticionAsignacionMaestro) {
    return this.http.put(
      `${this.url}/asignaciones/${id}`,
      datos,
      { headers: this.obtenerHeaders() }
    );
  }

  eliminar(id: number) {
    return this.http.delete(
      `${this.url}/asignaciones/${id}`,
      { headers: this.obtenerHeaders() }
    );
  }
}
