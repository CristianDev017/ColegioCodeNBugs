import { Routes } from '@angular/router';

import { Login } from './pages/login/login';

import { Dashboard } from './pages-superadmin/dashboard/dashboard';
import { CarrerasPagina } from './pages-superadmin/carreras/carreras';
import { UsuariosPagina } from './pages-superadmin/usuarios/usuarios';
import { GradosPagina } from './pages-superadmin/grados/grados';
import { CiclosPagina } from './pages-superadmin/ciclos/ciclos';

import { DashboardAdmin } from './pages-admin/dashboard/dashboard';
import { CursosPagina } from './pages-admin/cursos/cursos';
import { SeccionesPagina } from './pages-admin/secciones/secciones';
import { CurriculosPagina } from './pages-admin/curriculos/curriculos';
import { EmpleadosPagina } from './pages-admin/empleados/empleados';
import { AsignacionesPagina } from './pages-admin/asignaciones/asignaciones';
import { TarifasActividadesPagina } from './pages-admin/tarifas-actividades/tarifas-actividades';

import { DashboardSecretaria } from './pages-secretaria/dashboard/dashboard';
import { EstudiantesPagina } from './pages-secretaria/estudiantes/estudiantes';
import { InscripcionesPagina } from './pages-secretaria/inscripciones/inscripciones';
import { PagosPagina } from './pages-secretaria/pagos/pagos';
import { ComprobantesPagina } from './pages-secretaria/comprobantes/comprobantes';
import { SolvenciasPagina } from './pages-secretaria/solvencias/solvencias';

import { DashboardMaestro } from './pages-maestro/dashboard/dashboard';
import { MisCursosPagina } from './pages-maestro/mis-cursos/mis-cursos';
import { AsistenciaPagina } from './pages-maestro/asistencia/asistencia';
import { ActividadesMaestroPagina } from './pages-maestro/actividades/actividades';
import { NotasPagina } from './pages-maestro/notas/notas';

import { DashboardBibliotecario } from './pages-bibliotecario/dashboard/dashboard';
import { LibrosPagina } from './pages-bibliotecario/libros/libros';
import { PrestamosPagina } from './pages-bibliotecario/prestamos/prestamos';
import { DevolucionesPagina } from './pages-bibliotecario/devoluciones/devoluciones';

import { PanelReportes } from './pages/reportes/reportes';
import { SolventesPagina } from './pages/solventes/solventes';
import { HistorialPagosPagina } from './pages/historial-pagos/historial-pagos';
import { IngresosPagina } from './pages/ingresos/ingresos';
import { RendimientoPagina } from './pages/rendimiento/rendimiento';
import { MoraPagina } from './pages/mora/mora';

import { authGuard } from './guards/auth-guard';

