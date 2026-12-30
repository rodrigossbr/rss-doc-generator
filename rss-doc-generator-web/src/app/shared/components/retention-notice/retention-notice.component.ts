import { Component, computed, inject, input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { RssI18nTranslateService } from '@rssbr/i18n-translate';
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
    this.i18n.lang();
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

  private readonly i18n = inject(RssI18nTranslateService);

  private buildHistoryContent(policy: RetentionPolicyResponse | null): RetentionNoticeContent {
    if (!policy) {
      return {
        tone: 'neutral',
        icon: 'info',
        title: this.i18n.t('retention.historyNullTitle'),
        description: this.i18n.t('retention.historyNullDesc'),
        meta: null,
      };
    }

    if (policy.generatedDocumentsAutoCleanupEnabled) {
      const period = this.formatDays(policy.generatedDocumentsDays);
      return {
        tone: 'info',
        icon: 'auto_delete',
        title: this.i18n.t('retention.historyAutoTitle', { period }),
        description: this.i18n.t('retention.historyAutoDesc', { period }),
        meta: this.i18n.t('retention.scheduledRoutineWithBatch', {
          cron: policy.cleanupCron,
          batchSize: policy.batchSize,
        }),
      };
    }

    return {
      tone: 'warn',
      icon: 'warning_amber',
      title: this.i18n.t('retention.historyOffTitle'),
      description: this.i18n.t('retention.historyOffDesc'),
      meta: 'APP_RETENTION_GENERATED_DOCUMENTS_DAYS = 0',
    };
  }

  private buildAuditLogsContent(policy: RetentionPolicyResponse | null): RetentionNoticeContent {
    if (!policy) {
      return {
        tone: 'neutral',
        icon: 'info',
        title: this.i18n.t('retention.logsNullTitle'),
        description: this.i18n.t('retention.logsNullDesc'),
        meta: null,
      };
    }

    if (policy.auditLogsAutoCleanupEnabled) {
      const period = this.formatDays(policy.auditLogsDays);
      return {
        tone: 'info',
        icon: 'schedule',
        title: this.i18n.t('retention.logsAutoTitle', { period }),
        description: this.i18n.t('retention.logsAutoDesc', { period }),
        meta: this.i18n.t('retention.scheduledRoutineWithBatch', {
          cron: policy.cleanupCron,
          batchSize: policy.batchSize,
        }),
      };
    }

    return {
      tone: 'warn',
      icon: 'warning_amber',
      title: this.i18n.t('retention.logsOffTitle'),
      description: this.i18n.t('retention.logsOffDesc'),
      meta: 'APP_RETENTION_AUDIT_LOGS_DAYS = 0',
    };
  }

  private buildGeneratorContent(
    policy: RetentionPolicyResponse | null,
    storeCopyEnabled: boolean,
  ): RetentionNoticeContent {
    if (!storeCopyEnabled) {
      const description = policy?.auditLogsAutoCleanupEnabled
        ? this.i18n.t('retention.genLightDescWithRetention', {
            period: this.formatDays(policy.auditLogsDays),
          })
        : this.i18n.t('retention.genLightDesc');
      return {
        tone: 'neutral',
        icon: 'cloud_off',
        title: this.i18n.t('retention.genLightTitle'),
        description,
        meta: null,
      };
    }

    if (!policy) {
      return {
        tone: 'info',
        icon: 'inventory_2',
        title: this.i18n.t('retention.genCopyNullTitle'),
        description: this.i18n.t('retention.genCopyNullDesc'),
        meta: null,
      };
    }

    if (policy.generatedDocumentsAutoCleanupEnabled) {
      const period = this.formatDays(policy.generatedDocumentsDays);
      return {
        tone: 'info',
        icon: 'inventory_2',
        title: this.i18n.t('retention.genCopyAutoTitle', { period }),
        description: this.i18n.t('retention.genCopyAutoDesc', { period }),
        meta: this.i18n.t('retention.scheduledRoutine', { cron: policy.cleanupCron }),
      };
    }

    return {
      tone: 'warn',
      icon: 'warning_amber',
      title: this.i18n.t('retention.genCopyOffTitle'),
      description: this.i18n.t('retention.genCopyOffDesc'),
      meta: null,
    };
  }

  private formatDays(days: number): string {
    return days === 1
      ? this.i18n.t('retention.daySingular')
      : this.i18n.t('retention.daysPlural', { days });
  }
}
