import { DOCUMENT } from '@angular/common';
import { TestBed } from '@angular/core/testing';
import { ThemeStoreService } from './theme-store.service';

describe('ThemeStoreService', () => {
  const storageKey = 'rss-doc-generator:theme';

  beforeEach(() => {
    localStorage.removeItem(storageKey);
    document.documentElement.classList.remove('dark-theme');
    document.documentElement.style.colorScheme = '';
  });

  afterEach(() => {
    localStorage.removeItem(storageKey);
    document.documentElement.classList.remove('dark-theme');
    document.documentElement.style.colorScheme = '';
  });

  it('should default to light theme, toggle to dark and persist to localStorage', () => {
    TestBed.configureTestingModule({});
    const service = TestBed.inject(ThemeStoreService);
    const doc = TestBed.inject(DOCUMENT);
    TestBed.tick();

    expect(service.mode()).toBe('light');
    expect(service.isDark()).toBe(false);
    expect(doc.documentElement.classList.contains('dark-theme')).toBe(false);
    expect(doc.documentElement.style.colorScheme).toBe('light');

    service.toggle();
    TestBed.tick();

    expect(service.mode()).toBe('dark');
    expect(service.isDark()).toBe(true);
    expect(doc.documentElement.classList.contains('dark-theme')).toBe(true);
    expect(doc.documentElement.style.colorScheme).toBe('dark');
    expect(localStorage.getItem(storageKey)).toContain('"dark"');

    service.toggle();
    TestBed.tick();

    expect(service.mode()).toBe('light');
    expect(service.isDark()).toBe(false);
    expect(doc.documentElement.classList.contains('dark-theme')).toBe(false);
  });

  it('should hydrate dark theme from localStorage on initialization', () => {
    localStorage.setItem(storageKey, JSON.stringify({ mode: 'dark' }));

    TestBed.configureTestingModule({});
    const service = TestBed.inject(ThemeStoreService);
    const doc = TestBed.inject(DOCUMENT);
    TestBed.tick();

    expect(service.mode()).toBe('dark');
    expect(service.isDark()).toBe(true);
    expect(doc.documentElement.classList.contains('dark-theme')).toBe(true);
    expect(doc.documentElement.style.colorScheme).toBe('dark');
  });
});
