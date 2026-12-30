import { Component, computed, effect, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { FormField, disabled, form, required, submit, validate } from '@angular/forms/signals';
import { MatCardModule } from '@angular/material/card';
import { MatDividerModule } from '@angular/material/divider';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ActivatedRoute } from '@angular/router';
import { RssI18nTranslatePipe, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { firstValueFrom } from 'rxjs';
import { LineEnding, OutputFormat, TextEncoding, VariableKind } from '@core/models';
import { DocumentApiService, TemplateApiService } from '@core/services';
import { ErrorUtil, FileDownloadUtil } from '@core/utils';
import {
  ActionButtonComponent,
  RetentionNoticeComponent,
  SelectInputComponent,
  SelectOption,
  TextInputComponent,
  ToggleInputComponent,
  TypeBadgeComponent,
} from '@shared';

interface GeneratorFormModel {
  templateId: string;
  outputFormat: OutputFormat | '';
  fileName: string;
  storeCopy: boolean;
  pdfUa: boolean;
  charset: TextEncoding;
  lineEnding: LineEnding;
  jsonData: string;
}

const PDF_CAPABLE_TEMPLATE_TYPES = new Set(['DOCX', 'ODT', 'XLSX', 'ODS', 'HTML']);
const IMAGE_CAPABLE_TEMPLATE_TYPES = new Set(['DOCX', 'ODT', 'XLSX', 'ODS', 'HTML']);
const TEXT_OUTPUT_FORMATS = new Set<OutputFormat>(['HTML', 'XML', 'CSV', 'TXT']);

@Component({
  selector: 'app-generator-page',
  imports: [
    ActionButtonComponent,
    FormField,
    MatCardModule,
    MatDividerModule,
    MatIconModule,
    MatSnackBarModule,
    RetentionNoticeComponent,
    RssI18nTranslatePipe,
    SelectInputComponent,
    TextInputComponent,
    ToggleInputComponent,
    TypeBadgeComponent,
  ],
  templateUrl: './generator-page.component.html',
  styleUrl: './generator-page.component.scss',
})
export class GeneratorPageComponent {
  protected readonly i18n = inject(RssI18nTranslateService);

  protected readonly supportedTypesResource = rxResource({
    defaultValue: [],
    stream: () => this.documentApi.getSupportedTypes(),
  });

  protected readonly retentionPolicyResource = rxResource({
    stream: () => this.documentApi.getRetentionPolicy(),
  });

  protected readonly retentionPolicy = computed(() =>
    this.retentionPolicyResource.hasValue() ? this.retentionPolicyResource.value() : null,
  );

  protected readonly templatesResource = rxResource({
    stream: () => this.templateApi.list({ page: 0, size: 100 }),
  });

  protected readonly templates = computed(() =>
    this.templatesResource.hasValue() ? this.templatesResource.value().content : [],
  );

  protected readonly templateOptions = computed<SelectOption<string>[]>(() =>
    this.templates().map((tpl) => ({
      value: tpl.id,
      label: `${tpl.name} (${tpl.code} • ${tpl.type})`,
    })),
  );

  protected readonly charsetOptions = computed<SelectOption<TextEncoding>[]>(() => {
    this.i18n.lang();
    return [
      { value: 'UTF_8', label: this.i18n.t('generator.charsetUtf8') },
      { value: 'UTF_8_BOM', label: this.i18n.t('generator.charsetUtf8Bom') },
      { value: 'ISO_8859_1', label: this.i18n.t('generator.charsetLatin1') },
      { value: 'WINDOWS_1252', label: this.i18n.t('generator.charsetWin1252') },
    ];
  });

  protected readonly lineEndingOptions = computed<SelectOption<LineEnding>[]>(() => {
    this.i18n.lang();
    return [
      { value: 'LF', label: this.i18n.t('generator.lineEndingLf') },
      { value: 'CRLF', label: this.i18n.t('generator.lineEndingCrlf') },
    ];
  });

  protected readonly generatorModel = signal<GeneratorFormModel>({
    templateId: '',
    outputFormat: '',
    fileName: '',
    storeCopy: false,
    pdfUa: false,
    charset: 'UTF_8',
    lineEnding: 'LF',
    jsonData: '{\n  \n}',
  });

  protected readonly generatorForm = form(this.generatorModel, (schemaPath) => {
    required(schemaPath.templateId, { message: this.i18n.t('generator.selectTemplateError') });
    disabled(schemaPath.outputFormat, { when: () => !this.selectedTemplate() });
    validate(schemaPath.jsonData, ({ value }) => {
      try {
        const parsed: unknown = JSON.parse(value());
        if (!parsed || typeof parsed !== 'object' || Array.isArray(parsed)) {
          return {
            kind: 'jsonObject',
            message: this.i18n.t('generator.jsonObjectError'),
          };
        }
        return null;
      } catch {
        return { kind: 'jsonSyntax', message: this.i18n.t('generator.jsonSyntaxError') };
      }
    });
  });

  protected readonly selectedTemplate = computed(() => {
    const id = this.generatorModel().templateId;
    return this.templates().find((t) => t.id === id) ?? null;
  });

  protected readonly availableFormats = computed<OutputFormat[]>(() => {
    const tpl = this.selectedTemplate();
    if (!tpl) {
      return [];
    }
    const supported = this.supportedTypesResource.hasValue()
      ? this.supportedTypesResource.value()
      : [];
    const info = supported.find((s) => s.type === tpl.type);
    if (info) {
      return info.supportedOutputFormats;
    }
    return PDF_CAPABLE_TEMPLATE_TYPES.has(tpl.type) ? [tpl.type, 'PDF', 'PDFA'] : [tpl.type];
  });

  protected readonly formatOptions = computed<SelectOption<OutputFormat | ''>[]>(() => {
    this.i18n.lang();
    return this.availableFormats().map((fmt) => ({
      value: fmt,
      label: fmt === 'PDFA' ? this.i18n.t('generator.pdfaLabel') : fmt,
    }));
  });

  protected readonly isPdfOutput = computed(() => {
    const fmt = this.generatorModel().outputFormat;
    return fmt === 'PDF' || fmt === 'PDFA';
  });

  protected readonly isTextOutput = computed(() => {
    const fmt = this.generatorModel().outputFormat;
    return fmt !== '' && TEXT_OUTPUT_FORMATS.has(fmt);
  });

  protected readonly supportsImages = computed(() => {
    const tpl = this.selectedTemplate();
    return tpl !== null && IMAGE_CAPABLE_TEMPLATE_TYPES.has(tpl.type);
  });

  protected readonly selectedOutputFormat = computed(() => this.generatorModel().outputFormat);

  protected readonly examplePayloadResource = rxResource({
    params: () => {
      const tpl = this.selectedTemplate();
      const fmt = this.selectedOutputFormat();
      return tpl ? { id: tpl.id, outputFormat: fmt || undefined } : undefined;
    },
    stream: ({ params }) => this.templateApi.getExamplePayloadById(params.id, params.outputFormat),
  });

  private readonly templateApi = inject(TemplateApiService);
  private readonly documentApi = inject(DocumentApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly snackBar = inject(MatSnackBar);

  constructor() {
    effect(() => {
      const list = this.templates();
      const currentId = this.generatorModel().templateId;
      if (list.length === 0 || (currentId && list.some((t) => t.id === currentId))) {
        return;
      }
      const codeParam = this.route.snapshot.queryParamMap.get('code');
      const matched = codeParam ? list.find((t) => t.code === codeParam) : list[0];
      if (matched) {
        this.generatorModel.update((prev) => ({ ...prev, templateId: matched.id }));
      }
    });

    effect(() => {
      const tpl = this.selectedTemplate();
      const formats = this.availableFormats();
      if (!tpl) {
        return;
      }
      this.generatorModel.update((prev) => ({
        ...prev,
        outputFormat:
          prev.outputFormat && formats.includes(prev.outputFormat)
            ? prev.outputFormat
            : (formats[0] ?? ''),
        fileName: tpl.code,
      }));
    });

    effect(() => {
      if (this.examplePayloadResource.hasValue()) {
        const example = this.examplePayloadResource.value();
        this.generatorModel.update((prev) => ({
          ...prev,
          jsonData: JSON.stringify(example.data, null, 2),
        }));
      }
    });

    effect(() => {
      const err: unknown = this.templatesResource.error();
      if (err) {
        void ErrorUtil.extractErrorMessage(err, this.i18n.t('generator.loadTemplatesError')).then(
          (msg) => {
            this.snackBar.open(msg, this.i18n.t('common.close'), { duration: 5000 });
          },
        );
      }
    });

    effect(() => {
      const err: unknown = this.examplePayloadResource.error();
      if (err) {
        void ErrorUtil.extractErrorMessage(err, this.i18n.t('generator.loadExampleError')).then(
          (msg) => {
            this.snackBar.open(msg, this.i18n.t('common.close'), { duration: 4000 });
          },
        );
      }
    });
  }

  protected reloadExamplePayload(): void {
    this.examplePayloadResource.reload();
  }

  protected formatJson(): void {
    try {
      const parsed: unknown = JSON.parse(this.generatorModel().jsonData);
      this.generatorModel.update((prev) => ({
        ...prev,
        jsonData: JSON.stringify(parsed, null, 2),
      }));
    } catch {
      this.snackBar.open(this.i18n.t('generator.invalidJsonToast'), this.i18n.t('common.close'), {
        duration: 3500,
      });
    }
  }

  protected async onPickImageForBase64(event: Event): Promise<void> {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    input.value = '';
    if (!file) {
      return;
    }
    try {
      const dataUri = await FileDownloadUtil.fileToDataUri(file);
      await navigator.clipboard.writeText(dataUri);
      this.snackBar.open(this.i18n.t('generator.imageCopiedToast', { fileName: file.name }), 'OK', {
        duration: 4500,
      });
    } catch {
      this.snackBar.open(this.i18n.t('generator.imageCopyError'), this.i18n.t('common.close'), {
        duration: 4000,
      });
    }
  }

  protected onFormSubmit(event: Event): void {
    event.preventDefault();
    void this.generate();
  }

  protected async generate(): Promise<void> {
    const tpl = this.selectedTemplate();
    if (!tpl) {
      return;
    }

    await submit(this.generatorForm, async () => {
      const model = this.generatorModel();
      try {
        const data = JSON.parse(model.jsonData) as Record<string, unknown>;
        const result = await firstValueFrom(
          this.documentApi.generate({
            code: tpl.code,
            outputFormat: model.outputFormat || undefined,
            fileName: model.fileName || tpl.code,
            storeCopy: model.storeCopy,
            pdfUa: this.isPdfOutput() ? model.pdfUa : undefined,
            charset: this.isTextOutput() ? model.charset : undefined,
            lineEnding: this.isTextOutput() ? model.lineEnding : undefined,
            data,
          }),
        );

        FileDownloadUtil.triggerBrowserDownload(result.blob, result.fileName);

        const copyInfo = result.storedDocumentId
          ? this.i18n.t('generator.copySavedSuffix', { id: result.storedDocumentId })
          : '';
        this.snackBar.open(
          this.i18n.t('generator.docGeneratedToast', {
            fileName: result.fileName,
            copyInfo,
          }),
          'OK',
          {
            duration: 5000,
          },
        );
      } catch (err) {
        const msg = await ErrorUtil.extractErrorMessage(
          err,
          this.i18n.t('generator.generateError'),
        );
        this.snackBar.open(msg, this.i18n.t('common.close'), { duration: 6000 });
      }
    });
  }

  protected iconForKind(kind: VariableKind): string {
    switch (kind) {
      case 'IMAGE':
        return 'image';
      case 'LIST':
        return 'format_list_bulleted';
      case 'TABLE':
        return 'table_chart';
      case 'SECTION':
        return 'view_carousel';
      default:
        return 'short_text';
    }
  }
}
