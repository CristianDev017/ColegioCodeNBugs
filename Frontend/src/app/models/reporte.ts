export interface FilaSolvente {
  carnet: string;
  estudiante: string;
  grado: string;
  seccion: string;
  estado: string;
  mensualidadesPendientes: number;
  monto: number;
}

export interface GradoFiltro {
  idGrado: number;
  nombre: string;
}

export interface SeccionFiltro {
  idSeccion: number;
  nombre: string;
  idGrado: number;
  anio: number;
}

export interface EstudianteFiltro {
  idEstudiante: number;
  carnet: string;
  nombre: string;
}

export interface FilaPago {
  carnet: string;
  estudiante: string;
  fechaPago: string;
  concepto: string;
  descripcion: string;
  monto: number;
  registradoPor: string;
}

export interface ResumenPagos {
  totalPagado: number;
  saldoPendiente?: number;
  estadoCuenta?: string;
}

export interface ResumenIngresos {
  total: number;
  inscripciones: number;
  mensualidades: number;
  actividades: number;
}