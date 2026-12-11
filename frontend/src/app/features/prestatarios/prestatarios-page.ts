import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { ApiFailure, toApiFailure } from '../../core/api-error';
import { LibraryApiService } from '../../core/library-api.service';
import { Prestatario, PrestatarioInput } from '../../core/models';

const blankBorrower = (): PrestatarioInput => ({ nombreCompleto: '', correo: '' });

@Component({
  imports: [FormsModule],
  selector: 'app-prestatarios-page',
  templateUrl: './prestatarios-page.html',
})
export class PrestatariosPage implements OnInit {
  private readonly api = inject(LibraryApiService);
  private readonly changeDetector = inject(ChangeDetectorRef);

  borrowers: Prestatario[] = [];
  draft = blankBorrower();
  editingId: number | null = null;
  selectedBorrower: Prestatario | null = null;
  loadingDetails = false;
  loading = true;
  loadFailed = false;
  saving = false;
  failure: ApiFailure | null = null;
  notice = '';

  ngOnInit(): void {
    this.loadBorrowers();
  }

  loadBorrowers(): void {
    this.loading = true;
    this.loadFailed = false;
    this.failure = null;
    this.api.listBorrowers().subscribe({
      next: (borrowers) => {
        this.borrowers = borrowers;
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
    const input: PrestatarioInput = {
      nombreCompleto: this.draft.nombreCompleto.trim(),
      correo: this.draft.correo.trim().toLowerCase(),
    };
    const request = this.editingId === null
      ? this.api.createBorrower(input)
      : this.api.updateBorrower(this.editingId, input);
    request.subscribe({
      next: (borrower) => {
        this.notice = this.editingId === null
          ? 'Prestatario creado correctamente.'
          : 'Prestatario actualizado correctamente.';
        this.resetForm(form);
        this.borrowers = this.borrowers.filter((item) => item.id !== borrower.id).concat(borrower);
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

  edit(borrower: Prestatario): void {
    this.editingId = borrower.id;
    this.draft = { nombreCompleto: borrower.nombreCompleto, correo: borrower.correo };
    this.failure = null;
    this.notice = '';
  }

  resetForm(form?: NgForm): void {
    this.editingId = null;
    this.draft = blankBorrower();
    form?.resetForm(this.draft);
    this.failure = null;
  }

  showDetails(id: number): void {
    this.selectedBorrower = null;
    this.failure = null;
    this.loadingDetails = true;
    this.api.getBorrower(id).subscribe({
      next: (borrower) => {
        this.selectedBorrower = borrower;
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

  delete(borrower: Prestatario): void {
    const accepted = window.confirm(
      `¿Eliminar a «${borrower.nombreCompleto}»? La API rechazará el borrado si tiene cualquier préstamo asociado.`,
    );
    if (!accepted) return;
    this.failure = null;
    this.notice = '';
    this.api.deleteBorrower(borrower.id).subscribe({
      next: () => {
        this.borrowers = this.borrowers.filter((item) => item.id !== borrower.id);
        this.notice = 'Prestatario eliminado correctamente.';
        if (this.selectedBorrower?.id === borrower.id) this.selectedBorrower = null;
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.failure = toApiFailure(error);
        this.changeDetector.markForCheck();
      },
    });
  }
}
