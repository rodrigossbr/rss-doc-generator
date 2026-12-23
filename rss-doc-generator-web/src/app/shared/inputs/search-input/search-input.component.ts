import { Component, input, model, output, signal } from '@angular/core';
import { FormValueControl } from '@angular/forms/signals';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { IconButtonComponent } from '../../buttons';

@Component({
  selector: 'app-search-input',
  imports: [IconButtonComponent, MatFormFieldModule, MatIconModule, MatInputModule],
  templateUrl: './search-input.component.html',
  styleUrl: './search-input.component.scss',
})
export class SearchInputComponent implements FormValueControl<string> {
  // Contrato FormValueControl / FormUiControl
  public readonly value = model<string>('');
  public readonly disabled = input<boolean>(false);
  public readonly touch = output();

  // Atributos de UI
  public readonly label = input.required<string>();
  public readonly placeholder = input<string>('');
  public readonly submitted = output();

  protected readonly isFocused = signal(false);

  protected onFocus(): void {
    this.isFocused.set(true);
  }

  protected onInput(event: Event): void {
    const target = event.target as HTMLInputElement;
    this.value.set(target.value);
  }

  protected onBlur(): void {
    this.isFocused.set(false);
    this.touch.emit();
  }

  protected clear(): void {
    this.value.set('');
    this.submitted.emit();
  }

  protected submit(): void {
    this.submitted.emit();
  }
}
