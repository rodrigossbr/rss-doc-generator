import { JsonPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { GeneratedDocumentResponse } from '@core/models';
import { ActionButtonComponent } from '@shared';

@Component({
  selector: 'app-audit-data-dialog',
  imports: [ActionButtonComponent, JsonPipe, MatDialogModule],
  templateUrl: './audit-data-dialog.component.html',
  styleUrl: './audit-data-dialog.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AuditDataDialogComponent {
  protected readonly dialogRef = inject(MatDialogRef<AuditDataDialogComponent>);
  protected readonly data = inject<GeneratedDocumentResponse>(MAT_DIALOG_DATA);
}
