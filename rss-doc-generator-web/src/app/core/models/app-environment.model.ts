export interface AppEnvironment {
  name: 'local' | 'dev' | 'hml' | 'test' | 'prod';
  production: boolean;
  apiUrl: string;
  swaggerUrl: string | null;
}
