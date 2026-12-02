import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import {
  Inscripcion,
  OpcionEstudiante,
  OpcionSeccionInscripcion,
  PeticionInscripcion
} from '../models/inscripcion';


@Injectable({
  providedIn: 'root'
})
export class Inscripciones {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api/inscripciones';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(buscar = '', pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: Inscripcion[];
      total: number;
      pagina: number;
      tamano: number;
    }>(this.url, {
      headers: this.obtenerHeaders(),
      params: { buscar, pagina: String(pagina), tamano: String(tamano) }
    });
  }

  // Secciones donde todavia se puede inscribir
  listarSecciones() {
    return this.http.get<OpcionSeccionInscripcion[]>(`${this.url}/secciones`, {
      headers: this.obtenerHeaders()
    });
  }

    // Estudiantes activos que se pueden inscribir en el ciclo de la seccion
  listarEstudiantes(buscar = '', idSeccion = 0) {
    return this.http.get<OpcionEstudiante[]>(`${this.url}/estudiantes`, {
      headers: this.obtenerHeaders(),
      params: { buscar, idSeccion: String(idSeccion) }
    });
  }
  
  crear(datos: PeticionInscripcion) {
    return this.http.post(this.url, datos, {
      headers: this.obtenerHeaders()
    });
  }

  cambiarSeccion(idInscripcion: number, idSeccion: number) {
    return this.http.put(
      `${this.url}/${idInscripcion}`,
      { idSeccion },
      { headers: this.obtenerHeaders() }
    );
  }

  cambiarEstado(idInscripcion: number, estado: string) {
    return this.http.put(
      `${this.url}/${idInscripcion}/estado`,
      { estado },
      { headers: this.obtenerHeaders() }
    );
  }
}