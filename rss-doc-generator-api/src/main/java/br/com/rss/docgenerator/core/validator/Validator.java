package br.com.rss.docgenerator.core.validator;

@FunctionalInterface
public interface Validator<T> {

    void validate(T target);
}
