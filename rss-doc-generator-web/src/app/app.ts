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
  protected readonly isHandset = signal(false);
  protected readonly isDarkTheme = computed(() => this.themeStore.isDark());
  protected readonly envBadge = environment.production ? null : environment.name.toUpperCase();
  protected readonly envClass = `env-badge env-${environment.name}`;
  protected readonly swaggerUrl = environment.swaggerUrl;
  protected readonly currentYear = new Date().getFullYear();
  protected readonly appVersion = appVersion;

  protected readonly navItems: NavItem[] = [
    { label: 'Início', route: '/home', icon: 'home' },
    { label: 'Templates', route: '/templates', icon: 'description' },
    { label: 'Gerar Documento', route: '/generate', icon: 'bolt' },
    { label: 'Histórico', route: '/history', icon: 'history' },
    { label: 'Logs de Auditoria', route: '/logs', icon: 'receipt_long' },
    { label: 'Exemplos & Sintaxe', route: '/examples', icon: 'menu_book' },
  ];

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
