import { Component, computed, effect, inject, linkedSignal, signal } from '@angular/core';
import { DatePipe } from '@angular/common';

import { rxResource } from '@angular/core/rxjs-interop';
import { FormField, form } from '@angular/forms/signals';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Router } from '@angular/router';
import { RssI18nTranslatePipe, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { firstValueFrom } from 'rxjs';
import { TemplateResponse, TemplateType, TemplateVariable } from '@core/models';
import { DocumentApiService, TemplateApiService } from '@core/services';
import { ErrorUtil, FileDownloadUtil } from '@core/utils';
import {
  ActionButtonComponent,
  ConfirmDialogComponent,
  ConfirmDialogData,
  EmptyStateComponent,
  IconButtonComponent,
  SearchInputComponent,
  SelectInputComponent,
  SelectOption,
  TypeBadgeComponent,
} from '@shared';
import { TemplateDialogComponent } from '../template-dialog/template-dialog.component';

interface TemplatesFilterModel {
  search: string;
  type: TemplateType | null;
}

@Component({
  selector: 'app-templates-page',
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
    MatTooltipModule,
    RssI18nTranslatePipe,
    SearchInputComponent,
    SelectInputComponent,
    TypeBadgeComponent,
  ],
  templateUrl: './templates-page.component.html',
  styleUrl: './templates-page.component.scss',
})
export class TemplatesPageComponent {
  protected readonly displayedColumns = [
    'name',
    'type',
    'variables',
    'size',
    'updatedAt',
    'actions',
  ];
  protected readonly filterModel = signal<TemplatesFilterModel>({
    search: '',
    type: null,
  });
  protected readonly filterForm = form(this.filterModel);
  protected readonly appliedSearch = signal('');
  protected readonly selectedType = computed(() => this.filterModel().type);
  protected readonly pageIndex = linkedSignal<TemplateType | null, number>({
    source: this.selectedType,
    computation: () => 0,
  });
  protected readonly pageSize = signal(20);

  protected readonly supportedTypesResource = rxResource({
    defaultValue: [],
    stream: () => this.documentApi.getSupportedTypes(),
  });

  protected readonly typeOptions = computed<SelectOption<TemplateType | null>[]>(() => {
    this.i18n.lang();
    const types = this.supportedTypesResource.hasValue() ? this.supportedTypesResource.value() : [];
    return [
      { value: null, label: this.i18n.t('templates.allTypes') },
      ...types.map((docType) => ({
        value: docType.type,
        label: `${docType.type} (.${docType.extension})`,
      })),
    ];
  });

  protected readonly templatesResource = rxResource({
    params: () => ({
      type: this.selectedType(),
      search: this.appliedSearch(),
      page: this.pageIndex(),
      size: this.pageSize(),
    }),
    stream: ({ params }) => this.templateApi.list(params),
  });

  protected readonly templates = computed(() =>
    this.templatesResource.hasValue() ? this.templatesResource.value().content : [],
  );
  protected readonly totalElements = computed(() =>
    this.templatesResource.hasValue() ? this.templatesResource.value().page.totalElements : 0,
  );

  private readonly i18n = inject(RssI18nTranslateService);
  private readonly templateApi = inject(TemplateApiService);
  private readonly documentApi = inject(DocumentApiService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly router = inject(Router);

  constructor() {
    effect(() => {
      const err: unknown = this.templatesResource.error();
      if (err) {
        void ErrorUtil.extractErrorMessage(err, this.i18n.t('templates.loadError')).then((msg) => {
          this.snackBar.open(msg, this.i18n.t('common.close'), { duration: 5000 });
        });
      }
    });
  }

  protected applyFilters(): void {
    this.pageIndex.set(0);
    this.appliedSearch.set(this.filterModel().search);
  }

  protected onPageChange(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
  }

  protected openDialog(template?: TemplateResponse): void {
    const supportedTypes = this.supportedTypesResource.hasValue()
      ? this.supportedTypesResource.value()
      : [];
    const ref = this.dialog.open(TemplateDialogComponent, {
      data: { template, supportedTypes },
      disableClose: true,
    });

    ref.afterClosed().subscribe((saved?: TemplateResponse) => {
      if (saved) {
        const message = template
          ? this.i18n.t('templates.updatedToast', { name: saved.name })
          : this.i18n.t('templates.uploadedToast', { name: saved.name });
        this.snackBar.open(message, 'OK', { duration: 3500 });
        this.templatesResource.reload();
      }
    });
  }

  protected goToGenerate(template: TemplateResponse): void {
    void this.router.navigate(['/generate'], { queryParams: { code: template.code } });
  }

  protected async downloadOriginal(template: TemplateResponse): Promise<void> {
    try {
      const file = await firstValueFrom(
        this.templateApi.downloadOriginal(template.id, template.originalFileName),
      );
      FileDownloadUtil.triggerBrowserDownload(file.blob, file.fileName);
    } catch (err) {
      const msg = await ErrorUtil.extractErrorMessage(err, this.i18n.t('templates.downloadError'));
      this.snackBar.open(msg, this.i18n.t('common.close'), { duration: 5000 });
    }
  }

  protected async deleteTemplate(template: TemplateResponse): Promise<void> {
    const dialogRef = this.dialog.open<ConfirmDialogComponent, ConfirmDialogData, boolean>(
      ConfirmDialogComponent,
      {
        data: {
          title: this.i18n.t('templates.deleteDialogTitle'),
          message: this.i18n.t('templates.deleteDialogMessage', {
            name: template.name,
            code: template.code,
          }),
          confirmLabel: this.i18n.t('common.delete'),
          confirmColor: 'warn',
        },
      },
    );

    const confirmed = await firstValueFrom(dialogRef.afterClosed());
    if (!confirmed) {
      return;
    }
    try {
      await firstValueFrom(this.templateApi.delete(template.id));
      this.snackBar.open(this.i18n.t('templates.deletedToast'), 'OK', { duration: 3000 });
      this.templatesResource.reload();
    } catch (err) {
      const msg = await ErrorUtil.extractErrorMessage(err, this.i18n.t('templates.deleteError'));
      this.snackBar.open(msg, this.i18n.t('common.close'), { duration: 5000 });
    }
  }

  protected formatSize(bytes: number): string {
    return FileDownloadUtil.formatBytes(bytes);
  }

  protected describeVariable(variable: TemplateVariable): string {
    const fields =
      variable.fields.length > 0
        ? this.i18n.t('templates.fieldsSuffix', {
            fields: variable.fields.map((f) => `${f.name} (${f.kind})`).join(', '),
          })
        : '';
    const repeatable = variable.repeatable ? this.i18n.t('templates.repeatableTag') : '';
    return `${variable.name} [${variable.kind}]${repeatable}${fields}`;
  }
}
