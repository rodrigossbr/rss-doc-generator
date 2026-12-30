import { NgOptimizedImage } from '@angular/common';
import { Component, inject } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { Router, RouterLink } from '@angular/router';
import { RssI18nKey, RssI18nTranslatePipe } from '@rssbr/i18n-translate';
import { TemplateType } from '@core/models';
import { ActionButtonComponent, TypeBadgeComponent } from '@shared';

interface WorkflowStepItem {
  readonly number: string;
  readonly icon: string;
  readonly titleKey: RssI18nKey;
  readonly descriptionKey: RssI18nKey;
}

interface FormatHighlightItem {
  readonly type: TemplateType;
  readonly labelKey: RssI18nKey;
  readonly summaryKey: RssI18nKey;
  readonly outputs: string;
  readonly supportsImages: boolean;
  readonly supportsPageBreak: boolean;
}

interface FeatureShortcutItem {
  readonly icon: string;
  readonly route: string;
  readonly titleKey: RssI18nKey;
  readonly descriptionKey: RssI18nKey;
  readonly ctaKey: RssI18nKey;
}

@Component({
  selector: 'app-home-page',
  imports: [
    ActionButtonComponent,
    MatIconModule,
    NgOptimizedImage,
    RouterLink,
    RssI18nTranslatePipe,
    TypeBadgeComponent,
  ],
  templateUrl: './home-page.component.html',
  styleUrl: './home-page.component.scss',
})
export class HomePageComponent {
  protected readonly workflowSteps: readonly WorkflowStepItem[] = [
    {
      number: '01',
      icon: 'cloud_upload',
      titleKey: 'home.workflowSteps.step1.title',
      descriptionKey: 'home.workflowSteps.step1.description',
    },
    {
      number: '02',
      icon: 'data_object',
      titleKey: 'home.workflowSteps.step2.title',
      descriptionKey: 'home.workflowSteps.step2.description',
    },
    {
      number: '03',
      icon: 'download_done',
      titleKey: 'home.workflowSteps.step3.title',
      descriptionKey: 'home.workflowSteps.step3.description',
    },
  ];

  protected readonly supportedFormats: readonly FormatHighlightItem[] = [
    {
      type: 'DOCX',
      labelKey: 'home.formats.DOCX.label',
      summaryKey: 'home.formats.DOCX.summary',
      outputs: 'DOCX • PDF • PDF/A-2b',
      supportsImages: true,
      supportsPageBreak: true,
    },
    {
      type: 'ODT',
      labelKey: 'home.formats.ODT.label',
      summaryKey: 'home.formats.ODT.summary',
      outputs: 'ODT • PDF • PDF/A-2b',
      supportsImages: true,
      supportsPageBreak: true,
    },
    {
      type: 'XLSX',
      labelKey: 'home.formats.XLSX.label',
      summaryKey: 'home.formats.XLSX.summary',
      outputs: 'XLSX • PDF • PDF/A-2b',
      supportsImages: true,
      supportsPageBreak: false,
    },
    {
      type: 'ODS',
      labelKey: 'home.formats.ODS.label',
      summaryKey: 'home.formats.ODS.summary',
      outputs: 'ODS • PDF • PDF/A-2b',
      supportsImages: true,
      supportsPageBreak: false,
    },
    {
      type: 'HTML',
      labelKey: 'home.formats.HTML.label',
      summaryKey: 'home.formats.HTML.summary',
      outputs: 'HTML • PDF • PDF/A-2b',
      supportsImages: true,
      supportsPageBreak: true,
    },
    {
      type: 'XML',
      labelKey: 'home.formats.XML.label',
      summaryKey: 'home.formats.XML.summary',
      outputs: 'XML',
      supportsImages: false,
      supportsPageBreak: false,
    },
    {
      type: 'CSV',
      labelKey: 'home.formats.CSV.label',
      summaryKey: 'home.formats.CSV.summary',
      outputs: 'CSV',
      supportsImages: false,
      supportsPageBreak: false,
    },
    {
      type: 'TXT',
      labelKey: 'home.formats.TXT.label',
      summaryKey: 'home.formats.TXT.summary',
      outputs: 'TXT',
      supportsImages: false,
      supportsPageBreak: false,
    },
  ];

  protected readonly featureShortcuts: readonly FeatureShortcutItem[] = [
    {
      icon: 'description',
      route: '/templates',
      titleKey: 'home.shortcuts.templates.title',
      descriptionKey: 'home.shortcuts.templates.description',
      ctaKey: 'home.shortcuts.templates.cta',
    },
    {
      icon: 'bolt',
      route: '/generate',
      titleKey: 'home.shortcuts.generate.title',
      descriptionKey: 'home.shortcuts.generate.description',
      ctaKey: 'home.shortcuts.generate.cta',
    },
    {
      icon: 'history',
      route: '/history',
      titleKey: 'home.shortcuts.history.title',
      descriptionKey: 'home.shortcuts.history.description',
      ctaKey: 'home.shortcuts.history.cta',
    },
    {
      icon: 'receipt_long',
      route: '/logs',
      titleKey: 'home.shortcuts.logs.title',
      descriptionKey: 'home.shortcuts.logs.description',
      ctaKey: 'home.shortcuts.logs.cta',
    },
    {
      icon: 'menu_book',
      route: '/examples',
      titleKey: 'home.shortcuts.examples.title',
      descriptionKey: 'home.shortcuts.examples.description',
      ctaKey: 'home.shortcuts.examples.cta',
    },
  ];

  private readonly router = inject(Router);

  protected navigateTo(route: string): void {
    void this.router.navigate([route]);
  }
}
