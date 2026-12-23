import { TestBed } from '@angular/core/testing';
import { vi } from 'vitest';
import { TextareaInputComponent } from './textarea-input.component';

describe('TextareaInputComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TextareaInputComponent],
    }).compileComponents();
  });

  it('should render label, update value on input, and emit touch on blur', () => {
    const fixture = TestBed.createComponent(TextareaInputComponent);
    const touchSpy = vi.fn();
    fixture.componentInstance.touch.subscribe(touchSpy);
    fixture.componentRef.setInput('label', 'Descrição');
    fixture.componentRef.setInput('placeholder', 'Descreva o template...');
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    expect(host.textContent).toContain('Descrição');

    const textarea = host.querySelector('textarea');
    expect(textarea).toBeTruthy();
    expect(textarea?.getAttribute('placeholder')).toBeNull();
    if (textarea) {
      textarea.dispatchEvent(new Event('focus'));
      fixture.detectChanges();
      expect(textarea.getAttribute('placeholder')).toBe('Descreva o template...');

      textarea.value = 'Texto de descrição';
      textarea.dispatchEvent(new Event('input'));
      textarea.dispatchEvent(new Event('blur'));
      fixture.detectChanges();
    }

    expect(fixture.componentInstance.value()).toBe('Texto de descrição');
    expect(touchSpy).toHaveBeenCalledTimes(1);

    fixture.componentRef.setInput('hint', 'Máximo 500 caracteres');
    fixture.componentRef.setInput('invalid', true);
    fixture.componentRef.setInput('touched', true);
    fixture.componentRef.setInput('errors', [{ kind: 'maxLength', message: 'Texto muito longo.' }]);
    fixture.detectChanges();
    fixture.detectChanges();
    expect(host.textContent).toContain('Texto muito longo.');
  });
});
