
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import {
  Tarifa,
  PeticionTarifa,
  OpcionGradoTarifa
} from '../models/tarifa';

@Injectable({
  providedIn: 'root'
})
export class Tarifas {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: Tarifa[];
      total: number;
      pagina: number;
      tamano: number;
    }>(`${this.url}/tarifas`, {
      headers: this.obtenerHeaders(),
      params: {
        pagina: String(pagina),
        tamano: String(tamano)
      }
    });
  }

  listarOpciones() {
    return this.http.get<OpcionGradoTarifa[]>(
      `${this.url}/secciones/opciones`,
      { headers: this.obtenerHeaders() }
    );
  }

  crear(datos: PeticionTarifa) {
    return this.http.post(
      `${this.url}/tarifas`,
      datos,
      { headers: this.obtenerHeaders() }
    );
  }

  editar(idTarifa: number, datos: PeticionTarifa) {
    return this.http.put(
      `${this.url}/tarifas/${idTarifa}`,
      datos,
      { headers: this.obtenerHeaders() }
    );
  }
}
