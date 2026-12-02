export interface Estudiante {
  idEstudiante: number;
  idUsuario: number;
  carnet: string;
  nombres: string;
  apellidos: string;
  dpi: string | null;
  fechaNacimiento: string;
  genero: string;
  direccion: string | null;
  estado: string;
}

export interface FichaMedica {
  idFicha: number;
  idEstudiante: number;
  alergias: string | null;
  condiciones: string | null;
  contactoEmergencia: string;
  telefonoEmergencia: string;
}

export interface EncargadoEstudiante {
  idEncargado: number;
  nombres: string;
  apellidos: string;
  dpi: string;
  telefono: string;
  correo: string | null;
  direccion: string | null;
  parentesco: string;
  principal: boolean;
}

export interface RespuestaEstudiante {
  estudiante: Estudiante;
  ficha: FichaMedica | null;
  encargados: EncargadoEstudiante[];
}

export interface PeticionEncargado {
  nombres: string;
  apellidos: string;
  dpi: string;
  telefono: string;
  correo: string;
  direccion: string;
  parentesco: string;
}

export interface PeticionEstudiante {
  nombres: string;
  apellidos: string;
  dpi: string;
  fechaNacimiento: string;
  genero: string;
  direccion: string;
  correo?: string;
  alergias: string;
  condiciones: string;
  contactoEmergencia: string;
  telefonoEmergencia: string;
  encargado?: PeticionEncargado;
}