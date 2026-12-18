import { JsonPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, effect, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTabsModule } from '@angular/material/tabs';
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
    TypeBadgeComponent,
  ],
  templateUrl: './examples-page.component.html',
  styleUrl: './examples-page.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ExamplesPageComponent {
  protected readonly examplesResource = rxResource({
    defaultValue: [],
    stream: () => this.templateExampleApi.list(),
  });

  protected readonly examples = computed(() =>
    this.examplesResource.hasValue() ? this.examplesResource.value() : [],
  );

  private readonly templateExampleApi = inject(TemplateExampleApiService);
  private readonly snackBar = inject(MatSnackBar);

  constructor() {
    effect(() => {
      const err: unknown = this.examplesResource.error();
      if (err) {
        void ErrorUtil.extractErrorMessage(err, 'Erro ao carregar guias de exemplo.').then(
          (msg) => {
            this.snackBar.open(msg, 'Fechar', { duration: 5000 });
          },
        );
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
      const msg = await ErrorUtil.extractErrorMessage(err, 'Erro ao baixar arquivo de exemplo.');
      this.snackBar.open(msg, 'Fechar', { duration: 5000 });
    }
  }

  protected async copyText(text: string, feedback: string): Promise<void> {
    try {
      await navigator.clipboard.writeText(text);
      this.snackBar.open(feedback, 'OK', { duration: 2500 });
    } catch {
      this.snackBar.open('Não foi possível copiar para a área de transferência.', 'Fechar', {
        duration: 3000,
      });
    }
  }

  protected async copyJson(data: Record<string, unknown>): Promise<void> {
    await this.copyText(JSON.stringify(data, null, 2), 'JSON de exemplo copiado!');
  }
}
