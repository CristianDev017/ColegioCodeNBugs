export interface CursoDocente {
  idAsignacion: number;
  curso: string;
  nivel: string;
  grado: string;
  carrera: string | null;
  seccion: string;
  anio: number;
  estadoCiclo: string;
  totalAlumnos: number;
}

export interface AlumnoSeccion {
  idInscripcion: number;
  carnet: string;
  estudiante: string;
}