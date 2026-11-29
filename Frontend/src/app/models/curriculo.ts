export interface Curriculo {
  idCurriculo: number;
  idGrado: number;
  idCiclo: number;
  grado: string;
  nivel: string;
  carrera: string | null;
  anio: number;
  estadoCiclo: string;
}

export interface PeticionCurriculo {
  idGrado: number;
  idCiclo: number;
}

export interface CursoCurriculo {
  idCurso: number;
  nombre: string;
  descripcion: string | null;
  activo: boolean;
}

export interface OpcionGradoCurriculo {
  idCicloGrado: number;
  idCiclo: number;
  anio: number;
  idGrado: number;
  grado: string;
  nivel: string;
  carrera: string | null;
  cupoDefault: number;
}
