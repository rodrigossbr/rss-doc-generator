import { effect, inject, Injectable } from '@angular/core';
import { MatPaginatorIntl } from '@angular/material/paginator';
import { RssI18nTranslateService } from '@rssbr/i18n-translate';

@Injectable()
export class PtBrMatPaginatorIntl extends MatPaginatorIntl {
  public override itemsPerPageLabel = 'Itens por página:';
  public override nextPageLabel = 'Próxima página';
  public override previousPageLabel = 'Página anterior';
  public override firstPageLabel = 'Primeira página';
  public override lastPageLabel = 'Última página';

  private readonly i18n = inject(RssI18nTranslateService);

  constructor() {
    super();
    effect(() => {
      this.i18n.lang();
      this.itemsPerPageLabel = this.i18n.t('paginator.itemsPerPage');
      this.nextPageLabel = this.i18n.t('paginator.nextPage');
      this.previousPageLabel = this.i18n.t('paginator.previousPage');
      this.firstPageLabel = this.i18n.t('paginator.firstPage');
      this.lastPageLabel = this.i18n.t('paginator.lastPage');
      this.changes.next();
    });
  }

  public override getRangeLabel = (page: number, pageSize: number, length: number): string => {
    if (length === 0 || pageSize === 0) {
      return this.i18n.t('paginator.rangeEmpty', { length });
    }
    const startIndex = page * pageSize;
    const endIndex =
      startIndex < length ? Math.min(startIndex + pageSize, length) : startIndex + pageSize;
    return this.i18n.t('paginator.rangeLabel', {
      start: startIndex + 1,
      end: endIndex,
      length,
    });
  };
}
