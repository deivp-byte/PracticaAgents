import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([])],
    }).compileComponents();
  });

  it('renders keyboard-accessible navigation for each library capability', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const links = fixture.nativeElement.querySelectorAll('nav a') as NodeListOf<HTMLAnchorElement>;
    expect([...links].map((link) => link.textContent?.trim())).toEqual([
      'Libros',
      'Prestatarios',
      'Préstamos',
    ]);
    expect(fixture.nativeElement.querySelector('main')).toBeTruthy();
  });
});
