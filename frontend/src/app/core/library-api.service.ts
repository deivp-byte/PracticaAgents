import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from './api-config';
import { Libro, LibroInput, Prestatario, PrestatarioInput, Prestamo, PrestamoInput } from './models';

@Injectable({ providedIn: 'root' })
export class LibraryApiService {
  private readonly http = inject(HttpClient);

  listBooks(): Observable<Libro[]> {
    return this.http.get<Libro[]>(`${API_BASE_URL}/libros`);
  }

  getBook(id: number): Observable<Libro> {
    return this.http.get<Libro>(`${API_BASE_URL}/libros/${id}`);
  }

  createBook(input: LibroInput): Observable<Libro> {
    return this.http.post<Libro>(`${API_BASE_URL}/libros`, input);
  }

  updateBook(id: number, input: LibroInput): Observable<Libro> {
    return this.http.put<Libro>(`${API_BASE_URL}/libros/${id}`, input);
  }

  deleteBook(id: number): Observable<void> {
    return this.http.delete<void>(`${API_BASE_URL}/libros/${id}`);
  }

  listBorrowers(): Observable<Prestatario[]> {
    return this.http.get<Prestatario[]>(`${API_BASE_URL}/prestatarios`);
  }

  getBorrower(id: number): Observable<Prestatario> {
    return this.http.get<Prestatario>(`${API_BASE_URL}/prestatarios/${id}`);
  }

  createBorrower(input: PrestatarioInput): Observable<Prestatario> {
    return this.http.post<Prestatario>(`${API_BASE_URL}/prestatarios`, input);
  }

  updateBorrower(id: number, input: PrestatarioInput): Observable<Prestatario> {
    return this.http.put<Prestatario>(`${API_BASE_URL}/prestatarios/${id}`, input);
  }

  deleteBorrower(id: number): Observable<void> {
    return this.http.delete<void>(`${API_BASE_URL}/prestatarios/${id}`);
  }

  listLoans(): Observable<Prestamo[]> {
    return this.http.get<Prestamo[]>(`${API_BASE_URL}/prestamos`);
  }

  getLoan(id: number): Observable<Prestamo> {
    return this.http.get<Prestamo>(`${API_BASE_URL}/prestamos/${id}`);
  }

  createLoan(input: PrestamoInput): Observable<Prestamo> {
    return this.http.post<Prestamo>(`${API_BASE_URL}/prestamos`, input);
  }

  returnLoan(id: number): Observable<Prestamo> {
    return this.http.post<Prestamo>(`${API_BASE_URL}/prestamos/${id}/devolucion`, null);
  }
}
