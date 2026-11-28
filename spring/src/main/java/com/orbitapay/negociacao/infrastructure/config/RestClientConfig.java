package com.orbitapay.negociacao.infrastructure.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import com.orbitapay.negociacao.infrastructure.security.FiltroDeChamadaInterna;

@Configuration
public class RestClientConfig {

    private final String segredoInterno;
    private final Duration timeoutDeLeitura;

    public RestClientConfig(@Value("${orbita.segredo-interno:}") String segredoInterno,
            @Value("${orbita.http.timeout-de-leitura:10s}") Duration timeoutDeLeitura) {
        this.segredoInterno = segredoInterno;
        this.timeoutDeLeitura = timeoutDeLeitura;
    }

    @Bean
    public RestClient ativosRestClient(@Value("${orbita.servicos.ativos}") String urlDoServicoDeAtivos) {
        return criarRestClient(urlDoServicoDeAtivos);
    }

    @Bean
    public RestClient clientesRestClient(@Value("${orbita.servicos.clientes}") String urlDoServicoDeClientes) {
        return criarRestClient(urlDoServicoDeClientes);
    }

    private RestClient criarRestClient(String urlBase) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(2));
        fabrica.setReadTimeout(timeoutDeLeitura);
        return RestClient.builder().baseUrl(urlBase).requestFactory(fabrica)
                .defaultHeader(FiltroDeChamadaInterna.CABECALHO, segredoInterno)
                .build();
    }
}
