import { Component, computed, effect, inject } from '@angular/core';
import { JsonPipe } from '@angular/common';

import { rxResource } from '@angular/core/rxjs-interop';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTabsModule } from '@angular/material/tabs';
import { RssI18nTranslatePipe, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { firstValueFrom } from 'rxjs';
import { TemplateExampleGuide } from '@core/models';
import { TemplateExampleApiService } from '@core/services';
import { ErrorUtil, FileDownloadUtil } from '@core/utils';
import { ActionButtonComponent, EmptyStateComponent, TypeBadgeComponent } from '@shared';

@Component({
  selector: 'app-examples-page',
  imports: [
    ActionButtonComponent,
    EmptyStateComponent,
    JsonPipe,
    MatProgressBarModule,
    MatSnackBarModule,
    MatTabsModule,
    RssI18nTranslatePipe,
    TypeBadgeComponent,
  ],
  templateUrl: './examples-page.component.html',
  styleUrl: './examples-page.component.scss',
})
export class ExamplesPageComponent {
  protected readonly examplesResource = rxResource({
    defaultValue: [],
    stream: () => this.templateExampleApi.list(),
  });

  protected readonly examples = computed(() =>
    this.examplesResource.hasValue() ? this.examplesResource.value() : [],
  );

  private readonly i18n = inject(RssI18nTranslateService);
  private readonly templateExampleApi = inject(TemplateExampleApiService);
  private readonly snackBar = inject(MatSnackBar);

  constructor() {
    effect(() => {
      const err: unknown = this.examplesResource.error();
      if (err) {
        void ErrorUtil.extractErrorMessage(err, this.i18n.t('examples.loadError')).then((msg) => {
          this.snackBar.open(msg, this.i18n.t('common.close'), { duration: 5000 });
        });
      }
    });
  }

  protected reloadExamples(): void {
    this.examplesResource.reload();
  }

  protected async downloadSample(guide: TemplateExampleGuide): Promise<void> {
    try {
      const file = await firstValueFrom(
        this.templateExampleApi.download(guide.type, guide.fileName),
      );
      FileDownloadUtil.triggerBrowserDownload(file.blob, file.fileName);
    } catch (err) {
      const msg = await ErrorUtil.extractErrorMessage(err, this.i18n.t('examples.downloadError'));
      this.snackBar.open(msg, this.i18n.t('common.close'), { duration: 5000 });
    }
  }

  protected async copyTemplate(content: string): Promise<void> {
    await this.copyText(content, this.i18n.t('examples.templateCopiedToast'));
  }

  protected async copyJson(data: Record<string, unknown>): Promise<void> {
    await this.copyText(JSON.stringify(data, null, 2), this.i18n.t('examples.jsonCopiedToast'));
  }

  private async copyText(text: string, feedback: string): Promise<void> {
    try {
      await navigator.clipboard.writeText(text);
      this.snackBar.open(feedback, 'OK', { duration: 2500 });
    } catch {
      this.snackBar.open(this.i18n.t('examples.copyError'), this.i18n.t('common.close'), {
        duration: 3000,
      });
    }
  }
}
