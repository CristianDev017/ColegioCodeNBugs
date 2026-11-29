
export interface Tarifa {
  idTarifa: number;
  idGrado: number;
  idCiclo: number;
  grado: string;
  nivel: string;
  carrera: string | null;
  anio: number;
  montoInscripcion: number;
  montoMensualidad: number;
  diaVencimiento: number;
}

export interface PeticionTarifa {
  idGrado: number;
  idCiclo: number;
  montoInscripcion: number;
  montoMensualidad: number;
  diaVencimiento: number;
}

export interface OpcionGradoTarifa {
  idCicloGrado: number;
  idCiclo: number;
  anio: number;
  idGrado: number;
  grado: string;
  nivel: string;
  carrera: string | null;
  cupoDefault: number;
}