export const routes: Routes = [
  // LOGIN
  {
    path: 'login',
    component: Login,
  },

  // MODULO SUPERADMIN
  {
    path: 'superadmin',
    component: Dashboard,
    canActivate: [authGuard],
    data: { roles: ['SUPER_ADMIN'] },
  },
  {
    path: 'superadmin/carreras',
    component: CarrerasPagina,
    canActivate: [authGuard],
    data: { roles: ['SUPER_ADMIN'] },
  },
  {
    path: 'superadmin/usuarios',
    component: UsuariosPagina,
    canActivate: [authGuard],
    data: { roles: ['SUPER_ADMIN'] },
  },
  {
    path: 'superadmin/grados',
    component: GradosPagina,
    canActivate: [authGuard],
    data: { roles: ['SUPER_ADMIN'] },
  },
  {
    path: 'superadmin/ciclos',
    component: CiclosPagina,
    canActivate: [authGuard],
    data: { roles: ['SUPER_ADMIN'] },
  },

  // MODULO ADMIN
  {
    path: 'admin',
    component: DashboardAdmin,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'SUPER_ADMIN'] },
  },
  {
    path: 'admin/cursos',
    component: CursosPagina,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'SUPER_ADMIN'] },
  },
  {
    path: 'admin/secciones',
    component: SeccionesPagina,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'SUPER_ADMIN'] },
  },
  {
    path: 'admin/curriculos',
    component: CurriculosPagina,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'SUPER_ADMIN'] },
  },
  {
    path: 'admin/empleados',
    component: EmpleadosPagina,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'SUPER_ADMIN'] },
  },
  {
    path: 'admin/asignaciones',
    component: AsignacionesPagina,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'SUPER_ADMIN'] },
  },
  {
    path: 'admin/tarifas-actividades',
    component: TarifasActividadesPagina,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'SUPER_ADMIN'] },
  },

  // MODULO SECRETARIA
  {
    path: 'secretaria',
    component: DashboardSecretaria,
    canActivate: [authGuard],
    data: { roles: ['SECRETARIA', 'SUPER_ADMIN'] },
  },
  {
    path: 'secretaria/estudiantes',
    component: EstudiantesPagina,
    canActivate: [authGuard],
    data: { roles: ['SECRETARIA', 'SUPER_ADMIN'] },
  },
  {
    path: 'secretaria/inscripciones',
    component: InscripcionesPagina,
    canActivate: [authGuard],
    data: { roles: ['SECRETARIA', 'SUPER_ADMIN'] },
  },
  {
    path: 'secretaria/pagos',
    component: PagosPagina,
    canActivate: [authGuard],
    data: { roles: ['SECRETARIA', 'SUPER_ADMIN'] },
  },
  {
    path: 'secretaria/comprobantes',
    component: ComprobantesPagina,
    canActivate: [authGuard],
    data: { roles: ['SECRETARIA', 'SUPER_ADMIN'] },
  },
  {
    path: 'secretaria/solvencias',
    component: SolvenciasPagina,
    canActivate: [authGuard],
    data: { roles: ['SECRETARIA', 'SUPER_ADMIN'] },
  },

  // MODULO MAESTRO
  {
    path: 'maestro',
    component: DashboardMaestro,
    canActivate: [authGuard],
    data: { roles: ['MAESTRO', 'SUPER_ADMIN'] },
  },
  {
    path: 'maestro/cursos',
    component: MisCursosPagina,
    canActivate: [authGuard],
    data: { roles: ['MAESTRO', 'SUPER_ADMIN'] },
  },
  {
    path: 'maestro/asistencia',
    component: AsistenciaPagina,
    canActivate: [authGuard],
    data: { roles: ['MAESTRO', 'SUPER_ADMIN'] },
  },
  {
    path: 'maestro/actividades',
    component: ActividadesMaestroPagina,
    canActivate: [authGuard],
    data: { roles: ['MAESTRO', 'SUPER_ADMIN'] },
  },
  {
    path: 'maestro/notas',
    component: NotasPagina,
    canActivate: [authGuard],
    data: { roles: ['MAESTRO', 'SUPER_ADMIN'] },
  },

  // MODULO BIBLIOTECARIO
  {
    path: 'bibliotecario',
    component: DashboardBibliotecario,
    canActivate: [authGuard],
    data: { roles: ['BIBLIOTECARIO', 'SUPER_ADMIN'] },
  },
  {
    path: 'bibliotecario/libros',
    component: LibrosPagina,
    canActivate: [authGuard],
    data: { roles: ['BIBLIOTECARIO', 'SUPER_ADMIN'] },
  },
  {
    path: 'bibliotecario/prestamos',
    component: PrestamosPagina,
    canActivate: [authGuard],
    data: { roles: ['BIBLIOTECARIO', 'SUPER_ADMIN'] },
  },
  {
    path: 'bibliotecario/devoluciones',
    component: DevolucionesPagina,
    canActivate: [authGuard],
    data: { roles: ['BIBLIOTECARIO', 'SUPER_ADMIN'] },
  },

  // MODULO REPORTES
  {
    path: 'reportes',
    component: PanelReportes,
    canActivate: [authGuard],
    data: { roles: ['SECRETARIA', 'ADMIN', 'BIBLIOTECARIO', 'SUPER_ADMIN'] },
  },
  {
    path: 'reportes/solventes',
    component: SolventesPagina,
    canActivate: [authGuard],
    data: { roles: ['SECRETARIA', 'ADMIN', 'SUPER_ADMIN'] },
  },
  {
    path: 'reportes/historial-pagos',
    component: HistorialPagosPagina,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'SUPER_ADMIN'] },
  },
  {
    path: 'reportes/ingresos',
    component: IngresosPagina,
    canActivate: [authGuard],
    data: { roles: ['SUPER_ADMIN'] },
  },
  {
    path: 'reportes/rendimiento',
    component: RendimientoPagina,
    canActivate: [authGuard],
    data: { roles: ['ADMIN', 'SUPER_ADMIN'] },
  },
  {
    path: 'reportes/mora',
    component: MoraPagina,
    canActivate: [authGuard],
    data: { roles: ['BIBLIOTECARIO', 'ADMIN', 'SUPER_ADMIN'] },
  },

  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full',
  },
  {
    path: '**',
    redirectTo: 'login',
  },
];
