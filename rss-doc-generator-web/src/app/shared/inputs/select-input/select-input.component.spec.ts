import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { vi } from 'vitest';
import { SelectOption } from '../models/select-option.model';
import { SelectInputComponent } from './select-input.component';

describe('SelectInputComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SelectInputComponent],
    }).compileComponents();
  });

  it('should render label, handle selectionChange/blur, and show hint or errors', () => {
    const options: SelectOption<string>[] = [
      { value: 'DOCX', label: 'Word (.docx)' },
      { value: 'PDF', label: 'PDF (.pdf)' },
    ];

    const fixture = TestBed.createComponent(SelectInputComponent<string>);
    const touchSpy = vi.fn();
    fixture.componentInstance.touch.subscribe(touchSpy);
    fixture.componentRef.setInput('label', 'Formato');
    fixture.componentRef.setInput('options', options);
    fixture.componentRef.setInput('value', 'DOCX');
    fixture.componentRef.setInput('hint', 'Escolha o formato');
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    expect(host.textContent).toContain('Formato');
    expect(host.textContent).toContain('Escolha o formato');

    const matSelect = fixture.debugElement.query(By.css('mat-select'));
    matSelect.triggerEventHandler('selectionChange', { value: 'PDF' });
    matSelect.triggerEventHandler('closed', undefined);
    fixture.detectChanges();

    expect(fixture.componentInstance.value()).toBe('PDF');
    expect(touchSpy).toHaveBeenCalledTimes(1);

    fixture.componentRef.setInput('invalid', true);
    fixture.componentRef.setInput('touched', true);
    fixture.componentRef.setInput('errors', [{ kind: 'required', message: 'Campo obrigatório.' }]);
    fixture.detectChanges();
    fixture.detectChanges();

    expect(host.textContent).toContain('Campo obrigatório.');
  });
});
