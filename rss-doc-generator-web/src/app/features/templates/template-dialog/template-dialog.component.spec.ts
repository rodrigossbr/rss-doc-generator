import { TestBed } from '@angular/core/testing';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { TemplateApiService } from '@core/services';
import { vi } from 'vitest';
import { TemplateDialogComponent, TemplateDialogData } from './template-dialog.component';

describe('TemplateDialogComponent', () => {
  const closeSpy = vi.fn();
  const dialogData: TemplateDialogData = {
    supportedTypes: [
      {
        type: 'DOCX',
        extension: 'docx',
        mediaType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        defaultOutputFormat: 'DOCX',
        supportedOutputFormats: ['DOCX', 'PDF'],
      },
    ],
  };

  beforeEach(async () => {
    closeSpy.mockReset();
    await TestBed.configureTestingModule({
      imports: [TemplateDialogComponent],
      providers: [
        { provide: MAT_DIALOG_DATA, useValue: dialogData },
        { provide: MatDialogRef, useValue: { close: closeSpy } },
        { provide: TemplateApiService, useValue: {} },
      ],
    }).compileComponents();
  });

  it('should render create mode title, accepted extensions, and validate Signal Form', async () => {
    const fixture = TestBed.createComponent(TemplateDialogComponent);
    fixture.detectChanges();
    await fixture.whenStable();

    const host = fixture.nativeElement as HTMLElement;
    expect(host.textContent).toContain('Novo Template');
    expect(host.textContent).toContain('.docx');

    const nameInput = host.querySelector('input[placeholder="Ex.: Contrato Padrão"]');
    expect(nameInput).toBeTruthy();

    const submitButton = host.querySelectorAll('mat-dialog-actions button')[1] as
      HTMLButtonElement | undefined;
    expect(submitButton?.disabled).toBe(true);
  });
});
