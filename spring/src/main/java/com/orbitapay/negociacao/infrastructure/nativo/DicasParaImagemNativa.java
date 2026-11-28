package com.orbitapay.negociacao.infrastructure.nativo;

import org.springframework.aot.hint.BindingReflectionHintsRegistrar;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;
import org.springframework.core.type.filter.RegexPatternTypeFilter;
import org.springframework.util.ClassUtils;

import java.util.regex.Pattern;

/**
 * GraalVM: o Spring AOT já registra os DTOs de controllers e os documentos dos repositórios,
 * mas não enxerga o que o Jackson lê/escreve via RestClient e RabbitMQ. Este registrador
 * varre, em tempo de build, os pacotes dto/document/messaging e libera reflexão para eles.
 */
@Configuration(proxyBeanMethods = false)
@ImportRuntimeHints(DicasParaImagemNativa.Registrador.class)
public class DicasParaImagemNativa {

    private static final String PACOTE_BASE = "com.orbitapay.negociacao";
    private static final Pattern PACOTES_SERIALIZADOS = Pattern.compile(".*\\.(dto|document|messaging|entity)\\..*");

    static class Registrador implements RuntimeHintsRegistrar {

        private final BindingReflectionHintsRegistrar binding = new BindingReflectionHintsRegistrar();

        @Override
        public void registerHints(RuntimeHints dicas, ClassLoader classLoader) {
            ClassPathScanningCandidateComponentProvider varredura = new ClassPathScanningCandidateComponentProvider(false) {
                @Override
                protected boolean isCandidateComponent(AnnotatedBeanDefinition definicao) {
                    return true;
                }
            };
            varredura.addIncludeFilter(new RegexPatternTypeFilter(PACOTES_SERIALIZADOS));
            for (var definicao : varredura.findCandidateComponents(PACOTE_BASE)) {
                Class<?> tipo = ClassUtils.resolveClassName(definicao.getBeanClassName(), classLoader);
                binding.registerReflectionHints(dicas.reflection(), tipo);
            }
        }
    }
}
