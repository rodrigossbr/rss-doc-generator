package br.com.rss.docgenerator.core.ports.in;

import br.com.rss.docgenerator.core.domain.RetentionPolicy;

public interface GetRetentionPolicyInputPort {

    RetentionPolicy execute();
}
