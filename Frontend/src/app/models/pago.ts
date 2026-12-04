export interface Pago {
  idPago: number;
  idEstudiante: number;
  carnet: string;
  estudiante: string;
  idCiclo: number;
  anio: number;
  concepto: string;
  mes: number | null;
  idActividad: number | null;
  actividad: string | null;
  monto: number;
  fechaPago: string;
  usuario: string;
}

export interface OpcionInscripcionPago {
  idInscripcion: number;
  carnet: string;
  estudiante: string;
  anio: number;
  grado: string;
  seccion: string;
}

export interface OpcionActividad {
  idActividad: number;
  nombre: string;
  costo: number;
  cupoTotal: number;
}

export interface PeticionPago {
  idInscripcion: number;
  concepto: string;
  mes: number | null;
  idActividad: number | null;
}