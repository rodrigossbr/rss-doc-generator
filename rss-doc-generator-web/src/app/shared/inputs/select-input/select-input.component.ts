import {
  ChangeDetectionStrategy,
  Component,
  effect,
  input,
  model,
  output,
  viewChild,
} from '@angular/core';
import { FormValueControl, ValidationError } from '@angular/forms/signals';
import { MatFormFieldModule, SubscriptSizing } from '@angular/material/form-field';
import { MatSelect, MatSelectModule } from '@angular/material/select';
import { SelectOption } from '../models/select-option.model';
import { SignalErrorStateMatcher } from '../models/signal-error-state-matcher';

@Component({
  selector: 'app-select-input',
  imports: [MatFormFieldModule, MatSelectModule],
  templateUrl: './select-input.component.html',
  styleUrl: './select-input.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SelectInputComponent<T = string | null> implements FormValueControl<T> {
  // Contrato FormValueControl / FormUiControl
  public readonly value = model.required<T>();
  public readonly disabled = input<boolean>(false);
  public readonly required = input<boolean>(false);
  public readonly invalid = input<boolean>(false);
  public readonly touched = input<boolean>(false);
  public readonly errors = input<readonly ValidationError.WithOptionalFieldTree[]>([]);
  public readonly touch = output();

  // Atributos de UI
  public readonly label = input.required<string>();
  public readonly options = input.required<readonly SelectOption<T>[]>();
  public readonly hint = input<string>('');
  public readonly subscriptSizing = input<SubscriptSizing>('fixed');

  protected readonly errorStateMatcher = new SignalErrorStateMatcher(this.invalid, this.touched);

  private readonly matSelect = viewChild.required(MatSelect);

  constructor() {
    effect(() => {
      this.invalid();
      this.touched();
      this.matSelect().updateErrorState();
    });
  }

  protected onSelectionChange(selected: T): void {
    this.value.set(selected);
  }

  protected onBlur(): void {
    this.touch.emit();
  }
}
