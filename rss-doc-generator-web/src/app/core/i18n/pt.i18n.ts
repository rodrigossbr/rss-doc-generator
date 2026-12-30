import { RssI18nDictionary } from '@rssbr/i18n-translate';

export default class DocGenPtDictionary implements RssI18nDictionary {
  public static readonly VALUES = {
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
      rangeEmpty: '0 de {{length}}',
      rangeLabel: '{{start}} – {{end}} de {{length}}',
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
      workflowSteps: {
        step1: {
          title: 'Cadastre seus templates',
          description:
            'Envie modelos em DOCX, ODT, XLSX, ODS, HTML, XML, CSV ou TXT. A API analisa o arquivo no upload e extrai automaticamente variáveis, imagens, listas, tabelas e blocos condicionais.',
        },
        step2: {
          title: 'Preencha com dados em JSON',
          description:
            'Use o payload de exemplo gerado automaticamente para o template, inclua imagens em Base64 (convertidas para o formato nativo de cada arquivo) e ajuste PDF/UA, charset ou quebra de linha.',
        },
        step3: {
          title: 'Gere, baixe e audite',
          description:
            'Receba o documento pronto em streaming binário, salve cópias opcionais no Histórico (MongoDB GridFS) e acompanhe cada operação nos Logs de Auditoria com correlação por Request ID.',
        },
      },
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
      shortcuts: {
        templates: {
          title: 'Templates',
          description:
            'Cadastre, edite, substitua arquivos, baixe o modelo original e visualize todas as variáveis detectadas.',
          cta: 'Abrir Templates',
        },
        generate: {
          title: 'Gerar Documento',
          description:
            'Teste qualquer template com JSON de exemplo pronto, auxiliar de Imagem → Base64 e opções de PDF/A, PDF/UA e charset.',
          cta: 'Ir para o Gerador',
        },
        history: {
          title: 'Histórico',
          description:
            'Consulte cópias salvas com storeCopy, inspecione o JSON usado na geração, faça novos downloads e acompanhe a regra de remoção configurada.',
          cta: 'Ver Histórico',
        },
        logs: {
          title: 'Logs de Auditoria',
          description:
            'Acompanhe criações, edições, exclusões, gerações (com ou sem cópia) e falhas filtradas por evento ou status, com limpeza automática configurável.',
          cta: 'Consultar Logs',
        },
        examples: {
          title: 'Exemplos & Sintaxe',
          description:
            'Consulte as marcações aceitas em cada um dos 8 formatos e baixe arquivos funcionais prontos para upload.',
          cta: 'Explorar Exemplos',
        },
      },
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
      updatedToast: 'Template "{{name}}" atualizado!',
      uploadedToast: 'Template "{{name}}" carregado!',
      downloadError: 'Erro ao baixar template original.',
      deleteDialogTitle: 'Excluir template',
      deleteDialogMessage: 'Tem certeza que deseja remover o template "{{name}}" ({{code}})?',
      deletedToast: 'Template removido com sucesso.',
      deleteError: 'Erro ao remover template.',
      fieldsSuffix: ' • Campos: {{fields}}',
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
        currentFile: 'Atual: {{fileName}} ({{size}})',
        acceptedFormats: 'Formatos aceitos: {{formats}}',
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
      imageCopiedToast:
        'Imagem "{{fileName}}" convertida para Base64 e copiada para a área de transferência!',
      imageCopyError: 'Não foi possível converter/copiar a imagem.',
      copySavedSuffix: ' • Cópia salva (ID: {{id}})',
      docGeneratedToast: 'Documento "{{fileName}}" gerado!{{copyInfo}}',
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
      deleteDialogMessage:
        'Tem certeza que deseja excluir permanentemente "{{fileName}}"? O arquivo no GridFS e o JSON de entrada serão removidos, mantendo o registro leve nos Logs de Auditoria.',
      deletedToast: 'Cópia removida com sucesso.',
      deleteError: 'Erro ao remover cópia.',
      auditDialogTitle: 'Dados de auditoria — {{fileName}}',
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
      copySavedTooltip: 'Cópia armazenada no histórico (ID: {{id}})',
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
      engineLabel: 'Motor: {{engine}}',
      downloadBtn: 'Baixar {{fileName}}',
      downloadTooltip: 'Baixar arquivo de exemplo pronto para upload',
      syntaxRulesHeading: 'Regras de sintaxe',
      templateContentHeading: 'Conteúdo do template ({{fileName}})',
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
      daysPlural: '{{days}} dias',
      scheduledRoutine: 'Rotina agendada: {{cron}}',
      scheduledRoutineWithBatch: 'Rotina agendada: {{cron}} • até {{batchSize}} registros por lote',
      historyNullTitle: 'Regra de remoção das cópias armazenadas',
      historyNullDesc:
        'Cópias salvas gravam o arquivo completo no MongoDB GridFS e só expiram automaticamente quando APP_RETENTION_GENERATED_DOCUMENTS_DAYS está configurado (> 0). Caso contrário, permanecem até exclusão manual.',
      historyAutoTitle: 'Remoção automática ativa • retenção de {{period}}',
      historyAutoDesc:
        'Cópias salvas no histórico (arquivo binário no GridFS + JSON de entrada) são removidas automaticamente após {{period}}. Você também pode excluir qualquer item manualmente a qualquer momento — o registro leve é preservado nos Logs de Auditoria.',
      historyOffTitle: 'Remoção automática desativada • retenção permanente',
      historyOffDesc:
        'As cópias armazenadas no MongoDB GridFS não expiram automaticamente e permanecem salvas até exclusão manual. Em produção, recomenda-se configurar APP_RETENTION_GENERATED_DOCUMENTS_DAYS (ex.: 30 dias) para evitar crescimento contínuo do banco.',
      logsNullTitle: 'Regra de remoção dos logs de auditoria',
      logsNullDesc:
        'Os logs de auditoria registram apenas metadados leves (sem o arquivo gerado) e seguem o prazo de limpeza definido em APP_RETENTION_AUDIT_LOGS_DAYS (padrão: 90 dias).',
      logsAutoTitle: 'Limpeza automática ativa • retenção de {{period}}',
      logsAutoDesc:
        'Os logs de auditoria armazenam apenas metadados leves (sem binários) e são removidos automaticamente após {{period}} pela rotina agendada de limpeza.',
      logsOffTitle: 'Limpeza automática desativada • retenção permanente',
      logsOffDesc:
        'Os logs de auditoria não estão configurados para expiração automática e permanecem armazenados indefinidamente. Configure APP_RETENTION_AUDIT_LOGS_DAYS (> 0) para ativar a limpeza periódica.',
      genLightTitle: 'Sem gravação de cópia (modo leve)',
      genLightDesc:
        'O documento é entregue em streaming sem ocupar espaço no GridFS. Apenas os metadados da geração ficam registrados nos Logs de Auditoria.',
      genLightDescWithRetention:
        'O documento é entregue em streaming sem ocupar espaço no GridFS. Apenas os metadados da geração ficam registrados nos Logs de Auditoria (mantidos por {{period}}).',
      genCopyNullTitle: 'Cópia será armazenada no Histórico (GridFS)',
      genCopyNullDesc:
        'O arquivo binário gerado e o JSON de entrada serão salvos no MongoDB GridFS, sujeitos à política de retenção configurada na API ou exclusão manual no Histórico.',
      genCopyAutoTitle: 'Cópia salva no Histórico • remoção automática após {{period}}',
      genCopyAutoDesc:
        'O arquivo binário completo e o JSON de entrada serão gravados no MongoDB GridFS e removidos automaticamente após {{period}}, podendo também ser excluídos manualmente no Histórico.',
      genCopyOffTitle: 'Cópia salva no Histórico • sem remoção automática',
      genCopyOffDesc:
        'A expiração automática está desativada (APP_RETENTION_GENERATED_DOCUMENTS_DAYS = 0). O arquivo completo e o JSON de entrada permanecerão no MongoDB GridFS até exclusão manual na tela de Histórico.',
    },
  } as const;

  public getValues(): typeof DocGenPtDictionary.VALUES {
    return DocGenPtDictionary.VALUES;
  }
}

export type DocGenPtValues = ReturnType<DocGenPtDictionary['getValues']>;

declare module '@rssbr/i18n-translate' {
  // eslint-disable-next-line @typescript-eslint/no-empty-object-type
  interface RssI18nSchema extends DocGenPtValues {}
}
