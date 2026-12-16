import { TestBed } from '@angular/core/testing';
import { ToggleInputComponent } from './toggle-input.component';

describe('ToggleInputComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ToggleInputComponent],
    }).compileComponents();
  });

  it('should render label and reflect checked model state', () => {
    const fixture = TestBed.createComponent(ToggleInputComponent);
    fixture.componentRef.setInput('label', 'Armazenar cópia');
    fixture.componentInstance.checked.set(true);
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    expect(host.textContent).toContain('Armazenar cópia');
    expect(fixture.componentInstance.checked()).toBe(true);
  });
});
