
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import {
  Curriculo,
  PeticionCurriculo,
  CursoCurriculo,
  OpcionGradoCurriculo
} from '../models/curriculo';

export interface PaginaCurriculos<T> {
  datos: T[];
  total: number;
  pagina: number;
  tamano: number;
}

@Injectable({
  providedIn: 'root'
})
export class Curriculos {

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
    return this.http.get<PaginaCurriculos<Curriculo>>(
      `${this.url}/curriculos`,
      {
        headers: this.obtenerHeaders(),
        params: {
          pagina: String(pagina),
          tamano: String(tamano)
        }
      }
    );
  }

  listarOpciones() {
    return this.http.get<OpcionGradoCurriculo[]>(
      `${this.url}/secciones/opciones`,
      { headers: this.obtenerHeaders() }
    );
  }

  listarCursosDisponibles() {
    return this.http.get<CursoCurriculo[]>(
      `${this.url}/cursos/catalogo`,
      { headers: this.obtenerHeaders() }
    );
  }

  crear(datos: PeticionCurriculo) {
    return this.http.post(
      `${this.url}/curriculos`,
      datos,
      { headers: this.obtenerHeaders() }
    );
  }

  listarCursos(idCurriculo: number, pagina = 1, tamano = 10) {
    return this.http.get<PaginaCurriculos<CursoCurriculo>>(
      `${this.url}/curriculos/${idCurriculo}/cursos`,
      {
        headers: this.obtenerHeaders(),
        params: {
          pagina: String(pagina),
          tamano: String(tamano)
        }
      }
    );
  }

  agregarCurso(idCurriculo: number, idCurso: number) {
    return this.http.post(
      `${this.url}/curriculos/${idCurriculo}/cursos`,
      { idCurso },
      { headers: this.obtenerHeaders() }
    );
  }

  quitarCurso(idCurriculo: number, idCurso: number) {
    return this.http.delete(
      `${this.url}/curriculos/${idCurriculo}/cursos/${idCurso}`,
      { headers: this.obtenerHeaders() }
    );
  }
}
