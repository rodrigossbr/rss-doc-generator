import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { vi } from 'vitest';
import { ActionButtonComponent } from './action-button.component';

describe('ActionButtonComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ActionButtonComponent],
    }).compileComponents();
  });

  it('should render text, icon, and semantic color class', () => {
    const fixture = TestBed.createComponent(ActionButtonComponent);
    fixture.componentRef.setInput('text', 'Excluir');
    fixture.componentRef.setInput('color', 'warn');
    fixture.componentRef.setInput('icon', 'delete');
    fixture.componentRef.setInput('tooltip', 'Remover item');
    fixture.detectChanges();

    const button = (fixture.nativeElement as HTMLElement).querySelector('button');
    expect(button).toBeTruthy();
    expect(button?.textContent).toContain('Excluir');
    expect(button?.textContent).toContain('delete');
    expect(button?.classList.contains('btn-warn')).toBe(true);

    fixture.componentRef.setInput('appearance', 'outlined');
    fixture.componentRef.setInput('icon', '');
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).querySelector('mat-icon')).toBeNull();
  });

  it('should emit clicked when enabled and suppress when disabled or loading', () => {
    const fixture = TestBed.createComponent(ActionButtonComponent);
    const clickSpy = vi.fn();
    fixture.componentInstance.clicked.subscribe(clickSpy);
    fixture.componentRef.setInput('text', 'Salvar');
    fixture.detectChanges();

    const button = (fixture.nativeElement as HTMLElement).querySelector('button');
    button?.click();
    expect(clickSpy).toHaveBeenCalledTimes(1);

    fixture.componentRef.setInput('disabled', true);
    fixture.detectChanges();
    button?.click();
    expect(clickSpy).toHaveBeenCalledTimes(1);

    fixture.componentRef.setInput('disabled', false);
    fixture.componentRef.setInput('loading', true);
    fixture.detectChanges();
    expect(button?.disabled).toBe(true);
    fixture.debugElement
      .query(By.css('button'))
      .triggerEventHandler('click', new MouseEvent('click'));
    expect(clickSpy).toHaveBeenCalledTimes(1);
  });
});
