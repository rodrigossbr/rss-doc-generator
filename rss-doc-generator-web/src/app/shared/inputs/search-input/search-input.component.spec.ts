import { TestBed } from '@angular/core/testing';
import { vi } from 'vitest';
import { SearchInputComponent } from './search-input.component';

describe('SearchInputComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SearchInputComponent],
    }).compileComponents();
  });

  it('should render label, clear value via FormValueControl model, and emit submitted', () => {
    const fixture = TestBed.createComponent(SearchInputComponent);
    const submittedSpy = vi.fn();
    fixture.componentInstance.submitted.subscribe(submittedSpy);
    fixture.componentRef.setInput('label', 'Buscar template');
    fixture.componentInstance.value.set('contrato');
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    expect(host.textContent).toContain('Buscar template');

    const clearBtn = host.querySelector('button');
    clearBtn?.click();
    fixture.detectChanges();

    expect(fixture.componentInstance.value()).toBe('');
    expect(submittedSpy).toHaveBeenCalledTimes(1);
  });
});
