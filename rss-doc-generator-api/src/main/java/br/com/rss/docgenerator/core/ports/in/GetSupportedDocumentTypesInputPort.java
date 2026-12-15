package br.com.rss.docgenerator.core.ports.in;

import br.com.rss.docgenerator.core.domain.SupportedDocumentType;
import java.util.List;

public interface GetSupportedDocumentTypesInputPort {

    List<SupportedDocumentType> execute();
}
