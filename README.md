<div align="center">
  <h1>RSS Document Generator</h1>
  <p><strong>Plataforma multi-formato para gestão de templates e geração dinâmica de documentos (DOCX, PDF, XLSX, HTML, XML, CSV e TXT)</strong></p>

  [![Java Version](https://img.shields.io/badge/Java-26-orange?style=flat-square&logo=openjdk)](https://openjdk.org/)
  [![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.4-brightgreen?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
  [![MongoDB](https://img.shields.io/badge/MongoDB-GridFS-47A248?style=flat-square&logo=mongodb)](https://www.mongodb.com/)
  [![Gotenberg](https://img.shields.io/badge/Gotenberg-8-blue?style=flat-square&logo=docker)](https://gotenberg.dev/)
  [![License](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)](LICENSE)
</div>

---

O **RSS Document Generator** é um monorepo dedicado à geração dinâmica de documentos a partir de templates carregados pelos usuários, com análise automática de variáveis, suporte a imagens em Base64, listagens que geram páginas dinâmicas, streaming binário e histórico opcional de gerações.

---

## Estrutura do Repositório

| Módulo | Descrição | Stack | Status | Documentação |
| :--- | :--- | :--- | :--- | :--- |
| [`rss-doc-generator-api`](./rss-doc-generator-api) | API REST para upload/gestão de templates, extração de variáveis, geração de documentos em streaming e histórico no MongoDB/GridFS | Java 26, Spring Boot 4.0.4, POI-TL, JXLS, FreeMarker, Gotenberg, MongoDB | Disponível | [README da API](./rss-doc-generator-api/README.md) |
| `rss-doc-generator-web` *(em breve)* | Interface web para upload de templates, visualização de exemplos e preenchimento dinâmico de formulários | A definir | Planejado | — |

```text
rss-doc-generator/
├── README.md
└── rss-doc-generator-api/      # Backend Spring Boot (Arquitetura Hexagonal)
```

---

## Formatos Suportados

| Template (Entrada) | Motor | Saída Suportada | Destaques |
| :--- | :--- | :--- | :--- |
| **Word (`.docx`)** | POI-TL | `DOCX`, `PDF` *(via Gotenberg)* | Texto, imagens em Base64 (`{{@logo}}`), tabelas dinâmicas e blocos multi-página (`{{?paginas}}...{{/paginas}}`) |
| **Excel (`.xlsx`)** | JXLS | `XLSX` | Preserva estilos/fórmulas, listas `jx:each` e múltiplas abas `multisheet` |
| **HTML (`.html`)** | FreeMarker | `HTML` | Ideal para e-mails, com auto-escape automático contra XSS |
| **XML (`.xml`)** | FreeMarker | `XML` | Ideal para integrações entre serviços, com auto-escape XML válido |
| **CSV (`.csv`)** | FreeMarker | `CSV` | Exportação tabular em texto puro sem escape HTML/XML |
| **TXT (`.txt`)** | FreeMarker | `TXT` | Relatórios simples, mensagens e arquivos posicionais |

---

## Primeiros Passos (API)

### Pré-requisitos
- **Java JDK 26**
- **Docker & Docker Compose** (para subida automática de MongoDB e Gotenberg no perfil `local`)

### Executando localmente

```bash
cd rss-doc-generator-api
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

No Windows (PowerShell):

```powershell
cd rss-doc-generator-api
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=local'
```

Com o perfil `local`, o `spring-boot-docker-compose` sobe automaticamente o **MongoDB** e o **Gotenberg** definidos em [`rss-doc-generator-api/infra/docker-compose.yml`](./rss-doc-generator-api/infra/docker-compose.yml).

### Executando os testes

```bash
cd rss-doc-generator-api
./mvnw test
```

### URLs úteis (ambiente local)
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI Docs:** `http://localhost:8080/v3/api-docs`
- **Health Check (MongoDB + Gotenberg):** `http://localhost:8080/actuator/health`

---

## Documentação Detalhada

Para detalhes sobre todos os **18 endpoints**, payloads de exemplo, perfis (`local`, `dev`, `hml`, `test`, `prod`), arquitetura hexagonal e regras de templates, consulte:

- [Documentação completa de `rss-doc-generator-api`](./rss-doc-generator-api/README.md)

---

## Autor & Licença

Desenvolvido por **Rodrigo S. Santos** ([rodrigossbr](https://github.com/rodrigossbr)) — distribuído sob a licença **MIT**.
