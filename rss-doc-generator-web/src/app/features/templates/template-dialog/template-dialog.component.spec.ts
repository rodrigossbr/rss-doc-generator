import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { provideRssI18nTranslate, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { DOC_GEN_I18N_CONFIG } from '@core';
import { TemplateResponse } from '@core/models';
import { TemplateApiService } from '@core/services';
import { ActionButtonComponent } from '@shared';
import { Subject, of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { TemplateDialogComponent, TemplateDialogData } from './template-dialog.component';

describe('TemplateDialogComponent', () => {
  const savedTemplate: TemplateResponse = {
    id: 'tpl-1',
    code: 'contrato-padrao',
    name: 'Contrato Padrão',
    description: 'Descrição teste',
    type: 'DOCX',
    originalFileName: 'contrato.docx',
    contentType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    size: 2048,
    variables: [],
    createdAt: '2026-12-15T10:00:00Z',
    updatedAt: '2026-12-15T10:00:00Z',
  };

  const setup = async (data: TemplateDialogData) => {
    const closeSpy = vi.fn();
    const uploadSpy = vi.fn().mockReturnValue(of(savedTemplate));
    const updateSpy = vi.fn().mockReturnValue(of(savedTemplate));
    const snackOpenSpy = vi.fn();

    await TestBed.configureTestingModule({
      imports: [TemplateDialogComponent],
      providers: [
        provideRssI18nTranslate(DOC_GEN_I18N_CONFIG),
        { provide: MAT_DIALOG_DATA, useValue: data },
        { provide: MatDialogRef, useValue: { close: closeSpy } },
        { provide: TemplateApiService, useValue: { upload: uploadSpy, update: updateSpy } },
      ],
    })
      .overrideProvider(MatSnackBar, { useValue: { open: snackOpenSpy } })
      .compileComponents();
    await TestBed.inject(RssI18nTranslateService).setLang('pt');

    const fixture = TestBed.createComponent(TemplateDialogComponent);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    return { fixture, closeSpy, uploadSpy, updateSpy, snackOpenSpy };
  };

  it('should use fallback accepted extensions when supportedTypes is empty and guard missing file', async () => {
    const { fixture, uploadSpy, closeSpy } = await setup({ supportedTypes: [] });
    const host = fixture.nativeElement as HTMLElement;

    expect(host.textContent).toContain('Novo Template');
    expect(host.textContent).toContain('.docx,.odt,.xlsx,.ods,.html,.xml,.csv,.txt');

    // Submit form without file -> marks form touched and does not upload
    const formEl = fixture.debugElement.query(By.css('form'));
    formEl.triggerEventHandler('submit', new Event('submit'));
    await fixture.whenStable();
    fixture.detectChanges();

    expect(uploadSpy).not.toHaveBeenCalled();

    // Cancel button closes dialog
    const cancelBtn = fixture.debugElement.queryAll(By.directive(ActionButtonComponent))[1];
    cancelBtn.triggerEventHandler('clicked', undefined);
    expect(closeSpy).toHaveBeenCalledWith();
  });

  it('should upload a new template when form is valid and file is selected, and handle upload errors', async () => {
    const { fixture, uploadSpy, closeSpy, snackOpenSpy } = await setup({
      supportedTypes: [
        {
          type: 'DOCX',
          extension: 'docx',
          mediaType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
          defaultOutputFormat: 'DOCX',
          supportedOutputFormats: ['DOCX', 'PDF'],
        },
      ],
    });

    const host = fixture.nativeElement as HTMLElement;
    expect(host.textContent).toContain('Formatos aceitos: .docx');

    // Clicking file picker button invokes native input click
    const fileInputEl = fixture.debugElement.query(By.css('input[type="file"]'))
      .nativeElement as HTMLInputElement;
    const clickSpy = vi.spyOn(fileInputEl, 'click').mockImplementation(() => undefined);
    const pickFileBtn = fixture.debugElement.queryAll(By.directive(ActionButtonComponent))[0];
    pickFileBtn.triggerEventHandler('clicked', undefined);
    expect(clickSpy).toHaveBeenCalled();

    // Selecting empty files resets to null
    fixture.debugElement
      .query(By.css('input[type="file"]'))
      .triggerEventHandler('change', { target: { files: [] } });
    fixture.detectChanges();

    // Fill name, code, description
    const textInputs = fixture.debugElement.queryAll(By.css('app-text-input input'));
    const nameInput = textInputs[0].nativeElement as HTMLInputElement;
    nameInput.value = 'Contrato Padrão';
    nameInput.dispatchEvent(new Event('input'));

    const codeInput = textInputs[1].nativeElement as HTMLInputElement;
    codeInput.value = 'contrato-padrao';
    codeInput.dispatchEvent(new Event('input'));

    const descInput = fixture.debugElement.query(By.css('textarea'))
      .nativeElement as HTMLTextAreaElement;
    descInput.value = 'Descrição teste';
    descInput.dispatchEvent(new Event('input'));

    // Select a file
    const file = new File(['hello'], 'contrato.docx', { type: savedTemplate.contentType });
    fixture.debugElement
      .query(By.css('input[type="file"]'))
      .triggerEventHandler('change', { target: { files: [file] } });
    fixture.detectChanges();

    expect(host.textContent).toContain('contrato.docx');
    expect(host.textContent).toContain('Trocar arquivo');

    // Submit success via save button
    const saveBtn = fixture.debugElement.queryAll(By.directive(ActionButtonComponent))[2];
    saveBtn.triggerEventHandler('clicked', undefined);
    await fixture.whenStable();

    expect(uploadSpy).toHaveBeenCalledWith({
      file,
      name: 'Contrato Padrão',
      code: 'contrato-padrao',
      description: 'Descrição teste',
    });
    expect(closeSpy).toHaveBeenCalledWith(savedTemplate);

    // Submit error shows snackbar
    uploadSpy.mockReturnValueOnce(throwError(() => new Error('Erro upload')));
    saveBtn.triggerEventHandler('clicked', undefined);
    await fixture.whenStable();

    expect(snackOpenSpy).toHaveBeenCalledWith('Erro upload', 'Fechar', { duration: 5000 });
  });

  it('should render edit mode and update template with or without replacement file', async () => {
    const { fixture, updateSpy, closeSpy } = await setup({
      template: savedTemplate,
      supportedTypes: [
        {
          type: 'DOCX',
          extension: 'docx',
          mediaType: savedTemplate.contentType,
          defaultOutputFormat: 'DOCX',
          supportedOutputFormats: ['DOCX', 'PDF'],
        },
      ],
    });

    const host = fixture.nativeElement as HTMLElement;
    expect(host.textContent).toContain('Editar Template');
    expect(host.textContent).toContain('Atual: contrato.docx');
    expect(host.textContent).toContain('Substituir arquivo (opcional)');
    expect(host.textContent).toContain('Salvar alterações');

    const saveBtn = fixture.debugElement.queryAll(By.directive(ActionButtonComponent))[2];
    saveBtn.triggerEventHandler('clicked', undefined);
    await fixture.whenStable();

    expect(updateSpy).toHaveBeenCalledWith('tpl-1', {
      file: null,
      name: 'Contrato Padrão',
      code: 'contrato-padrao',
      description: 'Descrição teste',
    });
    expect(closeSpy).toHaveBeenCalledWith(savedTemplate);
  });

  it('should render progress bar while update request is submitting', async () => {
    const { fixture, updateSpy, closeSpy } = await setup({
      template: savedTemplate,
      supportedTypes: [],
    });

    const pending$ = new Subject<TemplateResponse>();
    updateSpy.mockReturnValueOnce(pending$.asObservable());

    const saveBtn = fixture.debugElement.queryAll(By.directive(ActionButtonComponent))[2];
    saveBtn.triggerEventHandler('clicked', undefined);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).querySelector('mat-progress-bar')).toBeTruthy();

    pending$.next(savedTemplate);
    pending$.complete();
    await fixture.whenStable();
    expect(closeSpy).toHaveBeenCalledWith(savedTemplate);
  });
});
