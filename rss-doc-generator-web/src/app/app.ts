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
import { I18nService } from '@core';
import { ThemeStoreService } from '@core/services';
import { environment } from '@env/environment';
import { IconButtonComponent } from '@shared';
import { version as appVersion } from '../../package.json';

interface NavItem {
  label: string;
  route: string;
  icon: string;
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
  ],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  protected readonly i18n = inject(I18nService);
  protected readonly isHandset = signal(false);
  protected readonly isDarkTheme = computed(() => this.themeStore.isDark());
  protected readonly envBadge = environment.production ? null : environment.name.toUpperCase();
  protected readonly envClass = `env-badge env-${environment.name}`;
  protected readonly swaggerUrl = environment.swaggerUrl;
  protected readonly currentYear = new Date().getFullYear();
  protected readonly appVersion = appVersion;

  protected readonly navItems = computed<readonly NavItem[]>(() => {
    const nav = this.i18n.t().shell.nav;
    return [
      { label: nav.home, route: '/home', icon: 'home' },
      { label: nav.templates, route: '/templates', icon: 'description' },
      { label: nav.generate, route: '/generate', icon: 'bolt' },
      { label: nav.history, route: '/history', icon: 'history' },
      { label: nav.logs, route: '/logs', icon: 'receipt_long' },
      { label: nav.examples, route: '/examples', icon: 'menu_book' },
    ];
  });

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

  protected toggleTheme(): void {
    this.themeStore.toggle();
  }
}
