
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import {
  ActividadExtra,
  PeticionActividadExtra
} from '../models/actividad-extra';

@Injectable({
  providedIn: 'root'
})
export class Actividades {

  private url =
    'http://localhost:8080/ColegioBackend_war_exploded/api/actividades';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: ActividadExtra[];
      total: number;
      pagina: number;
      tamano: number;
    }>(this.url, {
      headers: this.obtenerHeaders(),
      params: {
        pagina: String(pagina),
        tamano: String(tamano)
      }
    });
  }

  crear(datos: PeticionActividadExtra) {
    return this.http.post(this.url, datos, {
      headers: this.obtenerHeaders()
    });
  }

  editar(idActividad: number, datos: PeticionActividadExtra) {
    return this.http.put(`${this.url}/${idActividad}`, datos, {
      headers: this.obtenerHeaders()
    });
  }

  cambiarEstado(idActividad: number, activo: boolean) {
    return this.http.put(
      `${this.url}/${idActividad}/estado`,
      { activo },
      { headers: this.obtenerHeaders() }
    );
  }
}
