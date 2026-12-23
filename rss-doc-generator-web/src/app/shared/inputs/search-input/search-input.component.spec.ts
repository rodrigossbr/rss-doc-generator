import { TestBed } from '@angular/core/testing';
import { vi } from 'vitest';
import { SearchInputComponent } from './search-input.component';

describe('SearchInputComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SearchInputComponent],
    }).compileComponents();
  });

  it('should render label, sync input, handle blur/enter, clear value, and emit submitted', () => {
    const fixture = TestBed.createComponent(SearchInputComponent);
    const submittedSpy = vi.fn();
    const touchSpy = vi.fn();
    fixture.componentInstance.submitted.subscribe(submittedSpy);
    fixture.componentInstance.touch.subscribe(touchSpy);
    fixture.componentRef.setInput('label', 'Buscar template');
    fixture.componentRef.setInput('placeholder', 'Digite o nome...');
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    expect(host.textContent).toContain('Buscar template');

    const input = host.querySelector('input');
    expect(input).toBeTruthy();
    expect(input?.getAttribute('placeholder')).toBeNull();
    if (input) {
      input.dispatchEvent(new Event('focus'));
      fixture.detectChanges();
      expect(input.getAttribute('placeholder')).toBe('Digite o nome...');

      input.value = 'contrato';
      input.dispatchEvent(new Event('input'));
      input.dispatchEvent(new Event('blur'));
      input.dispatchEvent(new KeyboardEvent('keyup', { key: 'Enter' }));
    }
    fixture.detectChanges();

    expect(fixture.componentInstance.value()).toBe('contrato');
    expect(touchSpy).toHaveBeenCalledTimes(1);
    expect(submittedSpy).toHaveBeenCalledTimes(1);

    const clearBtn = host.querySelector('button');
    clearBtn?.click();
    fixture.detectChanges();

    expect(fixture.componentInstance.value()).toBe('');
    expect(submittedSpy).toHaveBeenCalledTimes(2);
  });
});
