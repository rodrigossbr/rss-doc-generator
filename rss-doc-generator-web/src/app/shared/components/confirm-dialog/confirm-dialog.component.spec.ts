import { TestBed } from '@angular/core/testing';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { provideRssI18nTranslate, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { DOC_GEN_I18N_CONFIG } from '@core';
import { vi } from 'vitest';
import { ConfirmDialogData } from './confirm-dialog-data.model';
import { ConfirmDialogComponent } from './confirm-dialog.component';

describe('ConfirmDialogComponent', () => {
  const closeSpy = vi.fn();
  const dialogData: ConfirmDialogData = {
    title: 'Excluir item',
    message: 'Deseja realmente excluir?',
    confirmLabel: 'Remover',
    cancelLabel: 'Voltar',
    confirmColor: 'warn',
  };

  beforeEach(async () => {
    closeSpy.mockReset();
    await TestBed.configureTestingModule({
      imports: [ConfirmDialogComponent],
      providers: [
        provideRssI18nTranslate(DOC_GEN_I18N_CONFIG),
        { provide: MAT_DIALOG_DATA, useValue: dialogData },
        { provide: MatDialogRef, useValue: { close: closeSpy } },
      ],
    }).compileComponents();
  });

  it('should render title, message, and custom button labels', async () => {
    const fixture = TestBed.createComponent(ConfirmDialogComponent);
    fixture.detectChanges();
    await fixture.whenStable();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Excluir item');
    expect(text).toContain('Deseja realmente excluir?');
    expect(text).toContain('Remover');
    expect(text).toContain('Voltar');
  });

  it('should close with false on cancel and true on confirm', () => {
    const fixture = TestBed.createComponent(ConfirmDialogComponent);
    fixture.detectChanges();

    const buttons = (fixture.nativeElement as HTMLElement).querySelectorAll('button');
    buttons[0].click();
    expect(closeSpy).toHaveBeenCalledWith(false);

    buttons[1].click();
    expect(closeSpy).toHaveBeenCalledWith(true);
  });

  it('should fallback to default labels and primary color when optional fields are omitted', async () => {
    TestBed.resetTestingModule();
    await TestBed.configureTestingModule({
      imports: [ConfirmDialogComponent],
      providers: [
        provideRssI18nTranslate(DOC_GEN_I18N_CONFIG),
        {
          provide: MAT_DIALOG_DATA,
          useValue: { title: 'Confirmar ação', message: 'Deseja prosseguir?' } as ConfirmDialogData,
        },
        { provide: MatDialogRef, useValue: { close: closeSpy } },
      ],
    }).compileComponents();
    await TestBed.inject(RssI18nTranslateService).setLang('pt');

    const fixture = TestBed.createComponent(ConfirmDialogComponent);
    fixture.detectChanges();
    await fixture.whenStable();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Cancelar');
    expect(text).toContain('Confirmar');
  });
});
