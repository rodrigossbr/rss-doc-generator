import { AppEnvironment } from '@core/models';
import { environment as environmentDefault } from './environment.default';

export const environment: AppEnvironment = {
  ...environmentDefault,
  name: 'prod',
  production: true,
  apiUrl: '/api/v1',
  swaggerUrl: null,
};
