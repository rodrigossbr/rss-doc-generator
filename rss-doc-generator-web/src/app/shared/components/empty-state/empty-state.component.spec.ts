import { TestBed } from '@angular/core/testing';
import { EmptyStateComponent } from './empty-state.component';

describe('EmptyStateComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EmptyStateComponent],
    }).compileComponents();
  });

  it('should display icon, title, and description', () => {
    const fixture = TestBed.createComponent(EmptyStateComponent);
    fixture.componentRef.setInput('icon', 'history');
    fixture.componentRef.setInput('title', 'Sem registros');
    fixture.componentRef.setInput('description', 'Nenhum documento encontrado.');
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('history');
    expect(text).toContain('Sem registros');
    expect(text).toContain('Nenhum documento encontrado.');
  });
});
