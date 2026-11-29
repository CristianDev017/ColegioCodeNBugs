
export interface ActividadExtra {
  idActividad: number;
  nombre: string;
  costo: number;
  cupoTotal: number;
  activo: boolean;
}

export interface PeticionActividadExtra {
  nombre: string;
  costo: number;
  cupoTotal: number;
}
