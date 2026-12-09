export interface FilaRendimiento {
  carnet: string;
  estudiante: string;
  grado: string;
  seccion: string;
  curso: string;
  nota: number;
  estado: string;
}

export interface Promedio {
  nombre: string;
  promedio: number;
}

export interface ResumenRendimiento {
  promedioGeneral: number;
  aprobados: number;
  reprobados: number;
  porCurso: Promedio[];
  masDificiles: Promedio[];
  mejoresPromedios: Promedio[];
}

export interface FiltrosRendimiento {
  ciclos: { idCiclo: number; anio: number }[];
  grados: { idGrado: number; nombre: string }[];
  secciones: { idSeccion: number; nombre: string; idGrado: number; anio: number }[];
  cursos: { idCurso: number; nombre: string }[];
}
