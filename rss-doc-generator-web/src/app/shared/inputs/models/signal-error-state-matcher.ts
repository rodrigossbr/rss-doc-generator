import { Signal } from '@angular/core';
import { ErrorStateMatcher } from '@angular/material/core';

export class SignalErrorStateMatcher extends ErrorStateMatcher {
  private readonly invalid: Signal<boolean>;
  private readonly touched: Signal<boolean>;

  constructor(invalid: Signal<boolean>, touched: Signal<boolean>) {
    super();
    this.invalid = invalid;
    this.touched = touched;
  }

  public override isErrorState(): boolean {
    return this.invalid() && this.touched();
  }
}
