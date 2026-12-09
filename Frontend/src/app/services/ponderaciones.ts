import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import { Ponderacion, PeticionPonderacion } from '../models/ponderacion';

@Injectable({
  providedIn: 'root'
})
export class Ponderaciones {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api/ponderaciones';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(idAsignacion: number, pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: Ponderacion[];
      total: number;
      pagina: number;
      tamano: number;
      totalAsignado: number;
    }>(this.url, {
      headers: this.obtenerHeaders(),
      params: {
        idAsignacion: String(idAsignacion),
        pagina: String(pagina),
        tamano: String(tamano)
      }
    });
  }

  crear(datos: PeticionPonderacion) {
    return this.http.post<{ mensaje: string }>(this.url, datos, {
      headers: this.obtenerHeaders()
    });
  }

  editar(id: number, datos: PeticionPonderacion) {
    return this.http.put<{ mensaje: string }>(`${this.url}/${id}`, datos, {
      headers: this.obtenerHeaders()
    });
  }

  eliminar(id: number) {
    return this.http.delete<{ mensaje: string }>(`${this.url}/${id}`, {
      headers: this.obtenerHeaders()
    });
  }
}

