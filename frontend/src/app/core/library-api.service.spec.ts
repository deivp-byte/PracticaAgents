import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { LibraryApiService } from './library-api.service';

describe('LibraryApiService', () => {
  let api: LibraryApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(LibraryApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('uses the approved books REST paths and verbs', () => {
    api.listBooks().subscribe();
    http.expectOne({ method: 'GET', url: '/api/libros' }).flush([]);

    api.createBook({ isbn: '9781234567890', titulo: 'Libro', autor: 'Autora', anioPublicacion: 2020 })
      .subscribe();
    http.expectOne({ method: 'POST', url: '/api/libros' }).flush({});

    api.updateBook(4, { isbn: '9781234567890', titulo: 'Actualizado', autor: 'Autora', anioPublicacion: 2020 })
      .subscribe();
    http.expectOne({ method: 'PUT', url: '/api/libros/4' }).flush({});

    api.deleteBook(4).subscribe();
    http.expectOne({ method: 'DELETE', url: '/api/libros/4' }).flush(null);
  });

  it('posts the approved loan references and uses the return action endpoint', () => {
    api.listLoans().subscribe();
    http.expectOne({ method: 'GET', url: '/api/prestamos' }).flush([]);

    api.getLoan(11).subscribe();
    http.expectOne({ method: 'GET', url: '/api/prestamos/11' }).flush({});

    api.createLoan({ libroId: 7, prestatarioId: 9 }).subscribe();
    const creation = http.expectOne({ method: 'POST', url: '/api/prestamos' });
    expect(creation.request.body).toEqual({ libroId: 7, prestatarioId: 9 });
    creation.flush({});

    api.returnLoan(12).subscribe();
    const returned = http.expectOne({ method: 'POST', url: '/api/prestamos/12/devolucion' });
    expect(returned.request.body).toBeNull();
    returned.flush({});
  });

  it('uses the approved borrower CRUD paths', () => {
    api.listBorrowers().subscribe();
    http.expectOne({ method: 'GET', url: '/api/prestatarios' }).flush([]);

    api.getBorrower(5).subscribe();
    http.expectOne({ method: 'GET', url: '/api/prestatarios/5' }).flush({});

    api.createBorrower({ nombreCompleto: 'Persona', correo: 'persona@example.test' }).subscribe();
    http.expectOne({ method: 'POST', url: '/api/prestatarios' }).flush({});

    api.updateBorrower(5, { nombreCompleto: 'Persona editada', correo: 'persona@example.test' }).subscribe();
    http.expectOne({ method: 'PUT', url: '/api/prestatarios/5' }).flush({});

    api.deleteBorrower(5).subscribe();
    http.expectOne({ method: 'DELETE', url: '/api/prestatarios/5' }).flush(null);
  });
});
