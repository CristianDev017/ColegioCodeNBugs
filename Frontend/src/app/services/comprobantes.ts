import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import { Comprobante } from '../models/comprobante';

@Injectable({
  providedIn: 'root'
})
export class Comprobantes {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api/comprobantes';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(buscar = '', pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: Comprobante[];
      total: number;
      pagina: number;
      tamano: number;
    }>(this.url, {
      headers: this.obtenerHeaders(),
      params: { buscar, pagina: String(pagina), tamano: String(tamano) }
    });
  }

  buscarPorPago(idPago: number) {
    return this.http.get<Comprobante>(`${this.url}/${idPago}`, {
      headers: this.obtenerHeaders()
    });
  }

  generar(idPago: number) {
    return this.http.post<{ mensaje: string; numero: string }>(
      this.url,
      { idPago },
      { headers: this.obtenerHeaders() }
    );
  }
}