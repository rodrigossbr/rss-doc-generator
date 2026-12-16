import { ChangeDetectionStrategy, Component, input, model, output } from '@angular/core';
import { FormCheckboxControl } from '@angular/forms/signals';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';

@Component({
  selector: 'app-toggle-input',
  imports: [MatSlideToggleModule],
  templateUrl: './toggle-input.component.html',
  styleUrl: './toggle-input.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ToggleInputComponent implements FormCheckboxControl {
  // Contrato FormCheckboxControl / FormUiControl
  public readonly checked = model<boolean>(false);
  public readonly disabled = input<boolean>(false);
  public readonly touch = output();

  // Atributos de UI
  public readonly label = input.required<string>();

  protected onChange(nextValue: boolean): void {
    this.checked.set(nextValue);
  }

  protected onBlur(): void {
    this.touch.emit();
  }
}
