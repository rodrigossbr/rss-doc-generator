import { Component, effect, input, model, output, signal, viewChild } from '@angular/core';
import { FormValueControl, ValidationError } from '@angular/forms/signals';
import { MatFormFieldModule, SubscriptSizing } from '@angular/material/form-field';
import { MatInput, MatInputModule } from '@angular/material/input';
import { SignalErrorStateMatcher } from '../models/signal-error-state-matcher';

@Component({
  selector: 'app-textarea-input',
  imports: [MatFormFieldModule, MatInputModule],
  templateUrl: './textarea-input.component.html',
  styleUrl: './textarea-input.component.scss',
})
export class TextareaInputComponent implements FormValueControl<string> {
  // Contrato FormValueControl / FormUiControl
  public readonly value = model<string>('');
  public readonly disabled = input<boolean>(false);
  public readonly readonly = input<boolean>(false);
  public readonly required = input<boolean>(false);
  public readonly invalid = input<boolean>(false);
  public readonly touched = input<boolean>(false);
  public readonly maxLength = input<number | undefined>(undefined);
  public readonly errors = input<readonly ValidationError.WithOptionalFieldTree[]>([]);
  public readonly touch = output();

  // Atributos de UI
  public readonly label = input.required<string>();
  public readonly placeholder = input<string>('');
  public readonly hint = input<string>('');
  public readonly rows = input<number>(3);
  public readonly subscriptSizing = input<SubscriptSizing>('fixed');

  protected readonly errorStateMatcher = new SignalErrorStateMatcher(this.invalid, this.touched);
  protected readonly isFocused = signal(false);

  private readonly matInput = viewChild.required(MatInput);

  constructor() {
    effect(() => {
      this.invalid();
      this.touched();
      this.matInput().updateErrorState();
    });
  }

  protected onInput(event: Event): void {
    const target = event.target as HTMLTextAreaElement;
    this.value.set(target.value);
  }

  protected onFocus(): void {
    this.isFocused.set(true);
  }

  protected onBlur(): void {
    this.isFocused.set(false);
    this.touch.emit();
  }
}
