import { Component, inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { I18nService } from '@core';
import { ActionButtonComponent } from '../../buttons';
import { ConfirmDialogData } from './confirm-dialog-data.model';

@Component({
  selector: 'app-confirm-dialog',
  imports: [ActionButtonComponent, MatDialogModule, MatIconModule],
  templateUrl: './confirm-dialog.component.html',
  styleUrl: './confirm-dialog.component.scss',
})
export class ConfirmDialogComponent {
  protected readonly i18n = inject(I18nService);
  protected readonly data = inject<ConfirmDialogData>(MAT_DIALOG_DATA);
  protected readonly confirmColor = this.data.confirmColor ?? 'warn';

  private readonly dialogRef = inject(MatDialogRef<ConfirmDialogComponent, boolean>);

  protected cancel(): void {
    this.dialogRef.close(false);
  }

  protected confirm(): void {
    this.dialogRef.close(true);
  }
}
