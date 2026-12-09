
export interface Empleado {
  idEmpleado: number;
  idUsuario: number | null;
  username: string | null;
  correo: string | null;
  nombres: string;
  apellidos: string;
  dpi: string;
  fechaNacimiento: string;
  telefono: string | null;
  direccion: string | null;
  puesto: string;
  fechaContratacion: string;
  salario: number;
  estado: string;
}

export interface PeticionEmpleado {
  nombres: string;
  apellidos: string;
  dpi: string;
  fechaNacimiento: string;
  telefono: string;
  direccion: string;
  puesto: string;
  fechaContratacion: string;
  salario: number;
  username?: string;
  correo?: string;
  password?: string;
}
