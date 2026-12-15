package br.com.rss.docgenerator.core.usecase;

import br.com.rss.docgenerator.core.domain.SupportedDocumentType;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.ports.in.GetSupportedDocumentTypesInputPort;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class GetSupportedDocumentTypesUseCase implements GetSupportedDocumentTypesInputPort {

    @Override
    public List<SupportedDocumentType> execute() {
        return Arrays.stream(TemplateType.values())
                .map(type -> new SupportedDocumentType(
                        type,
                        type.getExtension(),
                        type.getMediaType(),
                        type.defaultOutputFormat(),
                        type.supportedOutputFormats()))
                .toList();
    }
}
