import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import {
  OpcionActividad,
  OpcionInscripcionPago,
  Pago,
  PeticionPago
} from '../models/pago';

@Injectable({
  providedIn: 'root'
})
export class Pagos {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api/pagos';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(buscar = '', pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: Pago[];
      total: number;
      pagina: number;
      tamano: number;
    }>(this.url, {
      headers: this.obtenerHeaders(),
      params: { buscar, pagina: String(pagina), tamano: String(tamano) }
    });
  }

  listarInscripciones() {
    return this.http.get<OpcionInscripcionPago[]>(`${this.url}/inscripciones`, {
      headers: this.obtenerHeaders()
    });
  }

  listarActividades() {
    return this.http.get<OpcionActividad[]>(`${this.url}/actividades`, {
      headers: this.obtenerHeaders()
    });
  }

  registrar(datos: PeticionPago) {
    return this.http.post<{ mensaje: string; monto: number }>(this.url, datos, {
      headers: this.obtenerHeaders()
    });
  }
}