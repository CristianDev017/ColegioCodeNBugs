
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Empleado, PeticionEmpleado } from '../models/empleado';

@Injectable({
  providedIn: 'root'
})
export class Empleados {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api/empleados';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: Empleado[];
      total: number;
      pagina: number;
      tamano: number;
    }>(this.url, {
      headers: this.obtenerHeaders(),
      params: { pagina: String(pagina), tamano: String(tamano) }
    });
  }

  crear(datos: PeticionEmpleado) {
    return this.http.post(this.url, datos, {
      headers: this.obtenerHeaders()
    });
  }

  editar(idEmpleado: number, datos: PeticionEmpleado) {
    return this.http.put(`${this.url}/${idEmpleado}`, datos, {
      headers: this.obtenerHeaders()
    });
  }

  cambiarEstado(idEmpleado: number, estado: string) {
    return this.http.put(
      `${this.url}/${idEmpleado}/estado`,
      { estado },
      { headers: this.obtenerHeaders() }
    );
  }
}
