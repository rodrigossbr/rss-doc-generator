import { NgOptimizedImage } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { Router, RouterLink } from '@angular/router';
import { I18nService } from '@core';
import { TemplateType } from '@core/models';
import { ActionButtonComponent, TypeBadgeComponent } from '@shared';

interface FormatHighlight {
  type: TemplateType;
  label: string;
  outputs: string;
  supportsImages: boolean;
  supportsPageBreak: boolean;
  summary: string;
}

interface FormatBase {
  type: TemplateType;
  outputs: string;
  supportsImages: boolean;
  supportsPageBreak: boolean;
}

const FORMAT_BASES: readonly FormatBase[] = [
  { type: 'DOCX', outputs: 'DOCX • PDF • PDF/A-2b', supportsImages: true, supportsPageBreak: true },
  { type: 'ODT', outputs: 'ODT • PDF • PDF/A-2b', supportsImages: true, supportsPageBreak: true },
  {
    type: 'XLSX',
    outputs: 'XLSX • PDF • PDF/A-2b',
    supportsImages: true,
    supportsPageBreak: false,
  },
  { type: 'ODS', outputs: 'ODS • PDF • PDF/A-2b', supportsImages: true, supportsPageBreak: false },
  { type: 'HTML', outputs: 'HTML • PDF • PDF/A-2b', supportsImages: true, supportsPageBreak: true },
  { type: 'XML', outputs: 'XML', supportsImages: false, supportsPageBreak: false },
  { type: 'CSV', outputs: 'CSV', supportsImages: false, supportsPageBreak: false },
  { type: 'TXT', outputs: 'TXT', supportsImages: false, supportsPageBreak: false },
];

@Component({
  selector: 'app-home-page',
  imports: [ActionButtonComponent, MatIconModule, NgOptimizedImage, RouterLink, TypeBadgeComponent],
  templateUrl: './home-page.component.html',
  styleUrl: './home-page.component.scss',
})
export class HomePageComponent {
  protected readonly i18n = inject(I18nService);
  protected readonly workflowSteps = computed(() => this.i18n.t().home.workflowSteps);
  protected readonly featureShortcuts = computed(() => this.i18n.t().home.shortcuts);

  protected readonly supportedFormats = computed<readonly FormatHighlight[]>(() => {
    const copies = this.i18n.t().home.formats;
    return FORMAT_BASES.map((base) => {
      const copy = copies[base.type];
      return {
        ...base,
        label: copy.label,
        summary: copy.summary,
      };
    });
  });

  private readonly router = inject(Router);

  protected navigateTo(route: string): void {
    void this.router.navigate([route]);
  }
}
