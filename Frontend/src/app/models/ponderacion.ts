export interface Ponderacion {
  idPonderacion: number;
  idAsignacion: number;
  nombre: string;
  porcentaje: number;
  notaMaxima: number;
}

export interface PeticionPonderacion {
  idAsignacion: number;
  nombre: string;
  porcentaje: number;
  notaMaxima: number;
}