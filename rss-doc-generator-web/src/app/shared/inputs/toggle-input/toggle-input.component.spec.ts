import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { vi } from 'vitest';
import { ToggleInputComponent } from './toggle-input.component';

describe('ToggleInputComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ToggleInputComponent],
    }).compileComponents();
  });

  it('should render label, update checked on change, and emit touch on blur', () => {
    const fixture = TestBed.createComponent(ToggleInputComponent);
    const touchSpy = vi.fn();
    fixture.componentInstance.touch.subscribe(touchSpy);
    fixture.componentRef.setInput('label', 'Armazenar cópia');
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    expect(host.textContent).toContain('Armazenar cópia');

    const toggle = fixture.debugElement.query(By.css('mat-slide-toggle'));
    toggle.triggerEventHandler('change', { checked: true });
    toggle.triggerEventHandler('blur', {});
    fixture.detectChanges();

    expect(fixture.componentInstance.checked()).toBe(true);
    expect(touchSpy).toHaveBeenCalledTimes(1);
  });
});
