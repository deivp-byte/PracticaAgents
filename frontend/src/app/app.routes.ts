import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: 'libros', loadComponent: () => import('./features/catalogo-libros/libros-page').then((page) => page.LibrosPage) },
  { path: 'prestatarios', loadComponent: () => import('./features/prestatarios/prestatarios-page').then((page) => page.PrestatariosPage) },
  { path: 'prestamos', loadComponent: () => import('./features/prestamos/prestamos-page').then((page) => page.PrestamosPage) },
  { path: '', pathMatch: 'full', redirectTo: 'libros' },
  { path: '**', redirectTo: 'libros' },
];
