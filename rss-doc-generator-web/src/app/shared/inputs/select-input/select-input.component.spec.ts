import { TestBed } from '@angular/core/testing';
import { SelectOption } from '../models/select-option.model';
import { SelectInputComponent } from './select-input.component';

describe('SelectInputComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SelectInputComponent],
    }).compileComponents();
  });

  it('should render label and bind selected option value', () => {
    const options: SelectOption<string>[] = [
      { value: 'DOCX', label: 'Word (.docx)' },
      { value: 'PDF', label: 'PDF (.pdf)' },
    ];

    const fixture = TestBed.createComponent(SelectInputComponent<string>);
    fixture.componentRef.setInput('label', 'Formato');
    fixture.componentRef.setInput('options', options);
    fixture.componentRef.setInput('value', 'DOCX');
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    expect(host.textContent).toContain('Formato');
    expect(fixture.componentInstance.value()).toBe('DOCX');
  });
});
