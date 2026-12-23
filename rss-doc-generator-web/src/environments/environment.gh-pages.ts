import { AppEnvironment } from '@core/models';
import { environment as environmentDefault } from './environment.default';

export const environment: AppEnvironment = {
  ...environmentDefault,
  name: 'prod',
  production: true,
  apiUrl: 'https://rss-doc-generator-api-906174670519.us-central1.run.app/api/v1',
  swaggerUrl: 'https://rss-doc-generator-api-906174670519.us-central1.run.app/swagger-ui.html',
};
