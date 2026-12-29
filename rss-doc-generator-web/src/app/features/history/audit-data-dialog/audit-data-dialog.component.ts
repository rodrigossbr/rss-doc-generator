import { Component, inject } from '@angular/core';
import { JsonPipe } from '@angular/common';

import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { I18nService } from '@core';
import { GeneratedDocumentResponse } from '@core/models';
import { ActionButtonComponent } from '@shared';

@Component({
  selector: 'app-audit-data-dialog',
  imports: [ActionButtonComponent, JsonPipe, MatDialogModule],
  templateUrl: './audit-data-dialog.component.html',
  styleUrl: './audit-data-dialog.component.scss',
})
export class AuditDataDialogComponent {
  protected readonly dialogRef = inject(MatDialogRef<AuditDataDialogComponent>);
  protected readonly data = inject<GeneratedDocumentResponse>(MAT_DIALOG_DATA);
  protected readonly t = inject(I18nService).t;
}
