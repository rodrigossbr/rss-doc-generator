import { Component, inject } from '@angular/core';
import { JsonPipe } from '@angular/common';

import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { RssI18nTranslatePipe } from '@rssbr/i18n-translate';
import { GeneratedDocumentResponse } from '@core/models';
import { ActionButtonComponent } from '@shared';

@Component({
  selector: 'app-audit-data-dialog',
  imports: [ActionButtonComponent, JsonPipe, MatDialogModule, RssI18nTranslatePipe],
  templateUrl: './audit-data-dialog.component.html',
  styleUrl: './audit-data-dialog.component.scss',
})
export class AuditDataDialogComponent {
  protected readonly dialogRef = inject(MatDialogRef<AuditDataDialogComponent>);
  protected readonly data = inject<GeneratedDocumentResponse>(MAT_DIALOG_DATA);
}
