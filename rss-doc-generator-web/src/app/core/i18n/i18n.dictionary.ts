export type AppLang = 'pt' | 'en';

export interface WorkflowStepCopy {
  readonly number: string;
  readonly icon: string;
  readonly title: string;
  readonly description: string;
}

export interface FormatHighlightCopy {
  readonly label: string;
  readonly summary: string;
}

export interface FeatureShortcutCopy {
  readonly icon: string;
  readonly title: string;
  readonly description: string;
  readonly route: string;
  readonly cta: string;
}

export interface DocGenDictionary {
  readonly langToggleAria: string;
  readonly langToggleTitle: string;
  readonly shell: {
    readonly brandSubtitle: string;
    readonly openMenuAria: string;
    readonly themeToLight: string;
    readonly themeToDark: string;
    readonly allRightsReserved: string;
    readonly developedBy: string;
    readonly mitLicense: string;
    readonly nav: {
      readonly home: string;
      readonly templates: string;
      readonly generate: string;
      readonly history: string;
      readonly logs: string;
      readonly examples: string;
    };
  };
  readonly paginator: {
    readonly itemsPerPage: string;
    readonly nextPage: string;
    readonly previousPage: string;
    readonly firstPage: string;
    readonly lastPage: string;
    readonly ofWord: string;
  };
  readonly common: {
    readonly close: string;
    readonly cancel: string;
    readonly confirm: string;
    readonly delete: string;
    readonly filter: string;
    readonly clear: string;
    readonly refresh: string;
    readonly copy: string;
    readonly actions: string;
    readonly status: string;
  };
  readonly home: {
    readonly eyebrow: string;
    readonly heroTitle: string;
    readonly heroDescBefore: string;
    readonly heroDescStrong1: string;
    readonly heroDescMiddle1: string;
    readonly heroDescStrong2: string;
    readonly heroDescMiddle2: string;
    readonly heroDescStrong3: string;
    readonly heroDescMiddle3: string;
    readonly heroDescStrong4: string;
    readonly heroDescMiddle4: string;
    readonly heroDescStrong5: string;
    readonly heroDescAfter: string;
    readonly manageTemplatesBtn: string;
    readonly generateDocBtn: string;
    readonly examplesSyntaxBtn: string;
    readonly howItWorksTitle: string;
    readonly howItWorksSubtitle: string;
    readonly formatsTitle: string;
    readonly formatsSubtitle: string;
    readonly downloadSamplesBtn: string;
    readonly base64ImagesCap: string;
    readonly exploreModulesTitle: string;
    readonly exploreModulesSubtitle: string;
    readonly workflowSteps: readonly WorkflowStepCopy[];
    readonly formats: Readonly<Record<string, FormatHighlightCopy>>;
    readonly shortcuts: readonly FeatureShortcutCopy[];
  };
  readonly templates: {
    readonly title: string;
    readonly subtitle: string;
    readonly newTemplateBtn: string;
    readonly newTemplateTooltip: string;
    readonly searchLabel: string;
    readonly searchPlaceholder: string;
    readonly typeLabel: string;
    readonly allTypes: string;
    readonly emptyTitle: string;
    readonly emptyDesc: string;
    readonly colTemplate: string;
    readonly colType: string;
    readonly colVariables: string;
    readonly noVariables: string;
    readonly colFile: string;
    readonly colUpdatedAt: string;
    readonly generateTooltip: string;
    readonly downloadTooltip: string;
    readonly editTooltip: string;
    readonly deleteTooltip: string;
    readonly loadError: string;
    readonly updatedToastPrefix: string;
    readonly updatedToastSuffix: string;
    readonly uploadedToastSuffix: string;
    readonly downloadError: string;
    readonly deleteDialogTitle: string;
    readonly deleteDialogBefore: string;
    readonly deleteDialogAfter: string;
    readonly deletedToast: string;
    readonly deleteError: string;
    readonly fieldsPrefix: string;
    readonly repeatableTag: string;
    readonly dialog: {
      readonly editTitle: string;
      readonly newTitle: string;
      readonly nameLabel: string;
      readonly namePlaceholder: string;
      readonly nameRequired: string;
      readonly nameMax: string;
      readonly codeLabel: string;
      readonly codePlaceholder: string;
      readonly codeHint: string;
      readonly codeMax: string;
      readonly codePattern: string;
      readonly descLabel: string;
      readonly descPlaceholder: string;
      readonly descMax: string;
      readonly changeFileBtn: string;
      readonly replaceFileBtn: string;
      readonly selectFileBtn: string;
      readonly currentFilePrefix: string;
      readonly acceptedFormatsPrefix: string;
      readonly saveChangesBtn: string;
      readonly uploadBtn: string;
      readonly saveError: string;
    };
  };
  readonly generator: {
    readonly title: string;
    readonly subtitle: string;
    readonly templateLabel: string;
    readonly outputFormatLabel: string;
    readonly fileNameLabel: string;
    readonly fileNamePlaceholder: string;
    readonly storeCopyLabel: string;
    readonly pdfUaLabel: string;
    readonly charsetLabel: string;
    readonly lineEndingLabel: string;
    readonly charsetUtf8: string;
    readonly charsetUtf8Bom: string;
    readonly charsetLatin1: string;
    readonly charsetWin1252: string;
    readonly lineEndingLf: string;
    readonly lineEndingCrlf: string;
    readonly pdfaLabel: string;
    readonly selectTemplateError: string;
    readonly jsonObjectError: string;
    readonly jsonSyntaxError: string;
    readonly dataHeading: string;
    readonly dataSubBefore: string;
    readonly dataSubAfter: string;
    readonly imageToBase64Btn: string;
    readonly imageToBase64Tooltip: string;
    readonly loadExampleBtn: string;
    readonly loadExampleTooltip: string;
    readonly formatBtn: string;
    readonly formatTooltip: string;
    readonly generatingBtn: string;
    readonly generateBtn: string;
    readonly varsHeading: string;
    readonly noVarsDetected: string;
    readonly repeatableTag: string;
    readonly selectTemplateHint: string;
    readonly loadTemplatesError: string;
    readonly loadExampleError: string;
    readonly invalidJsonToast: string;
    readonly imageCopiedBefore: string;
    readonly imageCopiedAfter: string;
    readonly imageCopyError: string;
    readonly copySavedPrefix: string;
    readonly docGeneratedBefore: string;
    readonly docGeneratedAfter: string;
    readonly generateError: string;
  };
  readonly history: {
    readonly title: string;
    readonly subtitleBefore: string;
    readonly subtitleAfter: string;
    readonly reloadTooltip: string;
    readonly filterCodeLabel: string;
    readonly filterCodePlaceholder: string;
    readonly emptyTitle: string;
    readonly emptyDesc: string;
    readonly colFile: string;
    readonly colTemplate: string;
    readonly colFormat: string;
    readonly colSize: string;
    readonly colCreatedAt: string;
    readonly viewAuditTooltip: string;
    readonly downloadTooltip: string;
    readonly removeTooltip: string;
    readonly loadError: string;
    readonly downloadError: string;
    readonly deleteDialogTitle: string;
    readonly deleteDialogBefore: string;
    readonly deleteDialogAfter: string;
    readonly deletedToast: string;
    readonly deleteError: string;
    readonly auditDialogTitlePrefix: string;
  };
  readonly auditLogs: {
    readonly title: string;
    readonly subtitleBefore: string;
    readonly subtitleAfter: string;
    readonly reloadTooltip: string;
    readonly eventLabel: string;
    readonly templateCodeLabel: string;
    readonly templateCodePlaceholder: string;
    readonly allEvents: string;
    readonly allStatuses: string;
    readonly statusSuccess: string;
    readonly statusError: string;
    readonly eventCreated: string;
    readonly eventUpdated: string;
    readonly eventDeleted: string;
    readonly eventGenerated: string;
    readonly eventFailed: string;
    readonly emptyTitle: string;
    readonly emptyDesc: string;
    readonly colDateTime: string;
    readonly colDetails: string;
    readonly copySavedTooltipPrefix: string;
    readonly streamOnlyTooltip: string;
    readonly copySavedChip: string;
    readonly noCopyChip: string;
    readonly copyRequestIdTooltip: string;
    readonly loadError: string;
    readonly requestIdCopiedToast: string;
    readonly requestIdCopyError: string;
  };
  readonly examples: {
    readonly title: string;
    readonly subtitle: string;
    readonly emptyTitle: string;
    readonly emptyDesc: string;
    readonly retryBtn: string;
    readonly enginePrefix: string;
    readonly downloadBtnPrefix: string;
    readonly downloadTooltip: string;
    readonly syntaxRulesHeading: string;
    readonly templateContentPrefix: string;
    readonly copyTemplateTooltip: string;
    readonly templateCopiedToast: string;
    readonly sampleJsonHeading: string;
    readonly copyJsonBtn: string;
    readonly copyJsonTooltip: string;
    readonly jsonCopiedToast: string;
    readonly loadError: string;
    readonly downloadError: string;
    readonly copyError: string;
  };
  readonly retention: {
    readonly daySingular: string;
    readonly dayPlural: string;
    readonly scheduledRoutinePrefix: string;
    readonly batchSizeMiddle: string;
    readonly batchSizeSuffix: string;
    readonly historyNullTitle: string;
    readonly historyNullDesc: string;
    readonly historyAutoTitlePrefix: string;
    readonly historyAutoDescBefore: string;
    readonly historyAutoDescAfter: string;
    readonly historyOffTitle: string;
    readonly historyOffDesc: string;
    readonly logsNullTitle: string;
    readonly logsNullDesc: string;
    readonly logsAutoTitlePrefix: string;
    readonly logsAutoDescBefore: string;
    readonly logsAutoDescAfter: string;
    readonly logsOffTitle: string;
    readonly logsOffDesc: string;
    readonly genLightTitle: string;
    readonly genLightDescPrefix: string;
    readonly genLightKeptPrefix: string;
    readonly genCopyNullTitle: string;
    readonly genCopyNullDesc: string;
    readonly genCopyAutoTitlePrefix: string;
    readonly genCopyAutoDescBefore: string;
    readonly genCopyAutoDescAfter: string;
    readonly genCopyOffTitle: string;
    readonly genCopyOffDesc: string;
  };
}

