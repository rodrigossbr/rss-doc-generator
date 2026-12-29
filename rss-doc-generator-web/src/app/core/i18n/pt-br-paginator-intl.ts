import { effect, inject, Injectable } from '@angular/core';
import { MatPaginatorIntl } from '@angular/material/paginator';
import { I18nService } from './i18n.service';

@Injectable()
export class PtBrMatPaginatorIntl extends MatPaginatorIntl {
  public override itemsPerPageLabel = 'Itens por página:';
  public override nextPageLabel = 'Próxima página';
  public override previousPageLabel = 'Página anterior';
  public override firstPageLabel = 'Primeira página';
  public override lastPageLabel = 'Última página';

  private readonly i18n = inject(I18nService);

  constructor() {
    super();
    effect(() => {
      const p = this.i18n.t().paginator;
      this.itemsPerPageLabel = p.itemsPerPage;
      this.nextPageLabel = p.nextPage;
      this.previousPageLabel = p.previousPage;
      this.firstPageLabel = p.firstPage;
      this.lastPageLabel = p.lastPage;
      this.changes.next();
    });
  }

  public override getRangeLabel = (page: number, pageSize: number, length: number): string => {
    const ofWord = this.i18n.t().paginator.ofWord;
    if (length === 0 || pageSize === 0) {
      return `0 ${ofWord} ${length}`;
    }
    const startIndex = page * pageSize;
    const endIndex =
      startIndex < length ? Math.min(startIndex + pageSize, length) : startIndex + pageSize;
    return `${startIndex + 1} – ${endIndex} ${ofWord} ${length}`;
  };
}
