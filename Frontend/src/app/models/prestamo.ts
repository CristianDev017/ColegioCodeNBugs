export interface Prestamo {
  idPrestamo: number;
  libro: string;
  tipo: string;
  documento: string;
  prestatario: string;
  fechaPrestamo: string;
  fechaEsperada: string;
  fechaDevolucion: string | null;
  estado: string;
  diasAtraso: number;
  multa: number;
}

export interface PeticionPrestamo {
  codigo: string;
  idLibro: number;
}

export interface Prestatario {
  tipo: string;
  documento: string;
  nombre: string;
}

export interface Multa {
  idMulta: number;
  libro: string;
  tipo: string;
  documento: string;
  prestatario: string;
  diasAtraso: number;
  monto: number;
  fechaGeneracion: string;
}

export interface Configuracion {
  diasPrestamo: number;
  multaPorDia: number;
}