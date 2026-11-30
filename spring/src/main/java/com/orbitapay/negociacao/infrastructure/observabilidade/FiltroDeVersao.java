package com.orbitapay.negociacao.infrastructure.observabilidade;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Responde em toda requisição qual versão da imagem está no ar (ORBITA_VERSAO, gravada no
 * build pela pipeline, ex.: sha-1a2b3c4). A pipeline de deploy usa esse cabeçalho para saber
 * quando a versão nova realmente assumiu o tráfego.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class FiltroDeVersao extends OncePerRequestFilter {

    public static final String CABECALHO = "X-Orbita-Versao";

    private final String versao;

    public FiltroDeVersao(@Value("${ORBITA_VERSAO:local}") String versao) {
        this.versao = versao;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta, FilterChain cadeia)
            throws ServletException, IOException {
        resposta.setHeader(CABECALHO, versao);
        cadeia.doFilter(requisicao, resposta);
    }
}
