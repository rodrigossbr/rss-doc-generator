import { Component, computed, input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { RetentionPolicyResponse } from '@core/models';

export type RetentionNoticeScope = 'history' | 'audit-logs' | 'generator';

type NoticeTone = 'info' | 'warn' | 'neutral';

interface RetentionNoticeContent {
  tone: NoticeTone;
  icon: string;
  title: string;
  description: string;
  meta: string | null;
}

@Component({
  selector: 'app-retention-notice',
  imports: [MatIconModule],
  templateUrl: './retention-notice.component.html',
  styleUrl: './retention-notice.component.scss',
})
export class RetentionNoticeComponent {
  public readonly scope = input.required<RetentionNoticeScope>();
  public readonly policy = input<RetentionPolicyResponse | null>(null);
  public readonly storeCopyEnabled = input(false);

  protected readonly content = computed<RetentionNoticeContent>(() => {
    const policy = this.policy();
    switch (this.scope()) {
      case 'history':
        return this.buildHistoryContent(policy);
      case 'audit-logs':
        return this.buildAuditLogsContent(policy);
      case 'generator':
        return this.buildGeneratorContent(policy, this.storeCopyEnabled());
    }
  });

  private buildHistoryContent(policy: RetentionPolicyResponse | null): RetentionNoticeContent {
    if (!policy) {
      return {
        tone: 'neutral',
        icon: 'info',
        title: 'Regra de remoção das cópias armazenadas',
        description:
          'Cópias salvas gravam o arquivo completo no MongoDB GridFS e só expiram automaticamente quando APP_RETENTION_GENERATED_DOCUMENTS_DAYS está configurado (> 0). Caso contrário, permanecem até exclusão manual.',
        meta: null,
      };
    }

    if (policy.generatedDocumentsAutoCleanupEnabled) {
      const period = this.formatDays(policy.generatedDocumentsDays);
      return {
        tone: 'info',
        icon: 'auto_delete',
        title: `Remoção automática ativa • retenção de ${period}`,
        description: `Cópias salvas no histórico (arquivo binário no GridFS + JSON de entrada) são removidas automaticamente após ${period}. Você também pode excluir qualquer item manualmente a qualquer momento — o registro leve é preservado nos Logs de Auditoria.`,
        meta: `Rotina agendada: ${policy.cleanupCron} • até ${policy.batchSize} registros por lote`,
      };
    }

    return {
      tone: 'warn',
      icon: 'warning_amber',
      title: 'Remoção automática desativada • retenção permanente',
      description:
        'As cópias armazenadas no MongoDB GridFS não expiram automaticamente e permanecem salvas até exclusão manual. Em produção, recomenda-se configurar APP_RETENTION_GENERATED_DOCUMENTS_DAYS (ex.: 30 dias) para evitar crescimento contínuo do banco.',
      meta: 'APP_RETENTION_GENERATED_DOCUMENTS_DAYS = 0',
    };
  }

  private buildAuditLogsContent(policy: RetentionPolicyResponse | null): RetentionNoticeContent {
    if (!policy) {
      return {
        tone: 'neutral',
        icon: 'info',
        title: 'Regra de remoção dos logs de auditoria',
        description:
          'Os logs de auditoria registram apenas metadados leves (sem o arquivo gerado) e seguem o prazo de limpeza definido em APP_RETENTION_AUDIT_LOGS_DAYS (padrão: 90 dias).',
        meta: null,
      };
    }

    if (policy.auditLogsAutoCleanupEnabled) {
      const period = this.formatDays(policy.auditLogsDays);
      return {
        tone: 'info',
        icon: 'schedule',
        title: `Limpeza automática ativa • retenção de ${period}`,
        description: `Os logs de auditoria armazenam apenas metadados leves (sem binários) e são removidos automaticamente após ${period} pela rotina agendada de limpeza.`,
        meta: `Rotina agendada: ${policy.cleanupCron} • até ${policy.batchSize} registros por lote`,
      };
    }

    return {
      tone: 'warn',
      icon: 'warning_amber',
      title: 'Limpeza automática desativada • retenção permanente',
      description:
        'Os logs de auditoria não estão configurados para expiração automática e permanecem armazenados indefinidamente. Configure APP_RETENTION_AUDIT_LOGS_DAYS (> 0) para ativar a limpeza periódica.',
      meta: 'APP_RETENTION_AUDIT_LOGS_DAYS = 0',
    };
  }

  private buildGeneratorContent(
    policy: RetentionPolicyResponse | null,
    storeCopyEnabled: boolean,
  ): RetentionNoticeContent {
    if (!storeCopyEnabled) {
      const auditSuffix = policy?.auditLogsAutoCleanupEnabled
        ? ` (mantidos por ${this.formatDays(policy.auditLogsDays)}).`
        : '.';
      return {
        tone: 'neutral',
        icon: 'cloud_off',
        title: 'Sem gravação de cópia (modo leve)',
        description: `O documento é entregue em streaming sem ocupar espaço no GridFS. Apenas os metadados da geração ficam registrados nos Logs de Auditoria${auditSuffix}`,
        meta: null,
      };
    }

    if (!policy) {
      return {
        tone: 'info',
        icon: 'inventory_2',
        title: 'Cópia será armazenada no Histórico (GridFS)',
        description:
          'O arquivo binário gerado e o JSON de entrada serão salvos no MongoDB GridFS, sujeitos à política de retenção configurada na API ou exclusão manual no Histórico.',
        meta: null,
      };
    }

    if (policy.generatedDocumentsAutoCleanupEnabled) {
      const period = this.formatDays(policy.generatedDocumentsDays);
      return {
        tone: 'info',
        icon: 'inventory_2',
        title: `Cópia salva no Histórico • remoção automática após ${period}`,
        description: `O arquivo binário completo e o JSON de entrada serão gravados no MongoDB GridFS e removidos automaticamente após ${period}, podendo também ser excluídos manualmente no Histórico.`,
        meta: `Rotina agendada: ${policy.cleanupCron}`,
      };
    }

    return {
      tone: 'warn',
      icon: 'warning_amber',
      title: 'Cópia salva no Histórico • sem remoção automática',
      description:
        'A expiração automática está desativada (APP_RETENTION_GENERATED_DOCUMENTS_DAYS = 0). O arquivo completo e o JSON de entrada permanecerão no MongoDB GridFS até exclusão manual na tela de Histórico.',
      meta: null,
    };
  }

  private formatDays(days: number): string {
    return days === 1 ? '1 dia' : `${days} dias`;
  }
}
