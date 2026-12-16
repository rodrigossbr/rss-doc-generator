import { AppEnvironment } from '@core/models';
import { environment as environmentDefault } from './environment.default';

export const environment: AppEnvironment = {
  ...environmentDefault,
  name: 'hml',
  apiUrl: '/api/v1',
  swaggerUrl: '/swagger-ui.html',
};
