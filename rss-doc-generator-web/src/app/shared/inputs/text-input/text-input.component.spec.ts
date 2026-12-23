import { TestBed } from '@angular/core/testing';
import { vi } from 'vitest';
import { TextInputComponent } from './text-input.component';

describe('TextInputComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TextInputComponent],
    }).compileComponents();
  });

  it('should render label, sync value on input, and emit touch on blur', () => {
    const fixture = TestBed.createComponent(TextInputComponent);
    const touchSpy = vi.fn();
    fixture.componentInstance.touch.subscribe(touchSpy);
    fixture.componentRef.setInput('label', 'Nome do template');
    fixture.componentRef.setInput('placeholder', 'Ex.: Contrato Padrão');
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    expect(host.textContent).toContain('Nome do template');

    const input = host.querySelector('input');
    expect(input).toBeTruthy();
    expect(input?.getAttribute('placeholder')).toBeNull();
    if (input) {
      input.dispatchEvent(new Event('focus'));
      fixture.detectChanges();
      expect(input.getAttribute('placeholder')).toBe('Ex.: Contrato Padrão');

      input.value = 'Contrato';
      input.dispatchEvent(new Event('input'));
      input.dispatchEvent(new Event('blur'));
      fixture.detectChanges();
    }

    expect(fixture.componentInstance.value()).toBe('Contrato');
    expect(touchSpy).toHaveBeenCalledTimes(1);

    fixture.componentRef.setInput('prefixIcon', 'badge');
    fixture.componentRef.setInput('hint', 'Informe um nome');
    fixture.componentRef.setInput('invalid', true);
    fixture.componentRef.setInput('touched', true);
    fixture.componentRef.setInput('errors', [{ kind: 'required', message: 'Nome obrigatório.' }]);
    fixture.detectChanges();
    fixture.detectChanges();
    expect(host.textContent).toContain('Nome obrigatório.');
  });
});
