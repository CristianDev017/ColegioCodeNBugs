import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import { Libro } from '../models/libro';
import { Prestamo, PeticionPrestamo, Prestatario, Multa, Configuracion } from '../models/prestamo';

@Injectable({
  providedIn: 'root'
})
export class Prestamos {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api/prestamos';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(buscar = '', pagina = 1, tamano = 10, estado = '') {
    return this.http.get<{
      datos: Prestamo[];
      total: number;
      pagina: number;
      tamano: number;
    }>(this.url, {
      headers: this.obtenerHeaders(),
      params: {
        buscar,
        estado,
        pagina: String(pagina),
        tamano: String(tamano)
      }
    });
  }

  // Libros activos con ejemplares para el select del formulario
  listarLibrosDisponibles() {
    return this.http.get<Libro[]>(this.url + '/libros', {
      headers: this.obtenerHeaders()
    });
  }

  // Estudiantes y maestros activos para el select del formulario
  listarPrestatarios() {
    return this.http.get<Prestatario[]>(this.url + '/prestatarios', {
      headers: this.obtenerHeaders()
    });
  }

  listarMultasPendientes() {
    return this.http.get<Multa[]>(this.url + '/multas', {
      headers: this.obtenerHeaders()
    });
  }

  pagarMulta(idMulta: number) {
    return this.http.put<{ mensaje: string }>(
      this.url + '/multa/' + idMulta, {},
      { headers: this.obtenerHeaders() }
    );
  }

  obtenerConfiguracion() {
    return this.http.get<Configuracion>(this.url + '/configuracion', {
      headers: this.obtenerHeaders()
    });
  }

  guardarConfiguracion(datos: Configuracion) {
    return this.http.put<{ mensaje: string }>(this.url + '/configuracion', datos, {
      headers: this.obtenerHeaders()
    });
  }

  devolver(idPrestamo: number) {
    return this.http.put<{ mensaje: string }>(
      this.url + '/devolucion/' + idPrestamo, {},
      { headers: this.obtenerHeaders() }
    );
  }

  crear(datos: PeticionPrestamo) {
    return this.http.post<{ mensaje: string }>(this.url, datos, {
      headers: this.obtenerHeaders()
    });
  }
}