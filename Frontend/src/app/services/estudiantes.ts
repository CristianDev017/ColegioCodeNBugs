import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Estudiante, PeticionEstudiante, RespuestaEstudiante } from '../models/estudiante';

@Injectable({
  providedIn: 'root'
})
export class Estudiantes {

  private url = 'http://localhost:8080/ColegioBackend_war_exploded/api/estudiantes';

  constructor(private http: HttpClient) {}

  private obtenerHeaders() {
    const token = sessionStorage.getItem('token');

    return new HttpHeaders({
      Authorization: 'Bearer ' + (token || '')
    });
  }

  listar(buscar = '', pagina = 1, tamano = 10) {
    return this.http.get<{
      datos: Estudiante[];
      total: number;
      pagina: number;
      tamano: number;
    }>(this.url, {
      headers: this.obtenerHeaders(),
      params: { buscar, pagina: String(pagina), tamano: String(tamano) }
    });
  }

  buscarPorId(idEstudiante: number) {
    return this.http.get<RespuestaEstudiante>(`${this.url}/${idEstudiante}`, {
      headers: this.obtenerHeaders()
    });
  }

  crear(datos: PeticionEstudiante) {
    return this.http.post<{ mensaje: string; carnet: string }>(this.url, datos, {
      headers: this.obtenerHeaders()
    });
  }

  editar(idEstudiante: number, datos: PeticionEstudiante) {
    return this.http.put(`${this.url}/${idEstudiante}`, datos, {
      headers: this.obtenerHeaders()
    });
  }

  cambiarEstado(idEstudiante: number, estado: string) {
    return this.http.put(
      `${this.url}/${idEstudiante}/estado`,
      { estado },
      { headers: this.obtenerHeaders() }
    );
  }
}