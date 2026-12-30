import { Component, inject, signal } from '@angular/core';
import { FormField, form, maxLength, pattern, required, submit } from '@angular/forms/signals';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { RssI18nTranslatePipe, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { Observable, firstValueFrom } from 'rxjs';
import { SupportedDocumentType, TemplateResponse } from '@core/models';
import { TemplateApiService } from '@core/services';
import { ErrorUtil, FileDownloadUtil } from '@core/utils';
import { ActionButtonComponent, TextInputComponent, TextareaInputComponent } from '@shared';

export interface TemplateDialogData {
  template?: TemplateResponse;
  supportedTypes: SupportedDocumentType[];
}

interface TemplateFormModel {
  name: string;
  code: string;
  description: string;
}

@Component({
  selector: 'app-template-dialog',
  imports: [
    ActionButtonComponent,
    FormField,
    MatDialogModule,
    MatIconModule,
    MatProgressBarModule,
    MatSnackBarModule,
    RssI18nTranslatePipe,
    TextInputComponent,
    TextareaInputComponent,
  ],
  templateUrl: './template-dialog.component.html',
  styleUrl: './template-dialog.component.scss',
})
export class TemplateDialogComponent {
  protected readonly i18n = inject(RssI18nTranslateService);
  protected readonly dialogRef = inject(MatDialogRef<TemplateDialogComponent>);
  protected readonly data = inject<TemplateDialogData>(MAT_DIALOG_DATA);
  protected readonly isEdit = Boolean(this.data.template);
  protected readonly selectedFile = signal<File | null>(null);

  protected readonly templateModel = signal<TemplateFormModel>({
    name: this.data.template?.name ?? '',
    code: this.data.template?.code ?? '',
    description: this.data.template?.description ?? '',
  });

  protected readonly templateForm = form(this.templateModel, (schemaPath) => {
    required(schemaPath.name, { message: this.i18n.t('templates.dialog.nameRequired') });
    maxLength(schemaPath.name, 120, { message: this.i18n.t('templates.dialog.nameMax') });
    maxLength(schemaPath.code, 80, { message: this.i18n.t('templates.dialog.codeMax') });
    pattern(schemaPath.code, /^$|^[a-zA-Z0-9._-]+$/, {
      message: this.i18n.t('templates.dialog.codePattern'),
    });
    maxLength(schemaPath.description, 500, { message: this.i18n.t('templates.dialog.descMax') });
  });

  private readonly templateApi = inject(TemplateApiService);
  private readonly snackBar = inject(MatSnackBar);

  protected acceptedExtensions(): string {
    if (this.data.supportedTypes.length === 0) {
      return '.docx,.odt,.xlsx,.ods,.html,.xml,.csv,.txt';
    }
    return this.data.supportedTypes.map((t) => `.${t.extension}`).join(',');
  }

  protected onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;
    this.selectedFile.set(file);
  }

  protected formatSize(bytes: number): string {
    return FileDownloadUtil.formatBytes(bytes);
  }

  protected onFormSubmit(event: Event): void {
    event.preventDefault();
    void this.submitForm();
  }

  protected async submitForm(): Promise<void> {
    const templateToEdit = this.data.template;
    const file = this.selectedFile();

    if (!templateToEdit) {
      if (!file) {
        this.templateForm().markAsTouched();
        return;
      }
      await this.executeSave((payload) => this.templateApi.upload({ ...payload, file }));
      return;
    }

    await this.executeSave((payload) =>
      this.templateApi.update(templateToEdit.id, { ...payload, file }),
    );
  }

  private async executeSave(
    requestFactory: (payload: TemplateFormModel) => Observable<TemplateResponse>,
  ): Promise<void> {
    await submit(this.templateForm, async () => {
      try {
        const result = await firstValueFrom(requestFactory(this.templateModel()));
        this.dialogRef.close(result);
      } catch (err) {
        const message = await ErrorUtil.extractErrorMessage(
          err,
          this.i18n.t('templates.dialog.saveError'),
        );
        this.snackBar.open(message, this.i18n.t('common.close'), { duration: 5000 });
      }
    });
  }
}