export const DOC_GEN_DICTIONARY: Readonly<Record<AppLang, DocGenDictionary>> = {
  pt: {
    langToggleAria: 'Alternar idioma para Inglês',
    langToggleTitle: 'Switch to English',
    shell: {
      brandSubtitle: 'Templates & Documentos',
      openMenuAria: 'Abrir menu',
      themeToLight: 'Alternar para tema claro',
      themeToDark: 'Alternar para tema escuro',
      allRightsReserved: 'Todos os direitos reservados.',
      developedBy: 'Desenvolvido por',
      mitLicense: 'Licença MIT',
      nav: {
        home: 'Início',
        templates: 'Templates',
        generate: 'Gerar Documento',
        history: 'Histórico',
        logs: 'Logs de Auditoria',
        examples: 'Exemplos & Sintaxe',
      },
    },
    paginator: {
      itemsPerPage: 'Itens por página:',
      nextPage: 'Próxima página',
      previousPage: 'Página anterior',
      firstPage: 'Primeira página',
      lastPage: 'Última página',
      ofWord: 'de',
    },
    common: {
      close: 'Fechar',
      cancel: 'Cancelar',
      confirm: 'Confirmar',
      delete: 'Excluir',
      filter: 'Filtrar',
      clear: 'Limpar',
      refresh: 'Atualizar',
      copy: 'Copiar',
      actions: 'Ações',
      status: 'Status',
    },
    home: {
      eyebrow: 'Plataforma Multi-Formato de Documentos',
      heroTitle: 'Centralize templates e gere documentos dinâmicos em segundos',
      heroDescBefore: 'O ',
      heroDescStrong1: 'RSS Document Generator',
      heroDescMiddle1: ' gerencia templates corporativos com ',
      heroDescStrong2: 'extração automática de variáveis',
      heroDescMiddle2: ', geração em ',
      heroDescStrong3: 'streaming binário',
      heroDescMiddle3: ', conversão para ',
      heroDescStrong4: 'PDF, PDF/A-2b e PDF/UA',
      heroDescMiddle4: ', embutimento nativo de ',
      heroDescStrong5: 'imagens Base64',
      heroDescAfter: ', histórico opcional no MongoDB GridFS e logs completos de auditoria.',
      manageTemplatesBtn: 'Gerenciar Templates',
      generateDocBtn: 'Gerar Documento',
      examplesSyntaxBtn: 'Exemplos & Sintaxe',
      howItWorksTitle: 'Como funciona',
      howItWorksSubtitle: 'Do upload do template ao documento final em 3 passos simples.',
      formatsTitle: 'Formatos suportados',
      formatsSubtitle:
        '8 formatos de template com conversão inteligente de imagens Base64, PDF/A para arquivamento legal e controle de encoding para integrações.',
      downloadSamplesBtn: 'Baixar arquivos de exemplo',
      base64ImagesCap: 'Imagens Base64',
      exploreModulesTitle: 'Explore os módulos',
      exploreModulesSubtitle: 'Acesse diretamente qualquer área da aplicação.',
      workflowSteps: [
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
      ],
      formats: {
        DOCX: {
          label: 'Word',
          summary: 'Contratos, relatórios e declarações com tabelas dinâmicas, listas e imagens.',
        },
        ODT: {
          label: 'LibreOffice Writer',
          summary:
            'Padrão aberto ISO/IEC 26300 (e-PING) com imagens binárias nativas e quebra de página.',
        },
        XLSX: {
          label: 'Excel',
          summary:
            'Planilhas preservando estilos e fórmulas, listas jx:each, abas e imagens nativas.',
        },
        ODS: {
          label: 'LibreOffice Calc',
          summary:
            'Planilha aberta ISO/IEC 26300 com repetição de linhas e imagens nativas em célula.',
        },
        HTML: {
          label: 'HTML & E-mail',
          summary:
            'Layouts CSS/Flex/Grid renderizados via Chromium em PDF ou HTML seguro contra XSS.',
        },
        XML: {
          label: 'XML Estruturado',
          summary:
            'Integrações estruturadas (NF-e, eSocial, SOAP) com auto-escape e encoding flexível.',
        },
        CSV: {
          label: 'CSV Tabular',
          summary: 'Exportações tabulares compatíveis com Excel (UTF-8 com BOM, Latin-1 e CRLF).',
        },
        TXT: {
          label: 'Texto Puro',
          summary: 'Relatórios textuais, mensagens e arquivos posicionais legados (CNAB/SPED).',
        },
      },
      shortcuts: [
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
      ],
    },
    templates: {
      title: 'Templates',
      subtitle:
        'Gerencie modelos Word, OpenDocument, Excel, HTML, XML, CSV e TXT com extração automática de variáveis.',
      newTemplateBtn: 'Novo Template',
      newTemplateTooltip: 'Carregar um novo template',
      searchLabel: 'Buscar por nome ou código',
      searchPlaceholder: 'Ex.: contrato',
      typeLabel: 'Tipo',
      allTypes: 'Todos',
      emptyTitle: 'Nenhum template encontrado',
      emptyDesc:
        'Faça upload do seu primeiro arquivo (.docx, .odt, .xlsx, .ods, .html, .xml, .csv ou .txt) ou ajuste os filtros.',
      colTemplate: 'Template',
      colType: 'Tipo',
      colVariables: 'Variáveis extraídas',
      noVariables: 'Sem variáveis',
      colFile: 'Arquivo',
      colUpdatedAt: 'Atualizado em',
      generateTooltip: 'Gerar documento',
      downloadTooltip: 'Baixar template original',
      editTooltip: 'Editar template',
      deleteTooltip: 'Excluir template',
      loadError: 'Erro ao carregar templates.',
      updatedToastPrefix: 'Template "',
      updatedToastSuffix: '" atualizado!',
      uploadedToastSuffix: '" carregado!',
      downloadError: 'Erro ao baixar template original.',
      deleteDialogTitle: 'Excluir template',
      deleteDialogBefore: 'Tem certeza que deseja remover o template "',
      deleteDialogAfter: ')?',
      deletedToast: 'Template removido com sucesso.',
      deleteError: 'Erro ao remover template.',
      fieldsPrefix: ' • Campos: ',
      repeatableTag: ' • Lista/Repetível',
      dialog: {
        editTitle: 'Editar Template',
        newTitle: 'Novo Template',
        nameLabel: 'Nome do template',
        namePlaceholder: 'Ex.: Contrato Padrão',
        nameRequired: 'O nome é obrigatório.',
        nameMax: 'Máximo de 120 caracteres.',
        codeLabel: 'Código único (opcional)',
        codePlaceholder: 'Ex.: contrato-padrao',
        codeHint: 'Letras, números, ponto, hífen ou underscore. Gerado automaticamente se vazio.',
        codeMax: 'Máximo de 80 caracteres.',
        codePattern: 'Use apenas letras, números, ponto, hífen ou underscore.',
        descLabel: 'Descrição (opcional)',
        descPlaceholder: 'Descreva a finalidade deste template...',
        descMax: 'Máximo de 500 caracteres.',
        changeFileBtn: 'Trocar arquivo',
        replaceFileBtn: 'Substituir arquivo (opcional)',
        selectFileBtn: 'Selecionar arquivo *',
        currentFilePrefix: 'Atual: ',
        acceptedFormatsPrefix: 'Formatos aceitos: ',
        saveChangesBtn: 'Salvar alterações',
        uploadBtn: 'Carregar template',
        saveError: 'Erro ao salvar template.',
      },
    },
    generator: {
      title: 'Gerar Documento',
      subtitle:
        'Escolha um template cadastrado, preencha o JSON de dados e baixe o documento gerado.',
      templateLabel: 'Template',
      outputFormatLabel: 'Formato de saída',
      fileNameLabel: 'Nome do arquivo de saída (opcional)',
      fileNamePlaceholder: 'Ex.: contrato-cliente',
      storeCopyLabel: 'Armazenar cópia no histórico',
      pdfUaLabel: 'Acessibilidade PDF/UA (ISO 14289)',
      charsetLabel: 'Codificação (charset)',
      lineEndingLabel: 'Quebra de linha',
      charsetUtf8: 'UTF-8 (Padrão)',
      charsetUtf8Bom: 'UTF-8 com BOM (Excel)',
      charsetLatin1: 'ISO-8859-1 (Latin-1)',
      charsetWin1252: 'Windows-1252 (CP1252)',
      lineEndingLf: 'LF (Linux / macOS)',
      lineEndingCrlf: 'CRLF (Windows / Legado)',
      pdfaLabel: 'PDF/A-2b (Arquivamento)',
      selectTemplateError: 'Selecione um template.',
      jsonObjectError: 'O campo de dados deve ser um objeto JSON ({ ... }).',
      jsonSyntaxError: 'Sintaxe JSON inválida.',
      dataHeading: 'Dados do template (JSON)',
      dataSubBefore: 'Mapa enviado no campo ',
      dataSubAfter: ' da API.',
      imageToBase64Btn: 'Imagem → Base64',
      imageToBase64Tooltip:
        'Converte uma imagem local em Data URI Base64 e copia para a área de transferência',
      loadExampleBtn: 'Carregar exemplo',
      loadExampleTooltip: 'Preenche o editor com o JSON de exemplo do template',
      formatBtn: 'Formatar',
      formatTooltip: 'Identa e valida o JSON atual',
      generatingBtn: 'Gerando documento...',
      generateBtn: 'Gerar e Baixar',
      varsHeading: 'Variáveis do template',
      noVarsDetected: 'Nenhuma variável detectada neste template.',
      repeatableTag: 'Lista / Repetível',
      selectTemplateHint:
        'Selecione um template para ver as variáveis esperadas e os formatos compatíveis.',
      loadTemplatesError: 'Erro ao carregar templates para geração.',
      loadExampleError: 'Não foi possível carregar o JSON de exemplo.',
      invalidJsonToast: 'JSON inválido. Verifique aspas e vírgulas.',
      imageCopiedBefore: 'Imagem "',
      imageCopiedAfter: '" convertida para Base64 e copiada para a área de transferência!',
      imageCopyError: 'Não foi possível converter/copiar a imagem.',
      copySavedPrefix: ' • Cópia salva (ID: ',
      docGeneratedBefore: 'Documento "',
      docGeneratedAfter: '" gerado!',
      generateError: 'Falha ao gerar o documento.',
    },
    history: {
      title: 'Histórico de Documentos',
      subtitleBefore: 'Cópias geradas com ',
      subtitleAfter: ' armazenadas no MongoDB GridFS.',
      reloadTooltip: 'Recarregar histórico',
      filterCodeLabel: 'Filtrar por código do template',
      filterCodePlaceholder: 'Ex.: contrato-padrao',
      emptyTitle: 'Nenhuma cópia armazenada',
      emptyDesc:
        'Ative a opção "Armazenar cópia no histórico" ao gerar um documento para mantê-lo disponível aqui.',
      colFile: 'Arquivo gerado',
      colTemplate: 'Template',
      colFormat: 'Formato',
      colSize: 'Tamanho',
      colCreatedAt: 'Gerado em',
      viewAuditTooltip: 'Ver dados de auditoria (inputData)',
      downloadTooltip: 'Baixar cópia armazenada',
      removeTooltip: 'Remover cópia',
      loadError: 'Erro ao carregar histórico de documentos.',
      downloadError: 'Erro ao baixar documento armazenado.',
      deleteDialogTitle: 'Excluir cópia armazenada',
      deleteDialogBefore: 'Tem certeza que deseja excluir permanentemente "',
      deleteDialogAfter:
        '"? O arquivo no GridFS e o JSON de entrada serão removidos, mantendo o registro leve nos Logs de Auditoria.',
      deletedToast: 'Cópia removida com sucesso.',
      deleteError: 'Erro ao remover cópia.',
      auditDialogTitlePrefix: 'Dados de auditoria — ',
    },
    auditLogs: {
      title: 'Logs de Auditoria',
      subtitleBefore:
        'Registro automático de inclusões, atualizações e exclusões de templates, além de gerações de documentos (com ou sem ',
      subtitleAfter: ').',
      reloadTooltip: 'Recarregar logs de auditoria',
      eventLabel: 'Evento',
      templateCodeLabel: 'Código do template',
      templateCodePlaceholder: 'Ex.: contrato-padrao',
      allEvents: 'Todos os eventos',
      allStatuses: 'Todos os status',
      statusSuccess: 'Sucesso',
      statusError: 'Erro',
      eventCreated: 'Template criado',
      eventUpdated: 'Template atualizado',
      eventDeleted: 'Template excluído',
      eventGenerated: 'Documento gerado',
      eventFailed: 'Falha na geração',
      emptyTitle: 'Nenhum log encontrado',
      emptyDesc:
        'Os eventos de criação, edição e exclusão de templates e geração de documentos aparecerão aqui.',
      colDateTime: 'Data / Hora',
      colDetails: 'Detalhes',
      copySavedTooltipPrefix: 'Cópia armazenada no histórico (ID: ',
      streamOnlyTooltip: 'Gerado apenas em streaming (storeCopy = false)',
      copySavedChip: 'Cópia salva',
      noCopyChip: 'Sem cópia',
      copyRequestIdTooltip: 'Copiar Request ID',
      loadError: 'Erro ao carregar logs de auditoria.',
      requestIdCopiedToast: 'Request ID copiado!',
      requestIdCopyError: 'Não foi possível copiar o Request ID.',
    },
    examples: {
      title: 'Exemplos & Sintaxe de Templates',
      subtitle:
        'Consulte a sintaxe aceita em cada formato e baixe arquivos prontos para testar o upload.',
      emptyTitle: 'Não foi possível carregar os exemplos',
      emptyDesc: 'Verifique se a API está acessível e tente novamente.',
      retryBtn: 'Tentar novamente',
      enginePrefix: 'Motor: ',
      downloadBtnPrefix: 'Baixar ',
      downloadTooltip: 'Baixar arquivo de exemplo pronto para upload',
      syntaxRulesHeading: 'Regras de sintaxe',
      templateContentPrefix: 'Conteúdo do template',
      copyTemplateTooltip: 'Copiar conteúdo do template',
      templateCopiedToast: 'Template copiado!',
      sampleJsonHeading: 'JSON de exemplo',
      copyJsonBtn: 'Copiar JSON',
      copyJsonTooltip: 'Copiar JSON de exemplo',
      jsonCopiedToast: 'JSON de exemplo copiado!',
      loadError: 'Erro ao carregar guias de exemplo.',
      downloadError: 'Erro ao baixar arquivo de exemplo.',
      copyError: 'Não foi possível copiar para a área de transferência.',
    },
    retention: {
      daySingular: '1 dia',
      dayPlural: 'dias',
      scheduledRoutinePrefix: 'Rotina agendada: ',
      batchSizeMiddle: ' • até ',
      batchSizeSuffix: ' registros por lote',
      historyNullTitle: 'Regra de remoção das cópias armazenadas',
      historyNullDesc:
        'Cópias salvas gravam o arquivo completo no MongoDB GridFS e só expiram automaticamente quando APP_RETENTION_GENERATED_DOCUMENTS_DAYS está configurado (> 0). Caso contrário, permanecem até exclusão manual.',
      historyAutoTitlePrefix: 'Remoção automática ativa • retenção de ',
      historyAutoDescBefore:
        'Cópias salvas no histórico (arquivo binário no GridFS + JSON de entrada) são removidas automaticamente após ',
      historyAutoDescAfter:
        '. Você também pode excluir qualquer item manualmente a qualquer momento — o registro leve é preservado nos Logs de Auditoria.',
      historyOffTitle: 'Remoção automática desativada • retenção permanente',
      historyOffDesc:
        'As cópias armazenadas no MongoDB GridFS não expiram automaticamente e permanecem salvas até exclusão manual. Em produção, recomenda-se configurar APP_RETENTION_GENERATED_DOCUMENTS_DAYS (ex.: 30 dias) para evitar crescimento contínuo do banco.',
      logsNullTitle: 'Regra de remoção dos logs de auditoria',
      logsNullDesc:
        'Os logs de auditoria registram apenas metadados leves (sem o arquivo gerado) e seguem o prazo de limpeza definido em APP_RETENTION_AUDIT_LOGS_DAYS (padrão: 90 dias).',
      logsAutoTitlePrefix: 'Limpeza automática ativa • retenção de ',
      logsAutoDescBefore:
        'Os logs de auditoria armazenam apenas metadados leves (sem binários) e são removidos automaticamente após ',
      logsAutoDescAfter: ' pela rotina agendada de limpeza.',
      logsOffTitle: 'Limpeza automática desativada • retenção permanente',
      logsOffDesc:
        'Os logs de auditoria não estão configurados para expiração automática e permanecem armazenados indefinidamente. Configure APP_RETENTION_AUDIT_LOGS_DAYS (> 0) para ativar a limpeza periódica.',
      genLightTitle: 'Sem gravação de cópia (modo leve)',
      genLightDescPrefix:
        'O documento é entregue em streaming sem ocupar espaço no GridFS. Apenas os metadados da geração ficam registrados nos Logs de Auditoria',
      genLightKeptPrefix: ' (mantidos por ',
      genCopyNullTitle: 'Cópia será armazenada no Histórico (GridFS)',
      genCopyNullDesc:
        'O arquivo binário gerado e o JSON de entrada serão salvos no MongoDB GridFS, sujeitos à política de retenção configurada na API ou exclusão manual no Histórico.',
      genCopyAutoTitlePrefix: 'Cópia salva no Histórico • remoção automática após ',
      genCopyAutoDescBefore:
        'O arquivo binário completo e o JSON de entrada serão gravados no MongoDB GridFS e removidos automaticamente após ',
      genCopyAutoDescAfter: ', podendo também ser excluídos manualmente no Histórico.',
      genCopyOffTitle: 'Cópia salva no Histórico • sem remoção automática',
      genCopyOffDesc:
        'A expiração automática está desativada (APP_RETENTION_GENERATED_DOCUMENTS_DAYS = 0). O arquivo completo e o JSON de entrada permanecerão no MongoDB GridFS até exclusão manual na tela de Histórico.',
    },
  },
  en: {
    langToggleAria: 'Switch language to Portuguese',
    langToggleTitle: 'Mudar para Português',
    shell: {
      brandSubtitle: 'Templates & Documents',
      openMenuAria: 'Open menu',
      themeToLight: 'Switch to light theme',
      themeToDark: 'Switch to dark theme',
      allRightsReserved: 'All rights reserved.',
      developedBy: 'Developed by',
      mitLicense: 'MIT License',
      nav: {
        home: 'Home',
        templates: 'Templates',
        generate: 'Generate Document',
        history: 'History',
        logs: 'Audit Logs',
        examples: 'Examples & Syntax',
      },
    },
    paginator: {
      itemsPerPage: 'Items per page:',
      nextPage: 'Next page',
      previousPage: 'Previous page',
      firstPage: 'First page',
      lastPage: 'Last page',
      ofWord: 'of',
    },
    common: {
      close: 'Close',
      cancel: 'Cancel',
      confirm: 'Confirm',
      delete: 'Delete',
      filter: 'Filter',
      clear: 'Clear',
      refresh: 'Refresh',
      copy: 'Copy',
      actions: 'Actions',
      status: 'Status',
    },
    home: {
      eyebrow: 'Multi-Format Document Platform',
      heroTitle: 'Centralize templates and generate dynamic documents in seconds',
      heroDescBefore: '',
      heroDescStrong1: 'RSS Document Generator',
      heroDescMiddle1: ' manages enterprise templates with ',
      heroDescStrong2: 'automatic variable extraction',
      heroDescMiddle2: ', ',
      heroDescStrong3: 'binary streaming',
      heroDescMiddle3: ' generation, conversion to ',
      heroDescStrong4: 'PDF, PDF/A-2b, and PDF/UA',
      heroDescMiddle4: ', native ',
      heroDescStrong5: 'Base64 image embedding',
      heroDescAfter: ', optional MongoDB GridFS history, and complete audit logs.',
      manageTemplatesBtn: 'Manage Templates',
      generateDocBtn: 'Generate Document',
      examplesSyntaxBtn: 'Examples & Syntax',
      howItWorksTitle: 'How it works',
      howItWorksSubtitle: 'From template upload to final document in 3 simple steps.',
      formatsTitle: 'Supported formats',
      formatsSubtitle:
        '8 template formats with smart Base64 image conversion, PDF/A for long-term archiving, and encoding control for integrations.',
      downloadSamplesBtn: 'Download sample files',
      base64ImagesCap: 'Base64 Images',
      exploreModulesTitle: 'Explore modules',
      exploreModulesSubtitle: 'Jump straight into any area of the application.',
      workflowSteps: [
        {
          number: '01',
          icon: 'cloud_upload',
          title: 'Register your templates',
          description:
            'Upload DOCX, ODT, XLSX, ODS, HTML, XML, CSV, or TXT models. The API analyzes the file on upload and automatically extracts variables, images, lists, tables, and conditional blocks.',
        },
        {
          number: '02',
          icon: 'data_object',
          title: 'Fill with JSON data',
          description:
            'Use the auto-generated sample payload for the template, include Base64 images (converted to each file format natively), and configure PDF/UA, charset, or line endings.',
        },
        {
          number: '03',
          icon: 'download_done',
          title: 'Generate, download & audit',
          description:
            'Receive the ready document via binary streaming, optionally save copies in History (MongoDB GridFS), and track every operation in Audit Logs with Request ID correlation.',
        },
      ],
      formats: {
        DOCX: {
          label: 'Word',
          summary: 'Contracts, reports, and statements with dynamic tables, lists, and images.',
        },
        ODT: {
          label: 'LibreOffice Writer',
          summary: 'ISO/IEC 26300 open standard with native binary images and page breaks.',
        },
        XLSX: {
          label: 'Excel',
          summary:
            'Spreadsheets preserving styles and formulas, jx:each lists, multi-sheet tabs, and native images.',
        },
        ODS: {
          label: 'LibreOffice Calc',
          summary: 'ISO/IEC 26300 open spreadsheet with row repetition and native cell images.',
        },
        HTML: {
          label: 'HTML & Email',
          summary: 'CSS/Flex/Grid layouts rendered via Chromium to PDF or XSS-safe HTML.',
        },
        XML: {
          label: 'Structured XML',
          summary:
            'Structured integrations (NF-e, eSocial, SOAP) with auto-escape and flexible encoding.',
        },
        CSV: {
          label: 'Tabular CSV',
          summary: 'Excel-friendly tabular exports (UTF-8 with BOM, Latin-1, and CRLF).',
        },
        TXT: {
          label: 'Plain Text',
          summary: 'Plain-text reports, messages, and fixed-width legacy files (CNAB/SPED).',
        },
      },
      shortcuts: [
        {
          icon: 'description',
          title: 'Templates',
          description:
            'Create, edit, replace files, download the original model, and inspect every detected variable.',
          route: '/templates',
          cta: 'Open Templates',
        },
        {
          icon: 'bolt',
          title: 'Generate Document',
          description:
            'Test any template with ready-to-use sample JSON, Image → Base64 helper, and PDF/A, PDF/UA, and charset options.',
          route: '/generate',
          cta: 'Go to Generator',
        },
        {
          icon: 'history',
          title: 'History',
          description:
            'Browse copies saved with storeCopy, inspect the JSON used for generation, re-download files, and view the configured retention rule.',
          route: '/history',
          cta: 'View History',
        },
        {
          icon: 'receipt_long',
          title: 'Audit Logs',
          description:
            'Track template creations, updates, deletions, document generations (with or without copy), and failures filtered by event or status.',
          route: '/logs',
          cta: 'View Audit Logs',
        },
        {
          icon: 'menu_book',
          title: 'Examples & Syntax',
          description:
            'Browse supported syntax rules across all 8 formats and download working sample files ready for upload.',
          route: '/examples',
          cta: 'Explore Examples',
        },
      ],
    },
    templates: {
      title: 'Templates',
      subtitle:
        'Manage Word, OpenDocument, Excel, HTML, XML, CSV, and TXT templates with automatic variable extraction.',
      newTemplateBtn: 'New Template',
      newTemplateTooltip: 'Upload a new template',
      searchLabel: 'Search by name or code',
      searchPlaceholder: 'e.g. contract',
      typeLabel: 'Type',
      allTypes: 'All',
      emptyTitle: 'No templates found',
      emptyDesc:
        'Upload your first file (.docx, .odt, .xlsx, .ods, .html, .xml, .csv, or .txt) or adjust the filters.',
      colTemplate: 'Template',
      colType: 'Type',
      colVariables: 'Extracted variables',
      noVariables: 'No variables',
      colFile: 'File',
      colUpdatedAt: 'Updated at',
      generateTooltip: 'Generate document',
      downloadTooltip: 'Download original template',
      editTooltip: 'Edit template',
      deleteTooltip: 'Delete template',
      loadError: 'Error loading templates.',
      updatedToastPrefix: 'Template "',
      updatedToastSuffix: '" updated!',
      uploadedToastSuffix: '" uploaded!',
      downloadError: 'Error downloading original template.',
      deleteDialogTitle: 'Delete template',
      deleteDialogBefore: 'Are you sure you want to delete template "',
      deleteDialogAfter: ')?',
      deletedToast: 'Template deleted successfully.',
      deleteError: 'Error deleting template.',
      fieldsPrefix: ' • Fields: ',
      repeatableTag: ' • List/Repeatable',
      dialog: {
        editTitle: 'Edit Template',
        newTitle: 'New Template',
        nameLabel: 'Template name',
        namePlaceholder: 'e.g. Standard Contract',
        nameRequired: 'Name is required.',
        nameMax: 'Maximum 120 characters.',
        codeLabel: 'Unique code (optional)',
        codePlaceholder: 'e.g. standard-contract',
        codeHint: 'Letters, numbers, dot, hyphen, or underscore. Auto-generated if blank.',
        codeMax: 'Maximum 80 characters.',
        codePattern: 'Use only letters, numbers, dot, hyphen, or underscore.',
        descLabel: 'Description (optional)',
        descPlaceholder: 'Describe the purpose of this template...',
        descMax: 'Maximum 500 characters.',
        changeFileBtn: 'Change file',
        replaceFileBtn: 'Replace file (optional)',
        selectFileBtn: 'Select file *',
        currentFilePrefix: 'Current: ',
        acceptedFormatsPrefix: 'Accepted formats: ',
        saveChangesBtn: 'Save changes',
        uploadBtn: 'Upload template',
        saveError: 'Error saving template.',
      },
    },
    generator: {
      title: 'Generate Document',
      subtitle:
        'Pick a registered template, fill the JSON payload, and download the generated document.',
      templateLabel: 'Template',
      outputFormatLabel: 'Output format',
      fileNameLabel: 'Output file name (optional)',
      fileNamePlaceholder: 'e.g. client-contract',
      storeCopyLabel: 'Store copy in history',
      pdfUaLabel: 'PDF/UA Accessibility (ISO 14289)',
      charsetLabel: 'Encoding (charset)',
      lineEndingLabel: 'Line ending',
      charsetUtf8: 'UTF-8 (Default)',
      charsetUtf8Bom: 'UTF-8 with BOM (Excel)',
      charsetLatin1: 'ISO-8859-1 (Latin-1)',
      charsetWin1252: 'Windows-1252 (CP1252)',
      lineEndingLf: 'LF (Linux / macOS)',
      lineEndingCrlf: 'CRLF (Windows / Legacy)',
      pdfaLabel: 'PDF/A-2b (Archiving)',
      selectTemplateError: 'Select a template.',
      jsonObjectError: 'Data field must be a JSON object ({ ... }).',
      jsonSyntaxError: 'Invalid JSON syntax.',
      dataHeading: 'Template data (JSON)',
      dataSubBefore: 'Map sent in the API ',
      dataSubAfter: ' field.',
      imageToBase64Btn: 'Image → Base64',
      imageToBase64Tooltip:
        'Converts a local image into a Base64 Data URI and copies it to clipboard',
      loadExampleBtn: 'Load sample',
      loadExampleTooltip: 'Fills the editor with the template sample JSON',
      formatBtn: 'Format',
      formatTooltip: 'Pretty-prints and validates current JSON',
      generatingBtn: 'Generating document...',
      generateBtn: 'Generate & Download',
      varsHeading: 'Template variables',
      noVarsDetected: 'No variables detected in this template.',
      repeatableTag: 'List / Repeatable',
      selectTemplateHint: 'Select a template to view expected variables and compatible formats.',
      loadTemplatesError: 'Error loading templates for generation.',
      loadExampleError: 'Could not load sample JSON.',
      invalidJsonToast: 'Invalid JSON. Check quotes and commas.',
      imageCopiedBefore: 'Image "',
      imageCopiedAfter: '" converted to Base64 and copied to clipboard!',
      imageCopyError: 'Could not convert/copy image.',
      copySavedPrefix: ' • Copy saved (ID: ',
      docGeneratedBefore: 'Document "',
      docGeneratedAfter: '" generated!',
      generateError: 'Failed to generate document.',
    },
    history: {
      title: 'Document History',
      subtitleBefore: 'Copies generated with ',
      subtitleAfter: ' stored in MongoDB GridFS.',
      reloadTooltip: 'Reload history',
      filterCodeLabel: 'Filter by template code',
      filterCodePlaceholder: 'e.g. standard-contract',
      emptyTitle: 'No stored copies',
      emptyDesc:
        'Enable "Store copy in history" when generating a document to keep it available here.',
      colFile: 'Generated file',
      colTemplate: 'Template',
      colFormat: 'Format',
      colSize: 'Size',
      colCreatedAt: 'Generated at',
      viewAuditTooltip: 'View audit payload (inputData)',
      downloadTooltip: 'Download stored copy',
      removeTooltip: 'Delete copy',
      loadError: 'Error loading document history.',
      downloadError: 'Error downloading stored document.',
      deleteDialogTitle: 'Delete stored copy',
      deleteDialogBefore: 'Are you sure you want to permanently delete "',
      deleteDialogAfter:
        '"? The GridFS file and input JSON will be removed while keeping the lightweight entry in Audit Logs.',
      deletedToast: 'Copy deleted successfully.',
      deleteError: 'Error deleting copy.',
      auditDialogTitlePrefix: 'Audit data — ',
    },
    auditLogs: {
      title: 'Audit Logs',
      subtitleBefore:
        'Automatic record of template creations, updates, deletions, and document generations (with or without ',
      subtitleAfter: ').',
      reloadTooltip: 'Reload audit logs',
      eventLabel: 'Event',
      templateCodeLabel: 'Template code',
      templateCodePlaceholder: 'e.g. standard-contract',
      allEvents: 'All events',
      allStatuses: 'All statuses',
      statusSuccess: 'Success',
      statusError: 'Error',
      eventCreated: 'Template created',
      eventUpdated: 'Template updated',
      eventDeleted: 'Template deleted',
      eventGenerated: 'Document generated',
      eventFailed: 'Generation failed',
      emptyTitle: 'No logs found',
      emptyDesc:
        'Template creation, update, deletion, and document generation events will appear here.',
      colDateTime: 'Date / Time',
      colDetails: 'Details',
      copySavedTooltipPrefix: 'Copy stored in history (ID: ',
      streamOnlyTooltip: 'Streamed only (storeCopy = false)',
      copySavedChip: 'Copy saved',
      noCopyChip: 'No copy',
      copyRequestIdTooltip: 'Copy Request ID',
      loadError: 'Error loading audit logs.',
      requestIdCopiedToast: 'Request ID copied!',
      requestIdCopyError: 'Could not copy Request ID.',
    },
    examples: {
      title: 'Template Examples & Syntax',
      subtitle: 'Browse accepted syntax for each format and download ready-to-upload sample files.',
      emptyTitle: 'Could not load examples',
      emptyDesc: 'Verify the API is reachable and try again.',
      retryBtn: 'Try again',
      enginePrefix: 'Engine: ',
      downloadBtnPrefix: 'Download ',
      downloadTooltip: 'Download sample file ready for upload',
      syntaxRulesHeading: 'Syntax rules',
      templateContentPrefix: 'Template content',
      copyTemplateTooltip: 'Copy template content',
      templateCopiedToast: 'Template copied!',
      sampleJsonHeading: 'Sample JSON',
      copyJsonBtn: 'Copy JSON',
      copyJsonTooltip: 'Copy sample JSON',
      jsonCopiedToast: 'Sample JSON copied!',
      loadError: 'Error loading example guides.',
      downloadError: 'Error downloading sample file.',
      copyError: 'Could not copy to clipboard.',
    },
    retention: {
      daySingular: '1 day',
      dayPlural: 'days',
      scheduledRoutinePrefix: 'Scheduled cleanup: ',
      batchSizeMiddle: ' • up to ',
      batchSizeSuffix: ' records per batch',
      historyNullTitle: 'Stored copies retention policy',
      historyNullDesc:
        'Saved copies store the full file in MongoDB GridFS and only expire automatically when APP_RETENTION_GENERATED_DOCUMENTS_DAYS is set (> 0). Otherwise they remain until manual deletion.',
      historyAutoTitlePrefix: 'Auto-cleanup enabled • retention of ',
      historyAutoDescBefore:
        'Copies saved in history (GridFS binary + input JSON) are automatically removed after ',
      historyAutoDescAfter:
        '. You can also delete any item manually at any time — the lightweight record remains in Audit Logs.',
      historyOffTitle: 'Auto-cleanup disabled • permanent retention',
      historyOffDesc:
        'Copies stored in MongoDB GridFS do not expire automatically and remain saved until manually deleted. In production, configuring APP_RETENTION_GENERATED_DOCUMENTS_DAYS (e.g. 30 days) is recommended.',
      logsNullTitle: 'Audit logs retention policy',
      logsNullDesc:
        'Audit logs store only lightweight metadata (no generated binary) and follow the cleanup period defined in APP_RETENTION_AUDIT_LOGS_DAYS (default: 90 days).',
      logsAutoTitlePrefix: 'Auto-cleanup enabled • retention of ',
      logsAutoDescBefore:
        'Audit logs store only lightweight metadata (no binaries) and are automatically removed after ',
      logsAutoDescAfter: ' by the scheduled cleanup job.',
      logsOffTitle: 'Auto-cleanup disabled • permanent retention',
      logsOffDesc:
        'Audit logs are not configured for automatic expiration and are kept indefinitely. Set APP_RETENTION_AUDIT_LOGS_DAYS (> 0) to enable periodic cleanup.',
      genLightTitle: 'No copy stored (lightweight mode)',
      genLightDescPrefix:
        'The document is streamed directly without using GridFS storage. Only generation metadata is recorded in Audit Logs',
      genLightKeptPrefix: ' (kept for ',
      genCopyNullTitle: 'Copy will be stored in History (GridFS)',
      genCopyNullDesc:
        'The generated binary file and input JSON will be saved in MongoDB GridFS, subject to the configured API retention policy or manual deletion in History.',
      genCopyAutoTitlePrefix: 'Copy saved in History • auto-removal after ',
      genCopyAutoDescBefore:
        'The full binary file and input JSON will be stored in MongoDB GridFS and automatically removed after ',
      genCopyAutoDescAfter: ', and can also be deleted manually in History.',
      genCopyOffTitle: 'Copy saved in History • no automatic removal',
      genCopyOffDesc:
        'Automatic expiration is disabled (APP_RETENTION_GENERATED_DOCUMENTS_DAYS = 0). The full file and input JSON will remain in MongoDB GridFS until manually deleted in History.',
    },
  },
};
