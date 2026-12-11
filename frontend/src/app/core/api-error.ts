import { HttpErrorResponse } from '@angular/common/http';

export interface ApiFailure {
  message: string;
  field?: string;
}

interface ApiErrorBody {
  message?: unknown;
  field?: unknown;
}

export function toApiFailure(error: unknown): ApiFailure {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as ApiErrorBody | null;
    if (typeof body?.message === 'string') {
      return {
        message: body.message,
        ...(typeof body.field === 'string' ? { field: body.field } : {}),
      };
    }
    if (error.status === 0) {
      return { message: 'No se pudo conectar con la API. Comprueba que está en ejecución.' };
    }
    return { message: `La API respondió con el estado ${error.status}.` };
  }
  return { message: 'Ha ocurrido un error inesperado.' };
}
