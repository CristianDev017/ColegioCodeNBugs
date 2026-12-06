export interface Ponderacion {
  idPonderacion: number;
  idAsignacion: number;
  nombre: string;
  punteo: number;
}

export interface PeticionPonderacion {
  idAsignacion: number;
  nombre: string;
  punteo: number;
}