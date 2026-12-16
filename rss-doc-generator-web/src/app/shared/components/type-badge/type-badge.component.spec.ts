import { TestBed } from '@angular/core/testing';
import { TypeBadgeComponent } from './type-badge.component';

describe('TypeBadgeComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TypeBadgeComponent],
    }).compileComponents();
  });

  it('should render document type text and lowercase css class', () => {
    const fixture = TestBed.createComponent(TypeBadgeComponent);
    fixture.componentRef.setInput('type', 'PDF');
    fixture.detectChanges();

    const badge = (fixture.nativeElement as HTMLElement).querySelector('span');
    expect(badge?.textContent).toBe('PDF');
    expect(badge?.classList.contains('type-badge')).toBe(true);
    expect(badge?.classList.contains('type-pdf')).toBe(true);
  });

  it('should format PDFA badge label as PDF/A', () => {
    const fixture = TestBed.createComponent(TypeBadgeComponent);
    fixture.componentRef.setInput('type', 'PDFA');
    fixture.detectChanges();

    const badge = (fixture.nativeElement as HTMLElement).querySelector('span');
    expect(badge?.textContent).toBe('PDF/A');
    expect(badge?.classList.contains('type-pdfa')).toBe(true);
  });
});
