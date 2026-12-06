export interface Libro {
  idLibro: number;
  titulo: string;
  autor: string;
  editorial: string;
  cantidadTotal: number;
  cantidadDisponible: number;
  activo: boolean;
}

export interface PeticionLibro {
  titulo: string;
  autor: string;
  editorial: string;
  cantidadTotal: number;
}