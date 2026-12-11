import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { ApiFailure, toApiFailure } from '../../core/api-error';
import { LibraryApiService } from '../../core/library-api.service';
import { Libro, Prestatario, Prestamo, PrestamoInput } from '../../core/models';

@Component({
  imports: [FormsModule],
  selector: 'app-prestamos-page',
  templateUrl: './prestamos-page.html',
})
export class PrestamosPage implements OnInit {
  private readonly api = inject(LibraryApiService);
  private readonly changeDetector = inject(ChangeDetectorRef);

  loans: Prestamo[] = [];
  books: Libro[] = [];
  borrowers: Prestatario[] = [];
  selectedLoan: Prestamo | null = null;
  loadingDetails = false;
  returningId: number | null = null;
  libroId = '';
  prestatarioId = '';
  loading = true;
  loadFailed = false;
  saving = false;
  failure: ApiFailure | null = null;
  notice = '';

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.loading = true;
    this.loadFailed = false;
    this.failure = null;
    forkJoin({
      books: this.api.listBooks(),
      borrowers: this.api.listBorrowers(),
      loans: this.api.listLoans(),
    }).subscribe({
      next: ({ books, borrowers, loans }) => {
        this.books = books;
        this.borrowers = borrowers;
        this.loans = loans;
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

  create(form: NgForm): void {
    if (form.invalid || this.saving) return;
    this.saving = true;
    this.failure = null;
    this.notice = '';
    const input: PrestamoInput = {
      libroId: Number(this.libroId),
      prestatarioId: Number(this.prestatarioId),
    };
    this.api.createLoan(input).subscribe({
      next: (loan) => {
        this.loans = [loan, ...this.loans];
        this.selectedLoan = null;
        this.notice = 'Préstamo registrado correctamente.';
        this.libroId = '';
        this.prestatarioId = '';
        form.resetForm();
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

  returnLoan(loan: Prestamo): void {
    if (this.returningId !== null) return;
    this.failure = null;
    this.notice = '';
    this.returningId = loan.id;
    this.api.returnLoan(loan.id).subscribe({
      next: (returned) => {
        this.loans = this.loans.map((item) => item.id === returned.id ? returned : item);
        if (this.selectedLoan?.id === returned.id) this.selectedLoan = returned;
        this.notice = 'Devolución registrada; el préstamo permanece en el historial.';
        this.returningId = null;
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.failure = toApiFailure(error);
        this.returningId = null;
        this.changeDetector.markForCheck();
      },
    });
  }

  showDetails(id: number): void {
    this.failure = null;
    this.loadingDetails = true;
    this.api.getLoan(id).subscribe({
      next: (loan) => {
        this.selectedLoan = loan;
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
}
