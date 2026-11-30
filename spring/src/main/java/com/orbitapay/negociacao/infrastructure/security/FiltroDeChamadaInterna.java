package com.orbitapay.negociacao.infrastructure.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Quando o serviço roda exposto na internet (ex.: Render free), só aceita requisições que
 * tragam o segredo compartilhado com o gateway e com os demais serviços. Sem segredo
 * configurado (ambiente local / docker compose em rede privada), deixa tudo passar.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class FiltroDeChamadaInterna extends OncePerRequestFilter {

    public static final String CABECALHO = "X-Orbita-Interno";

    private final byte[] segredo;

    public FiltroDeChamadaInterna(@Value("${orbita.segredo-interno:}") String segredo) {
        this.segredo = segredo.isBlank() ? null : segredo.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta, FilterChain cadeia)
            throws ServletException, IOException {
        if (segredo == null || segredoConfere(requisicao.getHeader(CABECALHO))) {
            cadeia.doFilter(requisicao, resposta);
            return;
        }
        resposta.setStatus(HttpServletResponse.SC_FORBIDDEN);
        resposta.setContentType(MediaType.APPLICATION_JSON_VALUE);
        resposta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resposta.getWriter().write("{\"codigo\":\"ACESSO_INTERNO\",\"mensagem\":\"Use o gateway do OrbitaPay\"}");
    }

    private boolean segredoConfere(String recebido) {
        return recebido != null && MessageDigest.isEqual(segredo, recebido.getBytes(StandardCharsets.UTF_8));
    }
}
