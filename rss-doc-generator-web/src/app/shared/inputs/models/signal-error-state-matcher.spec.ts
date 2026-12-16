import { signal } from '@angular/core';
import { SignalErrorStateMatcher } from './signal-error-state-matcher';

describe('SignalErrorStateMatcher', () => {
  it('should return true only when both invalid and touched signals are true', () => {
    const invalid = signal(false);
    const touched = signal(false);
    const matcher = new SignalErrorStateMatcher(invalid, touched);

    expect(matcher.isErrorState()).toBe(false);

    invalid.set(true);
    expect(matcher.isErrorState()).toBe(false);

    touched.set(true);
    expect(matcher.isErrorState()).toBe(true);

    invalid.set(false);
    expect(matcher.isErrorState()).toBe(false);
  });
});
