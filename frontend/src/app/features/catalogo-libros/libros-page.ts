import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { ApiFailure, toApiFailure } from '../../core/api-error';
import { LibraryApiService } from '../../core/library-api.service';
import { Libro, LibroInput } from '../../core/models';

const blankBook = (): LibroInput => ({
  isbn: '',
  titulo: '',
  autor: '',
  anioPublicacion: new Date().getFullYear(),
  editorial: '',
});

@Component({
  imports: [FormsModule],
  selector: 'app-libros-page',
  templateUrl: './libros-page.html',
})
export class LibrosPage implements OnInit {
  private readonly api = inject(LibraryApiService);
  private readonly changeDetector = inject(ChangeDetectorRef);

  books: Libro[] = [];
  draft = blankBook();
  editingId: number | null = null;
  selectedBook: Libro | null = null;
  loadingDetails = false;
  loading = true;
  loadFailed = false;
  saving = false;
  failure: ApiFailure | null = null;
  notice = '';

  ngOnInit(): void {
    this.loadBooks();
  }

  loadBooks(): void {
    this.loading = true;
    this.loadFailed = false;
    this.failure = null;
    this.api.listBooks().subscribe({
      next: (books) => {
        this.books = books;
        this.loading = false;
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.failure = toApiFailure(error);
        this.loading = false;
        this.loadFailed = true;
        this.changeDetector.markForCheck();
      },
    });
  }

  save(form: NgForm): void {
    if (form.invalid || this.saving) return;
    this.saving = true;
    this.failure = null;
    this.notice = '';
    const input: LibroInput = {
      ...this.draft,
      isbn: this.draft.isbn.trim(),
      titulo: this.draft.titulo.trim(),
      autor: this.draft.autor.trim(),
      editorial: this.draft.editorial?.trim() || undefined,
    };
    const request = this.editingId === null
      ? this.api.createBook(input)
      : this.api.updateBook(this.editingId, input);
    request.subscribe({
      next: (book) => {
        this.notice = this.editingId === null ? 'Libro creado correctamente.' : 'Libro actualizado correctamente.';
        this.resetForm(form);
        this.books = this.books.filter((item) => item.id !== book.id).concat(book);
        this.saving = false;
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.failure = toApiFailure(error);
        this.saving = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  edit(book: Libro): void {
    this.editingId = book.id;
    this.draft = {
      isbn: book.isbn,
      titulo: book.titulo,
      autor: book.autor,
      anioPublicacion: book.anioPublicacion,
      editorial: book.editorial ?? '',
    };
    this.failure = null;
    this.notice = '';
  }

  resetForm(form?: NgForm): void {
    this.editingId = null;
    this.draft = blankBook();
    form?.resetForm(this.draft);
    this.failure = null;
  }

  showDetails(id: number): void {
    this.selectedBook = null;
    this.failure = null;
    this.loadingDetails = true;
    this.api.getBook(id).subscribe({
      next: (book) => {
        this.selectedBook = book;
        this.loadingDetails = false;
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.failure = toApiFailure(error);
        this.loadingDetails = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  delete(book: Libro): void {
    const accepted = window.confirm(
      `¿Eliminar «${book.titulo}»? La API rechazará el borrado si tiene cualquier préstamo asociado.`,
    );
    if (!accepted) return;
    this.failure = null;
    this.notice = '';
    this.api.deleteBook(book.id).subscribe({
      next: () => {
        this.books = this.books.filter((item) => item.id !== book.id);
        this.notice = 'Libro eliminado correctamente.';
        if (this.selectedBook?.id === book.id) this.selectedBook = null;
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.failure = toApiFailure(error);
        this.changeDetector.markForCheck();
      },
    });
  }
}
