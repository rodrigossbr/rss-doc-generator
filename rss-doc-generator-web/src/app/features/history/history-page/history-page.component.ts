import { Component, computed, effect, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';

import { rxResource } from '@angular/core/rxjs-interop';
import { FormField, form } from '@angular/forms/signals';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { firstValueFrom } from 'rxjs';
import { I18nService } from '@core';
import { GeneratedDocumentResponse } from '@core/models';
import { DocumentApiService } from '@core/services';
import { ErrorUtil, FileDownloadUtil } from '@core/utils';
import {
  ActionButtonComponent,
  ConfirmDialogComponent,
  ConfirmDialogData,
  EmptyStateComponent,
  IconButtonComponent,
  RetentionNoticeComponent,
  SearchInputComponent,
  TypeBadgeComponent,
} from '@shared';
import { AuditDataDialogComponent } from '../audit-data-dialog/audit-data-dialog.component';

@Component({
  selector: 'app-history-page',
  imports: [
    ActionButtonComponent,
    DatePipe,
    EmptyStateComponent,
    FormField,
    IconButtonComponent,
    MatDialogModule,
    MatPaginatorModule,
    MatProgressBarModule,
    MatSnackBarModule,
    MatTableModule,
    RetentionNoticeComponent,
    SearchInputComponent,
    TypeBadgeComponent,
  ],
  templateUrl: './history-page.component.html',
  styleUrl: './history-page.component.scss',
})
export class HistoryPageComponent {
  protected readonly i18n = inject(I18nService);
  protected readonly t = this.i18n.t;

  protected readonly displayedColumns = [
    'fileName',
    'template',
    'outputFormat',
    'size',
    'createdAt',
    'actions',
  ];
  protected readonly codeFilter = signal('');
  protected readonly codeFilterField = form(this.codeFilter);
  protected readonly appliedCodeFilter = signal('');
  protected readonly pageIndex = signal(0);
  protected readonly pageSize = signal(20);

  protected readonly historyResource = rxResource({
    params: () => ({
      code: this.appliedCodeFilter(),
      page: this.pageIndex(),
      size: this.pageSize(),
    }),
    stream: ({ params }) => this.documentApi.listHistory(params),
  });

  protected readonly retentionPolicyResource = rxResource({
    stream: () => this.documentApi.getRetentionPolicy(),
  });

  protected readonly retentionPolicy = computed(() =>
    this.retentionPolicyResource.hasValue() ? this.retentionPolicyResource.value() : null,
  );

  protected readonly documents = computed(() =>
    this.historyResource.hasValue() ? this.historyResource.value().content : [],
  );
  protected readonly totalElements = computed(() =>
    this.historyResource.hasValue() ? this.historyResource.value().page.totalElements : 0,
  );

  private readonly documentApi = inject(DocumentApiService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  constructor() {
    effect(() => {
      const err: unknown = this.historyResource.error();
      if (err) {
        const dict = this.t();
        void ErrorUtil.extractErrorMessage(err, dict.history.loadError).then((msg) => {
          this.snackBar.open(msg, dict.common.close, { duration: 5000 });
        });
      }
    });
  }

  protected reloadHistory(): void {
    this.historyResource.reload();
  }

  protected applyFilter(): void {
    this.pageIndex.set(0);
    this.appliedCodeFilter.set(this.codeFilter());
  }

  protected onPageChange(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
  }

  protected openAuditData(doc: GeneratedDocumentResponse): void {
    this.dialog.open(AuditDataDialogComponent, { data: doc });
  }

  protected async download(doc: GeneratedDocumentResponse): Promise<void> {
    try {
      const file = await firstValueFrom(this.documentApi.downloadStored(doc.id, doc.fileName));
      FileDownloadUtil.triggerBrowserDownload(file.blob, file.fileName);
    } catch (err) {
      const dict = this.t();
      const msg = await ErrorUtil.extractErrorMessage(err, dict.history.downloadError);
      this.snackBar.open(msg, dict.common.close, { duration: 5000 });
    }
  }

  protected async remove(doc: GeneratedDocumentResponse): Promise<void> {
    const dict = this.t();
    const dialogRef = this.dialog.open<ConfirmDialogComponent, ConfirmDialogData, boolean>(
      ConfirmDialogComponent,
      {
        data: {
          title: dict.history.deleteDialogTitle,
          message: `${dict.history.deleteDialogBefore}${doc.fileName}${dict.history.deleteDialogAfter}`,
          confirmLabel: dict.common.delete,
          confirmColor: 'warn',
        },
      },
    );

    const confirmed = await firstValueFrom(dialogRef.afterClosed());
    if (!confirmed) {
      return;
    }
    try {
      await firstValueFrom(this.documentApi.deleteStored(doc.id));
      this.snackBar.open(this.t().history.deletedToast, 'OK', { duration: 3000 });
      this.historyResource.reload();
    } catch (err) {
      const current = this.t();
      const msg = await ErrorUtil.extractErrorMessage(err, current.history.deleteError);
      this.snackBar.open(msg, current.common.close, { duration: 5000 });
    }
  }

  protected formatSize(bytes: number): string {
    return FileDownloadUtil.formatBytes(bytes);
  }
}
