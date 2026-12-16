import { spawn } from 'node:child_process';
import { existsSync } from 'node:fs';
import { resolve } from 'node:path';
import { pathToFileURL } from 'node:url';

const coverageReport = resolve(process.cwd(), 'coverage/rss-doc-generator-web/index.html');

if (!existsSync(coverageReport)) {
  console.log(`[test:report] Relatório de cobertura não encontrado: ${coverageReport}`);
  process.exit(0);
}

const fileUrl = pathToFileURL(coverageReport).href;
const platform = process.platform;

let command;
let args;
if (platform === 'win32') {
  command = 'cmd';
  args = ['/c', 'start', '', fileUrl];
} else if (platform === 'darwin') {
  command = 'open';
  args = [fileUrl];
} else {
  command = 'xdg-open';
  args = [fileUrl];
}

const child = spawn(command, args, { detached: true, stdio: 'ignore' });
child.unref();

console.log(`[test:report] Relatório de cobertura aberto no navegador: ${coverageReport}`);
console.log(
  '[test:report] Para visualizar o painel interativo do Vitest (testes + cobertura), execute: npm run test:report:vitest',
);
