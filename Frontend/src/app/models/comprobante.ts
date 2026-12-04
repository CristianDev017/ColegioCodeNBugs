export interface Comprobante {
  idPago: number;
  idComprobante: number | null;
  numero: string | null;
  fechaEmision: string | null;
  carnet: string;
  estudiante: string;
  anio: number;
  concepto: string;
  mes: number | null;
  actividad: string | null;
  monto: number;
  fechaPago: string;
}