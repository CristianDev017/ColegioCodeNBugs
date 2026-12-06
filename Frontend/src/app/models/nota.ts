export interface NotaAlumno {
  idInscripcion: number;
  carnet: string;
  estudiante: string;
  valor: number | null;
  total: number;
}

export interface RegistroNota {
  idInscripcion: number;
  valor: number;
}