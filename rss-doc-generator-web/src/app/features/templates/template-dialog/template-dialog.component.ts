import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormField, form, maxLength, pattern, required, submit } from '@angular/forms/signals';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { firstValueFrom } from 'rxjs';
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
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TemplateDialogComponent {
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
    required(schemaPath.name, { message: 'O nome é obrigatório.' });
    maxLength(schemaPath.name, 120, { message: 'Máximo de 120 caracteres.' });
    maxLength(schemaPath.code, 80, { message: 'Máximo de 80 caracteres.' });
    pattern(schemaPath.code, /^$|^[a-zA-Z0-9._-]+$/, {
      message: 'Use apenas letras, números, ponto, hífen ou underscore.',
    });
    maxLength(schemaPath.description, 500, { message: 'Máximo de 500 caracteres.' });
  });

  private readonly templateApi = inject(TemplateApiService);
  private readonly snackBar = inject(MatSnackBar);

  protected acceptedExtensions(): string {
    if (this.data.supportedTypes.length === 0) {
      return '.docx,.odt,.xlsx,.ods,.html,.xml,.json,.csv,.txt';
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
    const file = this.selectedFile();
    if (!this.isEdit && !file) {
      this.templateForm().markAsTouched();
      return;
    }

    await submit(this.templateForm, async () => {
      const { name, code, description } = this.templateModel();

      try {
        let result: TemplateResponse;
        if (this.isEdit && this.data.template) {
          result = await firstValueFrom(
            this.templateApi.update(this.data.template.id, {
              file,
              name,
              code,
              description,
            }),
          );
        } else if (file) {
          result = await firstValueFrom(
            this.templateApi.upload({
              file,
              name,
              code,
              description,
            }),
          );
        } else {
          return;
        }
        this.dialogRef.close(result);
      } catch (err) {
        const message = await ErrorUtil.extractErrorMessage(err, 'Erro ao salvar template.');
        this.snackBar.open(message, 'Fechar', { duration: 5000 });
      }
    });
  }
}
