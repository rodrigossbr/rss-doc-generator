import { PtBrMatPaginatorIntl } from './pt-br-paginator-intl';

describe('PtBrMatPaginatorIntl', () => {
  const intl = new PtBrMatPaginatorIntl();

  it('should define Portuguese labels', () => {
    expect(intl.itemsPerPageLabel).toBe('Itens por página:');
    expect(intl.nextPageLabel).toBe('Próxima página');
    expect(intl.previousPageLabel).toBe('Página anterior');
    expect(intl.firstPageLabel).toBe('Primeira página');
    expect(intl.lastPageLabel).toBe('Última página');
  });

  it('should format range label properly', () => {
    expect(intl.getRangeLabel(0, 10, 0)).toBe('0 de 0');
    expect(intl.getRangeLabel(0, 0, 10)).toBe('0 de 10');
    expect(intl.getRangeLabel(0, 10, 25)).toBe('1 – 10 de 25');
    expect(intl.getRangeLabel(2, 10, 25)).toBe('21 – 25 de 25');
    expect(intl.getRangeLabel(5, 10, 25)).toBe('51 – 60 de 25');
  });
});
