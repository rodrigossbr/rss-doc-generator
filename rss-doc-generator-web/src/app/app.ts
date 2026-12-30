import { BreakpointObserver, Breakpoints } from '@angular/cdk/layout';
import { NgOptimizedImage } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatDividerModule } from '@angular/material/divider';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { RssI18nKey, RssI18nTranslatePipe, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { ThemeStoreService } from '@core/services';
import { environment } from '@env/environment';
import { IconButtonComponent } from '@shared';
import { version as appVersion } from '../../package.json';

interface NavItem {
  readonly labelKey: RssI18nKey;
  readonly route: string;
  readonly icon: string;
}

@Component({
  selector: 'app-root',
  imports: [
    NgOptimizedImage,
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatSidenavModule,
    MatToolbarModule,
    MatListModule,
    MatIconModule,
    MatButtonModule,
    MatDividerModule,
    IconButtonComponent,
    RssI18nTranslatePipe,
  ],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  protected readonly isHandset = signal(false);
  protected readonly isPt = computed(() => this.i18n.lang() === 'pt');
  protected readonly isDarkTheme = computed(() => this.themeStore.isDark());
  protected readonly envBadge = environment.production ? null : environment.name.toUpperCase();
  protected readonly envClass = `env-badge env-${environment.name}`;
  protected readonly swaggerUrl = environment.swaggerUrl;
  protected readonly currentYear = new Date().getFullYear();
  protected readonly appVersion = appVersion;

  protected readonly navItems: readonly NavItem[] = [
    { labelKey: 'shell.nav.home', route: '/home', icon: 'home' },
    { labelKey: 'shell.nav.templates', route: '/templates', icon: 'description' },
    { labelKey: 'shell.nav.generate', route: '/generate', icon: 'bolt' },
    { labelKey: 'shell.nav.history', route: '/history', icon: 'history' },
    { labelKey: 'shell.nav.logs', route: '/logs', icon: 'receipt_long' },
    { labelKey: 'shell.nav.examples', route: '/examples', icon: 'menu_book' },
  ];

  private readonly i18n = inject(RssI18nTranslateService);
  private readonly breakpointObserver = inject(BreakpointObserver);
  private readonly themeStore = inject(ThemeStoreService);

  constructor() {
    this.breakpointObserver
      .observe([Breakpoints.Handset, Breakpoints.TabletPortrait])
      .pipe(takeUntilDestroyed())
      .subscribe((result) => {
        this.isHandset.set(result.matches);
      });
  }

  protected toggleLang(): void {
    void this.i18n.toggleLang();
  }

  protected toggleTheme(): void {
    this.themeStore.toggle();
  }
}
