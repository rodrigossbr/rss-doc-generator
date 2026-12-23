import { NgOptimizedImage } from '@angular/common';
import { Component, inject } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { Router, RouterLink } from '@angular/router';
import { TemplateType } from '@core/models';
import { ActionButtonComponent, TypeBadgeComponent } from '@shared';

interface WorkflowStep {
  number: string;
  icon: string;
  title: string;
  description: string;
}

interface FormatHighlight {
  type: TemplateType;
  label: string;
  outputs: string;
  supportsImages: boolean;
  supportsPageBreak: boolean;
  summary: string;
}

interface FeatureShortcut {
  icon: string;
  title: string;
  description: string;
  route: string;
  cta: string;
}

@Component({
  selector: 'app-home-page',
  imports: [ActionButtonComponent, MatIconModule, NgOptimizedImage, RouterLink, TypeBadgeComponent],
  templateUrl: './home-page.component.html',
  styleUrl: './home-page.component.scss',
})
export class HomePageComponent {
  protected readonly workflowSteps: WorkflowStep[] = [
    {
      number: '01',
      icon: 'cloud_upload',
      title: 'Cadastre seus templates',
      description:
        'Envie modelos em DOCX, ODT, XLSX, ODS, HTML, XML, CSV ou TXT. A API analisa o arquivo no upload e extrai automaticamente variáveis, imagens, listas, tabelas e blocos condicionais.',
    },
    {
      number: '02',
      icon: 'data_object',
      title: 'Preencha com dados em JSON',
      description:
        'Use o payload de exemplo gerado automaticamente para o template, inclua imagens em Base64 (convertidas para o formato nativo de cada arquivo) e ajuste PDF/UA, charset ou quebra de linha.',
    },
    {
      number: '03',
      icon: 'download_done',
      title: 'Gere, baixe e audite',
      description:
        'Receba o documento pronto em streaming binário, salve cópias opcionais no Histórico (MongoDB GridFS) e acompanhe cada operação nos Logs de Auditoria com correlação por Request ID.',
    },
  ];

  protected readonly supportedFormats: FormatHighlight[] = [
    {
      type: 'DOCX',
      label: 'Word',
      outputs: 'DOCX • PDF • PDF/A-2b',
      supportsImages: true,
      supportsPageBreak: true,
      summary: 'Contratos, relatórios e declarações com tabelas dinâmicas, listas e imagens.',
    },
    {
      type: 'ODT',
      label: 'LibreOffice Writer',
      outputs: 'ODT • PDF • PDF/A-2b',
      supportsImages: true,
      supportsPageBreak: true,
      summary:
        'Padrão aberto ISO/IEC 26300 (e-PING) com imagens binárias nativas e quebra de página.',
    },
    {
      type: 'XLSX',
      label: 'Excel',
      outputs: 'XLSX • PDF • PDF/A-2b',
      supportsImages: true,
      supportsPageBreak: false,
      summary: 'Planilhas preservando estilos e fórmulas, listas jx:each, abas e imagens nativas.',
    },
    {
      type: 'ODS',
      label: 'LibreOffice Calc',
      outputs: 'ODS • PDF • PDF/A-2b',
      supportsImages: true,
      supportsPageBreak: false,
      summary: 'Planilha aberta ISO/IEC 26300 com repetição de linhas e imagens nativas em célula.',
    },
    {
      type: 'HTML',
      label: 'HTML & E-mail',
      outputs: 'HTML • PDF • PDF/A-2b',
      supportsImages: true,
      supportsPageBreak: true,
      summary: 'Layouts CSS/Flex/Grid renderizados via Chromium em PDF ou HTML seguro contra XSS.',
    },
    {
      type: 'XML',
      label: 'XML Estruturado',
      outputs: 'XML',
      supportsImages: false,
      supportsPageBreak: false,
      summary:
        'Integrações estruturadas (NF-e, eSocial, SOAP) com auto-escape e encoding flexível.',
    },
    {
      type: 'CSV',
      label: 'CSV Tabular',
      outputs: 'CSV',
      supportsImages: false,
      supportsPageBreak: false,
      summary: 'Exportações tabulares compatíveis com Excel (UTF-8 com BOM, Latin-1 e CRLF).',
    },
    {
      type: 'TXT',
      label: 'Texto Puro',
      outputs: 'TXT',
      supportsImages: false,
      supportsPageBreak: false,
      summary: 'Relatórios textuais, mensagens e arquivos posicionais legados (CNAB/SPED).',
    },
  ];

  protected readonly featureShortcuts: FeatureShortcut[] = [
    {
      icon: 'description',
      title: 'Templates',
      description:
        'Cadastre, edite, substitua arquivos, baixe o modelo original e visualize todas as variáveis detectadas.',
      route: '/templates',
      cta: 'Abrir Templates',
    },
    {
      icon: 'bolt',
      title: 'Gerar Documento',
      description:
        'Teste qualquer template com JSON de exemplo pronto, auxiliar de Imagem → Base64 e opções de PDF/A, PDF/UA e charset.',
      route: '/generate',
      cta: 'Ir para o Gerador',
    },
    {
      icon: 'history',
      title: 'Histórico',
      description:
        'Consulte cópias salvas com storeCopy, inspecione o JSON usado na geração, faça novos downloads e acompanhe a regra de remoção configurada.',
      route: '/history',
      cta: 'Ver Histórico',
    },
    {
      icon: 'receipt_long',
      title: 'Logs de Auditoria',
      description:
        'Acompanhe criações, edições, exclusões, gerações (com ou sem cópia) e falhas filtradas por evento ou status, com limpeza automática configurável.',
      route: '/logs',
      cta: 'Consultar Logs',
    },
    {
      icon: 'menu_book',
      title: 'Exemplos & Sintaxe',
      description:
        'Consulte as marcações aceitas em cada um dos 8 formatos e baixe arquivos funcionais prontos para upload.',
      route: '/examples',
      cta: 'Explorar Exemplos',
    },
  ];

  private readonly router = inject(Router);

  protected navigateTo(route: string): void {
    void this.router.navigate([route]);
  }
}
