import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { vi } from 'vitest';
import { IconButtonComponent } from './icon-button.component';

describe('IconButtonComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [IconButtonComponent],
    }).compileComponents();
  });

  it('should render icon, color class, and aria-label from tooltip', () => {
    const fixture = TestBed.createComponent(IconButtonComponent);
    fixture.componentRef.setInput('icon', 'delete_outline');
    fixture.componentRef.setInput('color', 'warn');
    fixture.componentRef.setInput('tooltip', 'Excluir item');
    fixture.detectChanges();

    const button = (fixture.nativeElement as HTMLElement).querySelector('button');
    expect(button?.textContent).toContain('delete_outline');
    expect(button?.classList.contains('icon-btn-warn')).toBe(true);
    expect(button?.getAttribute('aria-label')).toBe('Excluir item');
  });

  it('should emit clicked when enabled and ignore clicks when disabled', () => {
    const fixture = TestBed.createComponent(IconButtonComponent);
    const clickSpy = vi.fn();
    fixture.componentInstance.clicked.subscribe(clickSpy);
    fixture.componentRef.setInput('icon', 'download');
    fixture.detectChanges();

    const button = (fixture.nativeElement as HTMLElement).querySelector('button');
    button?.click();
    expect(clickSpy).toHaveBeenCalledTimes(1);

    fixture.componentRef.setInput('disabled', true);
    fixture.detectChanges();
    fixture.debugElement
      .query(By.css('button'))
      .triggerEventHandler('click', new MouseEvent('click'));
    expect(clickSpy).toHaveBeenCalledTimes(1);
  });
});
