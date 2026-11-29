
export interface AsignacionMaestro {
  idAsignacion: number;
  idEmpleado: number;
  maestro: string;
  idCurriculoCurso: number;
  curso: string;
  idSeccion: number;
  seccion: string;
  grado: string;
  nivel: string;
  carrera: string | null;
  anio: number;
}

export interface PeticionAsignacionMaestro {
  idEmpleado: number;
  idCurriculoCurso: number;
  idSeccion: number;
}

export interface CursoAsignacion {
  idCurriculoCurso: number;
  curso: string;
  idGrado: number;
  idCiclo: number;
  grado: string;
  nivel: string;
  carrera: string | null;
  anio: number;
}
