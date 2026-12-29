import { Component, computed, inject, input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { I18nService } from '@core';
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

  private readonly i18n = inject(I18nService);

  private buildHistoryContent(policy: RetentionPolicyResponse | null): RetentionNoticeContent {
    const r = this.i18n.t().retention;
    if (!policy) {
      return {
        tone: 'neutral',
        icon: 'info',
        title: r.historyNullTitle,
        description: r.historyNullDesc,
        meta: null,
      };
    }

    if (policy.generatedDocumentsAutoCleanupEnabled) {
      const period = this.formatDays(policy.generatedDocumentsDays);
      return {
        tone: 'info',
        icon: 'auto_delete',
        title: `${r.historyAutoTitlePrefix}${period}`,
        description: `${r.historyAutoDescBefore}${period}${r.historyAutoDescAfter}`,
        meta: `${r.scheduledRoutinePrefix}${policy.cleanupCron}${r.batchSizeMiddle}${policy.batchSize}${r.batchSizeSuffix}`,
      };
    }

    return {
      tone: 'warn',
      icon: 'warning_amber',
      title: r.historyOffTitle,
      description: r.historyOffDesc,
      meta: 'APP_RETENTION_GENERATED_DOCUMENTS_DAYS = 0',
    };
  }

  private buildAuditLogsContent(policy: RetentionPolicyResponse | null): RetentionNoticeContent {
    const r = this.i18n.t().retention;
    if (!policy) {
      return {
        tone: 'neutral',
        icon: 'info',
        title: r.logsNullTitle,
        description: r.logsNullDesc,
        meta: null,
      };
    }

    if (policy.auditLogsAutoCleanupEnabled) {
      const period = this.formatDays(policy.auditLogsDays);
      return {
        tone: 'info',
        icon: 'schedule',
        title: `${r.logsAutoTitlePrefix}${period}`,
        description: `${r.logsAutoDescBefore}${period}${r.logsAutoDescAfter}`,
        meta: `${r.scheduledRoutinePrefix}${policy.cleanupCron}${r.batchSizeMiddle}${policy.batchSize}${r.batchSizeSuffix}`,
      };
    }

    return {
      tone: 'warn',
      icon: 'warning_amber',
      title: r.logsOffTitle,
      description: r.logsOffDesc,
      meta: 'APP_RETENTION_AUDIT_LOGS_DAYS = 0',
    };
  }

  private buildGeneratorContent(
    policy: RetentionPolicyResponse | null,
    storeCopyEnabled: boolean,
  ): RetentionNoticeContent {
    const r = this.i18n.t().retention;
    if (!storeCopyEnabled) {
      const auditSuffix = policy?.auditLogsAutoCleanupEnabled
        ? `${r.genLightKeptPrefix}${this.formatDays(policy.auditLogsDays)}).`
        : '.';
      return {
        tone: 'neutral',
        icon: 'cloud_off',
        title: r.genLightTitle,
        description: `${r.genLightDescPrefix}${auditSuffix}`,
        meta: null,
      };
    }

    if (!policy) {
      return {
        tone: 'info',
        icon: 'inventory_2',
        title: r.genCopyNullTitle,
        description: r.genCopyNullDesc,
        meta: null,
      };
    }

    if (policy.generatedDocumentsAutoCleanupEnabled) {
      const period = this.formatDays(policy.generatedDocumentsDays);
      return {
        tone: 'info',
        icon: 'inventory_2',
        title: `${r.genCopyAutoTitlePrefix}${period}`,
        description: `${r.genCopyAutoDescBefore}${period}${r.genCopyAutoDescAfter}`,
        meta: `${r.scheduledRoutinePrefix}${policy.cleanupCron}`,
      };
    }

    return {
      tone: 'warn',
      icon: 'warning_amber',
      title: r.genCopyOffTitle,
      description: r.genCopyOffDesc,
      meta: null,
    };
  }

  private formatDays(days: number): string {
    const r = this.i18n.t().retention;
    return days === 1 ? r.daySingular : `${days} ${r.dayPlural}`;
  }
}
