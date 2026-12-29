import { Component, inject, signal } from '@angular/core';
import { FormField, form, maxLength, pattern, required, submit } from '@angular/forms/signals';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { Observable, firstValueFrom } from 'rxjs';
import { I18nService } from '@core';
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
    TextInputComponent,
    TextareaInputComponent,
  ],
  templateUrl: './template-dialog.component.html',
  styleUrl: './template-dialog.component.scss',
})
export class TemplateDialogComponent {
  protected readonly i18n = inject(I18nService);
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
    const d = this.i18n.t().templates.dialog;
    required(schemaPath.name, { message: d.nameRequired });
    maxLength(schemaPath.name, 120, { message: d.nameMax });
    maxLength(schemaPath.code, 80, { message: d.codeMax });
    pattern(schemaPath.code, /^$|^[a-zA-Z0-9._-]+$/, {
      message: d.codePattern,
    });
    maxLength(schemaPath.description, 500, { message: d.descMax });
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
        const t = this.i18n.t();
        const message = await ErrorUtil.extractErrorMessage(err, t.templates.dialog.saveError);
        this.snackBar.open(message, t.common.close, { duration: 5000 });
      }
    });
  }
}
