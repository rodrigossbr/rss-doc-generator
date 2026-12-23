import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'home',
    pathMatch: 'full',
  },
  {
    path: 'home',
    loadComponent: () =>
      import('@feature/home/home-page/home-page.component').then((m) => m.HomePageComponent),
    title: 'Início • RSS Document Generator',
  },
  {
    path: 'templates',
    loadComponent: () =>
      import('@feature/templates/templates-page/templates-page.component').then(
        (m) => m.TemplatesPageComponent,
      ),
    title: 'Templates • RSS Document Generator',
  },
  {
    path: 'generate',
    loadComponent: () =>
      import('@feature/generator/generator-page/generator-page.component').then(
        (m) => m.GeneratorPageComponent,
      ),
    title: 'Gerar Documento • RSS Document Generator',
  },
  {
    path: 'history',
    loadComponent: () =>
      import('@feature/history/history-page/history-page.component').then(
        (m) => m.HistoryPageComponent,
      ),
    title: 'Histórico • RSS Document Generator',
  },
  {
    path: 'logs',
    loadComponent: () =>
      import('@feature/audit-logs/audit-logs-page/audit-logs-page.component').then(
        (m) => m.AuditLogsPageComponent,
      ),
    title: 'Logs de Auditoria • RSS Document Generator',
  },
  {
    path: 'examples',
    loadComponent: () =>
      import('@feature/examples/examples-page/examples-page.component').then(
        (m) => m.ExamplesPageComponent,
      ),
    title: 'Exemplos & Sintaxe • RSS Document Generator',
  },
  {
    path: '**',
    redirectTo: 'home',
  },
];
