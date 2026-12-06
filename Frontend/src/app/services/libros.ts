import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import { Libro, PeticionLibro } from '../models/libro';

@Injectable({
  providedIn: 'root'
})
export class Libros {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api/libros';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(buscar = '', pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: Libro[];
      total: number;
      pagina: number;
      tamano: number;
    }>(this.url, {
      headers: this.obtenerHeaders(),
      params: {
        buscar,
        pagina: String(pagina),
        tamano: String(tamano)
      }
    });
  }

  crear(datos: PeticionLibro) {
    return this.http.post<{ mensaje: string }>(this.url, datos, {
      headers: this.obtenerHeaders()
    });
  }

  editar(idLibro: number, datos: PeticionLibro) {
    return this.http.put<{ mensaje: string }>(`${this.url}/${idLibro}`, datos, {
      headers: this.obtenerHeaders()
    });
  }

  cambiarEstado(idLibro: number, activo: boolean) {
    return this.http.put<{ mensaje: string }>(
      `${this.url}/estado/${idLibro}`,
      { activo },
      { headers: this.obtenerHeaders() }
    );
  }
}