import { HttpErrorResponse } from '@angular/common/http';
import { toApiFailure } from './api-error';

describe('toApiFailure', () => {
  it('preserves the approved validation field and message', () => {
    const error = new HttpErrorResponse({
      status: 400,
      error: { field: 'isbn', message: 'El ISBN no tiene un formato válido' },
    });

    expect(toApiFailure(error)).toEqual({
      field: 'isbn',
      message: 'El ISBN no tiene un formato válido',
    });
  });

  it('explains unavailable API connections', () => {
    expect(toApiFailure(new HttpErrorResponse({ status: 0 })).message)
      .toContain('No se pudo conectar con la API');
  });
});
