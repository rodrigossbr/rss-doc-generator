import { DOCUMENT } from '@angular/common';
import { TestBed } from '@angular/core/testing';
import { ThemeStoreService } from './theme-store.service';

describe('ThemeStoreService', () => {
  const storageKey = 'rss-doc-generator:theme';

  const resetDomTheme = (): void => {
    localStorage.removeItem(storageKey);
    document.documentElement.classList.remove('dark-theme', 'light-theme');
    document.documentElement.style.colorScheme = '';
  };

  beforeEach(resetDomTheme);
  afterEach(resetDomTheme);

  it('should default to dark theme, toggle to light and persist to localStorage', () => {
    TestBed.configureTestingModule({});
    const service = TestBed.inject(ThemeStoreService);
    const doc = TestBed.inject(DOCUMENT);
    TestBed.tick();

    expect(service.mode()).toBe('dark');
    expect(service.isDark()).toBe(true);
    expect(doc.documentElement.classList.contains('dark-theme')).toBe(true);
    expect(doc.documentElement.classList.contains('light-theme')).toBe(false);
    expect(doc.documentElement.style.colorScheme).toBe('dark');

    service.toggle();
    TestBed.tick();

    expect(service.mode()).toBe('light');
    expect(service.isDark()).toBe(false);
    expect(doc.documentElement.classList.contains('dark-theme')).toBe(false);
    expect(doc.documentElement.classList.contains('light-theme')).toBe(true);
    expect(doc.documentElement.style.colorScheme).toBe('light');
    expect(localStorage.getItem(storageKey)).toContain('"light"');

    service.toggle();
    TestBed.tick();

    expect(service.mode()).toBe('dark');
    expect(service.isDark()).toBe(true);
    expect(doc.documentElement.classList.contains('dark-theme')).toBe(true);
    expect(doc.documentElement.classList.contains('light-theme')).toBe(false);
  });

  it('should hydrate light theme from localStorage on initialization', () => {
    localStorage.setItem(storageKey, JSON.stringify({ mode: 'light' }));

    TestBed.configureTestingModule({});
    const service = TestBed.inject(ThemeStoreService);
    const doc = TestBed.inject(DOCUMENT);
    TestBed.tick();

    expect(service.mode()).toBe('light');
    expect(service.isDark()).toBe(false);
    expect(doc.documentElement.classList.contains('dark-theme')).toBe(false);
    expect(doc.documentElement.classList.contains('light-theme')).toBe(true);
    expect(doc.documentElement.style.colorScheme).toBe('light');
  });
});
