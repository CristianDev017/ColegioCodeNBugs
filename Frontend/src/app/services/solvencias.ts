import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import { EstadoCuenta, Solvencia } from '../models/solvencia';

@Injectable({
  providedIn: 'root'
})
export class Solvencias {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api/solvencias';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(buscar = '', pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: EstadoCuenta[];
      total: number;
      pagina: number;
      tamano: number;
    }>(this.url, {
      headers: this.obtenerHeaders(),
      params: { buscar, pagina: String(pagina), tamano: String(tamano) }
    });
  }

  buscarConstancia(idSolvencia: number) {
    return this.http.get<Solvencia>(`${this.url}/${idSolvencia}`, {
      headers: this.obtenerHeaders()
    });
  }

  generar(idInscripcion: number) {
    return this.http.post<{ mensaje: string; solvencia: Solvencia }>(
      this.url,
      { idInscripcion },
      { headers: this.obtenerHeaders() }
    );
  }
}