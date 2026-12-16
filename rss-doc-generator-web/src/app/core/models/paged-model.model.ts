import { PageMetadata } from './page-metadata.model';

export interface PagedModel<T> {
  content: T[];
  page: PageMetadata;
}
