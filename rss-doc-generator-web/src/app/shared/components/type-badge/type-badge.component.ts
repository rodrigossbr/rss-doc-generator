import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { OutputFormat, TemplateType } from '@core/models';

@Component({
  selector: 'app-type-badge',
  templateUrl: './type-badge.component.html',
  styleUrl: './type-badge.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TypeBadgeComponent {
  public readonly type = input.required<OutputFormat | TemplateType>();

  protected readonly badgeClass = computed(() => `type-badge type-${this.type().toLowerCase()}`);

  protected readonly displayLabel = computed(() =>
    this.type() === 'PDFA' ? 'PDF/A' : this.type(),
  );
}
