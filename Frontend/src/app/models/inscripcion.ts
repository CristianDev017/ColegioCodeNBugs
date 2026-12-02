export interface Inscripcion {
  idInscripcion: number;
  idEstudiante: number;
  carnet: string;
  estudiante: string;
  idCiclo: number;
  anio: number;
  estadoCiclo: string;
  idSeccion: number;
  seccion: string;
  grado: string;
  nivel: string;
  carrera: string | null;
  fechaInscripcion: string;
  estado: string;
}

export interface OpcionSeccionInscripcion {
  idSeccion: number;
  anio: number;
  grado: string;
  nivel: string;
  carrera: string | null;
  seccion: string;
  cupo: number;
  inscritos: number;
}

export interface OpcionEstudiante {
  idEstudiante: number;
  carnet: string;
  nombre: string;
}

export interface PeticionInscripcion {
  carnet: string;
  idSeccion: number;
}