import { expect, test } from '@playwright/test';

const uniqueIsbn = (): string => `${String(Date.now()).slice(-12)}1`;
const uniqueEmail = (): string => `e2e-${Date.now()}@example.test`;

test('books can be created, read, updated and deleted', async ({ page }) => {
  const title = `E2E Book ${Date.now()}`;
  await page.goto('/libros');
  await expect(page.getByRole('heading', { name: 'Catálogo de libros' })).toBeVisible();
  await page.getByLabel('ISBN').fill(uniqueIsbn());
  await page.getByLabel('Título').fill(title);
  await page.getByLabel('Autor').fill('Autor de prueba');
  await page.getByLabel('Año de publicación').fill('2020');
  await page.getByRole('button', { name: 'Crear libro' }).click();
  await expect(page.getByRole('status')).toContainText('Libro creado');

  const row = page.getByRole('row').filter({ hasText: title });
  await expect(row).toBeVisible();
  await row.getByRole('button', { name: 'Detalles' }).click();
  await expect(page.getByRole('heading', { name: 'Detalle del libro' })).toBeVisible();
  await expect(page.getByText(title, { exact: true }).last()).toBeVisible();
  await row.getByRole('button', { name: 'Editar' }).click();
  await page.getByLabel('Título').fill(`${title} actualizado`);
  await page.getByRole('button', { name: 'Guardar cambios' }).click();
  await expect(page.getByRole('status')).toContainText('Libro actualizado');

  const updatedRow = page.getByRole('row').filter({ hasText: `${title} actualizado` });
  page.once('dialog', (dialog) => dialog.accept());
  await updatedRow.getByRole('button', { name: 'Eliminar' }).click();
  await expect(updatedRow).toHaveCount(0);
});

test('borrowers can be created, read, updated and deleted', async ({ page }) => {
  const email = uniqueEmail();
  const name = `E2E Borrower ${Date.now()}`;
  await page.goto('/prestatarios');
  await expect(page.getByRole('heading', { name: 'Prestatarios', exact: true })).toBeVisible();
  await page.getByLabel('Nombre completo').fill(name);
  await page.getByLabel('Correo electrónico').fill(email);
  await page.getByRole('button', { name: 'Crear prestatario' }).click();
  await expect(page.getByRole('status')).toContainText('Prestatario creado');

  const row = page.getByRole('row').filter({ hasText: email });
  await expect(row).toBeVisible();
  await row.getByRole('button', { name: 'Detalles' }).click();
  await expect(page.getByRole('heading', { name: 'Detalle del prestatario' })).toBeVisible();
  await row.getByRole('button', { name: 'Editar' }).click();
  await page.getByLabel('Nombre completo').fill(`${name} actualizado`);
  await page.getByRole('button', { name: 'Guardar cambios' }).click();
  await expect(page.getByRole('status')).toContainText('Prestatario actualizado');

  const updatedRow = page.getByRole('row').filter({ hasText: email });
  page.once('dialog', (dialog) => dialog.accept());
  await updatedRow.getByRole('button', { name: 'Eliminar' }).click();
  await expect(updatedRow).toHaveCount(0);
});

test('loans persist, return, and expose repeated-return conflicts', async ({ page, context }) => {
  const title = `E2E Loan Book ${Date.now()}`;
  const borrowerName = `E2E Loan Borrower ${Date.now()}`;
  const isbn = uniqueIsbn();
  const email = uniqueEmail();
  await page.goto('/libros');
  await page.getByLabel('ISBN').fill(isbn);
  await page.getByLabel('Título').fill(title);
  await page.getByLabel('Autor').fill('Autora de prueba');
  await page.getByLabel('Año de publicación').fill('2021');
  await page.getByRole('button', { name: 'Crear libro' }).click();
  await expect(page.getByRole('status')).toContainText('Libro creado');
  const bookRow = page.getByRole('row').filter({ hasText: title });

  await page.goto('/prestatarios');
  await page.getByLabel('Nombre completo').fill(borrowerName);
  await page.getByLabel('Correo electrónico').fill(email);
  await page.getByRole('button', { name: 'Crear prestatario' }).click();
  await expect(page.getByRole('status')).toContainText('Prestatario creado');

  await page.goto('/prestamos');
  await page.getByLabel('Libro').selectOption({ label: `${title} — ${isbn}` });
  await page.getByLabel('Prestatario').selectOption({ label: `${borrowerName} — ${email}` });
  await page.getByRole('button', { name: 'Registrar préstamo' }).click();
  await expect(page.getByRole('status')).toContainText('Préstamo registrado');
  const loanRow = page.getByRole('row').filter({ hasText: title });
  await expect(loanRow).toContainText(borrowerName);
  await loanRow.getByRole('button', { name: 'Detalles' }).click();
  await expect(page.getByRole('heading', { name: /Detalle del préstamo/ })).toBeVisible();

  await page.getByLabel('Libro').selectOption({ label: `${title} — ${isbn}` });
  await page.getByLabel('Prestatario').selectOption({ label: `${borrowerName} — ${email}` });
  await page.getByRole('button', { name: 'Registrar préstamo' }).click();
  await expect(page.getByRole('alert')).toContainText('El libro ya tiene un préstamo activo');
  await expect(page.getByRole('row').filter({ hasText: title })).toHaveCount(1);

  const stalePage = await context.newPage();
  await stalePage.goto('/prestamos');
  const staleRow = stalePage.getByRole('row').filter({ hasText: title });
  await expect(staleRow.getByRole('button', { name: 'Registrar devolución' })).toBeVisible();

  await loanRow.getByRole('button', { name: 'Registrar devolución' }).click();
  await expect(page.getByRole('status')).toContainText('Devolución registrada');
  await expect(loanRow).toContainText('Devuelto');
  await staleRow.getByRole('button', { name: 'Registrar devolución' }).click();
  await expect(stalePage.getByRole('alert')).toContainText('El préstamo ya ha sido devuelto');
  await expect(staleRow).toContainText('Activo');

  await page.goto('/libros');
  page.once('dialog', (dialog) => dialog.accept());
  await bookRow.getByRole('button', { name: 'Eliminar' }).click();
  await expect(page.getByRole('alert')).toContainText('historial de préstamos');
  await expect(bookRow).toBeVisible();
  await stalePage.close();
});
