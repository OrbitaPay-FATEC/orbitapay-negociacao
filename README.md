# orbitapay-negociacao

Microserviço **negociacao** do [OrbitaPay](https://github.com/OrbitaPay-FATEC/orbitapay-workspace), porta `9004`.

Ordens de compra e venda e a carteira do cliente (posições e preço médio). Banco `orbita_negociacao`.

- Java 21 + Spring Boot 4, Clean Architecture (módulos `domain` e `spring`)
- Imagem Docker com **GraalVM Native Image** (padrão) ou JVM (`--target jvm`)
- Deploy próprio: GitHub Actions -> imagem no GHCR -> Render (veja [Deploy](#deploy))

## Rodando

```bash
mvn -B install -pl domain -am && mvn -f spring/pom.xml spring-boot:run   # JVM local
docker build -t orbitapay-negociacao .                                           # imagem nativa
docker build --target jvm -t orbitapay-negociacao:jvm .                          # imagem JVM (rápida)
```

Para subir o sistema inteiro (todos os serviços, MongoDB, RabbitMQ e o app), use o
[orbitapay-workspace](https://github.com/OrbitaPay-FATEC/orbitapay-workspace).

## Deploy

Tudo está em [`.github/workflows/pipeline.yml`](.github/workflows/pipeline.yml):

```
push / pull request ─► testes (mvn verify)
push na main        ─► testes ─► build da imagem GraalVM ─► push no GHCR ─► Render atualiza o serviço
```

- Imagem: `ghcr.io/orbitapay-fatec/orbitapay-negociacao:latest`
- Produção: https://orbitapay-negociacao.onrender.com
- Secret `RENDER_DEPLOY_HOOK` no environment `producao` (Render → serviço → *Settings* → *Deploy Hook*)
- `deploy/render.yaml`: como o serviço está configurado na Render (para recriá-lo do zero)
- Voltar versão: Render → serviço → *Deploys* → *Rollback* no deploy anterior
