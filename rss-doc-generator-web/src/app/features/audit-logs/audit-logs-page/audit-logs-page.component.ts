import { DatePipe } from '@angular/common';
import { Component, computed, effect, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { FormField, form } from '@angular/forms/signals';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { AuditEventType, AuditLogStatus } from '@core/models';
import { AuditLogApiService, DocumentApiService } from '@core/services';
import { ErrorUtil, FileDownloadUtil } from '@core/utils';
import {
  ActionButtonComponent,
  EmptyStateComponent,
  IconButtonComponent,
  RetentionNoticeComponent,
  SearchInputComponent,
  SelectInputComponent,
  SelectOption,
  TypeBadgeComponent,
} from '@shared';

interface AuditLogsFilterModel {
  eventType: AuditEventType | '';
  status: AuditLogStatus | '';
  templateCode: string;
}

@Component({
  selector: 'app-audit-logs-page',
  imports: [
    ActionButtonComponent,
    DatePipe,
    EmptyStateComponent,
    FormField,
    IconButtonComponent,
    MatIconModule,
    MatPaginatorModule,
    MatProgressBarModule,
    MatSnackBarModule,
    MatTableModule,
    MatTooltipModule,
    RetentionNoticeComponent,
    SearchInputComponent,
    SelectInputComponent,
    TypeBadgeComponent,
  ],
  templateUrl: './audit-logs-page.component.html',
  styleUrl: './audit-logs-page.component.scss',
})
export class AuditLogsPageComponent {
  protected readonly displayedColumns = [
    'createdAt',
    'eventType',
    'status',
    'template',
    'details',
    'requestId',
  ];

  protected readonly eventTypeOptions: SelectOption<AuditEventType | ''>[] = [
    { value: '', label: 'Todos os eventos' },
    { value: 'TEMPLATE_CREATED', label: 'Template criado' },
    { value: 'TEMPLATE_UPDATED', label: 'Template atualizado' },
    { value: 'TEMPLATE_DELETED', label: 'Template excluído' },
    { value: 'DOCUMENT_GENERATED', label: 'Documento gerado' },
    { value: 'DOCUMENT_GENERATION_FAILED', label: 'Falha na geração' },
  ];

  protected readonly statusOptions: SelectOption<AuditLogStatus | ''>[] = [
    { value: '', label: 'Todos os status' },
    { value: 'SUCCESS', label: 'Sucesso' },
    { value: 'ERROR', label: 'Erro' },
  ];

  protected readonly filterModel = signal<AuditLogsFilterModel>({
    eventType: '',
    status: '',
    templateCode: '',
  });
  protected readonly filterForm = form(this.filterModel);

  protected readonly appliedFilter = signal<AuditLogsFilterModel>({
    eventType: '',
    status: '',
    templateCode: '',
  });
  protected readonly pageIndex = signal(0);
  protected readonly pageSize = signal(20);

  protected readonly logsResource = rxResource({
    params: () => ({
      eventType: this.appliedFilter().eventType,
      status: this.appliedFilter().status,
      templateCode: this.appliedFilter().templateCode,
      page: this.pageIndex(),
      size: this.pageSize(),
    }),
    stream: ({ params }) => this.auditLogApi.list(params),
  });

  protected readonly retentionPolicyResource = rxResource({
    stream: () => this.documentApi.getRetentionPolicy(),
  });

  protected readonly retentionPolicy = computed(() =>
    this.retentionPolicyResource.hasValue() ? this.retentionPolicyResource.value() : null,
  );

  protected readonly logs = computed(() =>
    this.logsResource.hasValue() ? this.logsResource.value().content : [],
  );
  protected readonly totalElements = computed(() =>
    this.logsResource.hasValue() ? this.logsResource.value().page.totalElements : 0,
  );

  private readonly auditLogApi = inject(AuditLogApiService);
  private readonly documentApi = inject(DocumentApiService);
  private readonly snackBar = inject(MatSnackBar);

  constructor() {
    effect(() => {
      const err: unknown = this.logsResource.error();
      if (err) {
        void ErrorUtil.extractErrorMessage(err, 'Erro ao carregar logs de auditoria.').then(
          (msg) => {
            this.snackBar.open(msg, 'Fechar', { duration: 5000 });
          },
        );
      }
    });
  }

  protected reloadLogs(): void {
    this.logsResource.reload();
  }

  protected applyFilters(): void {
    this.pageIndex.set(0);
    this.appliedFilter.set({ ...this.filterModel() });
  }

  protected clearFilters(): void {
    const empty: AuditLogsFilterModel = { eventType: '', status: '', templateCode: '' };
    this.filterModel.set(empty);
    this.appliedFilter.set(empty);
    this.pageIndex.set(0);
  }

  protected onPageChange(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
  }

  protected eventLabel(eventType: AuditEventType): string {
    switch (eventType) {
      case 'TEMPLATE_CREATED':
        return 'Template criado';
      case 'TEMPLATE_UPDATED':
        return 'Template atualizado';
      case 'TEMPLATE_DELETED':
        return 'Template excluído';
      case 'DOCUMENT_GENERATED':
        return 'Documento gerado';
      case 'DOCUMENT_GENERATION_FAILED':
        return 'Falha na geração';
    }
  }

  protected eventClass(eventType: AuditEventType): string {
    switch (eventType) {
      case 'TEMPLATE_CREATED':
        return 'event-chip event-created';
      case 'TEMPLATE_UPDATED':
        return 'event-chip event-updated';
      case 'TEMPLATE_DELETED':
        return 'event-chip event-deleted';
      case 'DOCUMENT_GENERATED':
        return 'event-chip event-generated';
      case 'DOCUMENT_GENERATION_FAILED':
        return 'event-chip event-failed';
    }
  }

  protected formatSize(bytes: number | null): string {
    return bytes !== null ? FileDownloadUtil.formatBytes(bytes) : '—';
  }

  protected async copyRequestId(requestId: string): Promise<void> {
    try {
      await navigator.clipboard.writeText(requestId);
      this.snackBar.open('Request ID copiado!', 'OK', { duration: 2500 });
    } catch {
      this.snackBar.open('Não foi possível copiar o Request ID.', 'Fechar', { duration: 3000 });
    }
  }
}
