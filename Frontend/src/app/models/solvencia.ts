export interface EstadoCuenta {
  idInscripcion: number;
  carnet: string;
  estudiante: string;
  anio: number;
  grado: string;
  seccion: string;
  sinTarifa: boolean;
  inscripcionPendiente: number;
  montoMensualidad: number | null;
  mesesPendientes: number[];
  saldo: number;
  solvente: boolean;
  idSolvencia: number | null;
}

export interface Solvencia {
  idSolvencia: number;
  fechaEmision: string;
  carnet: string;
  estudiante: string;
  anio: number;
  grado: string;
  seccion: string;
}