import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import { Prestamo } from '../models/prestamo';

@Injectable({
  providedIn: 'root'
})
export class Mora {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api/reportes/mora';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: Prestamo[];
      total: number;
      pagina: number;
      tamano: number;
      totalRecargos: number;
    }>(this.url, {
      headers: this.obtenerHeaders(),
      params: {
        pagina: String(pagina),
        tamano: String(tamano)
      }
    });
  }

  // Descarga el PDF con todos los prestamos en mora
  pdf() {
    return this.http.get(this.url + '/pdf', {
      headers: this.obtenerHeaders(),
      responseType: 'blob'
    });
  }
}
