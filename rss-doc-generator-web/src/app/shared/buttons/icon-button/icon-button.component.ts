import { ChangeDetectionStrategy, Component, computed, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { ButtonColor } from '../models/button-color.model';

@Component({
  selector: 'app-icon-button',
  imports: [MatButtonModule, MatIconModule, MatTooltipModule],
  templateUrl: './icon-button.component.html',
  styleUrl: './icon-button.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class IconButtonComponent {
  public readonly icon = input.required<string>();
  public readonly color = input<ButtonColor>('neutral');
  public readonly tooltip = input<string>('');
  public readonly ariaLabel = input<string>('');
  public readonly type = input<'button' | 'submit' | 'reset'>('button');
  public readonly disabled = input<boolean>(false);

  public readonly clicked = output<MouseEvent>();

  protected readonly buttonClass = computed(() => `icon-btn-${this.color()}`);
  protected readonly resolvedAriaLabel = computed(
    () => this.ariaLabel() || this.tooltip() || this.icon(),
  );

  protected handleClick(event: MouseEvent): void {
    if (this.disabled()) {
      return;
    }
    this.clicked.emit(event);
  }
}
