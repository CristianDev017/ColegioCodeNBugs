import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import { NotaAlumno, RegistroNota } from '../models/nota';

@Injectable({
  providedIn: 'root'
})
export class Notas {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api/notas';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(idPonderacion: number, buscar = '', pagina = 1, tamano = 50) {
    return this.http.get<{
      datos: NotaAlumno[];
      total: number;
      pagina: number;
      tamano: number;
    }>(this.url, {
      headers: this.obtenerHeaders(),
      params: {
        idPonderacion: String(idPonderacion),
        buscar,
        pagina: String(pagina),
        tamano: String(tamano)
      }
    });
  }

  guardar(idPonderacion: number, registros: RegistroNota[]) {
    return this.http.post<{ mensaje: string }>(
      this.url,
      { idPonderacion, registros },
      { headers: this.obtenerHeaders() }
    );
  }
}