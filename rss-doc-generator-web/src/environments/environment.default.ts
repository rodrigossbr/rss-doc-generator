import { AppEnvironment } from '@core/models';

export const environment: AppEnvironment = {
  name: 'local',
  production: false,
  apiUrl: 'http://localhost:8080/api/v1',
  swaggerUrl: 'http://localhost:8080/swagger-ui.html',
};
