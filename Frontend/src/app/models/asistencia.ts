export interface AsistenciaAlumno {
  idInscripcion: number;
  carnet: string;
  estudiante: string;
  estado: string | null;
}

export interface RegistroAsistencia {
  idInscripcion: number;
  estado: string;
}

export interface HistorialAsistencia {
  fecha: string;
  carnet: string;
  estudiante: string;
  estado: string;
}