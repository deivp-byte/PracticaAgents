export interface Libro {
  id: number;
  isbn: string;
  titulo: string;
  autor: string;
  anioPublicacion: number;
  editorial: string | null;
}

export interface LibroInput {
  isbn: string;
  titulo: string;
  autor: string;
  anioPublicacion: number;
  editorial?: string;
}

export interface Prestatario {
  id: number;
  nombreCompleto: string;
  correo: string;
}

export interface PrestatarioInput {
  nombreCompleto: string;
  correo: string;
}

export interface Prestamo {
  id: number;
  libro: Libro;
  prestatario: Prestatario;
  fechaPrestamo: string;
  fechaDevolucion: string | null;
}

export interface PrestamoInput {
  libroId: number;
  prestatarioId: number;
}
