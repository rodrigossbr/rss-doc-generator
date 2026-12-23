<div align="center">
  <img src="../rss-doc-generator-web/public/img/logo-with-name.png" alt="RSS Doc Generator" width="220" />
  <h1>RSS Document Generator — API</h1>
  <p><strong>API REST em Java + Spring Boot com Arquitetura Hexagonal para gestão de templates multi-formato, geração em streaming binário, conversão PDF/A e PDF/UA, histórico GridFS e logs de auditoria</strong></p>

  <p><a href="./README.md">Read in English</a></p>

  [![Version](https://img.shields.io/badge/Vers%C3%A3o-1.0.0-brightgreen?style=flat-square)](../CHANGELOG.md)
  [![Demo Online](https://img.shields.io/badge/Demo%20Online-GitHub%20Pages-005cbb?style=flat-square&logo=githubpages)](https://rodrigossbr.github.io/rss-doc-generator/)
  [![Swagger API](https://img.shields.io/badge/Swagger%20API-Cloud%20Run-85EA2D?style=flat-square&logo=swagger&logoColor=black)](https://rss-doc-generator-api-906174670519.us-central1.run.app/swagger-ui.html)
  [![Java](https://img.shields.io/badge/Java-26-orange?style=flat-square&logo=openjdk)](https://openjdk.org/)
  [![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.4-brightgreen?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
  [![MongoDB](https://img.shields.io/badge/MongoDB-8%20%2B%20GridFS-47A248?style=flat-square&logo=mongodb)](https://www.mongodb.com/)
  [![Gotenberg](https://img.shields.io/badge/Gotenberg-8-2496ED?style=flat-square&logo=docker)](https://gotenberg.dev/)
  [![License](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)](../LICENSE)
</div>

---

> [!TIP]
> **API & Demo Online:** explore a documentação OpenAPI interativa em **[Swagger UI (Google Cloud Run)](https://rss-doc-generator-api-906174670519.us-central1.run.app/swagger-ui.html)** ou utilize a interface web em **[rodrigossbr.github.io/rss-doc-generator](https://rodrigossbr.github.io/rss-doc-generator/)**.
> *(Hospedada no Google Cloud Run com scale-to-zero; a primeira requisição após inatividade pode levar alguns segundos para aquecer.)*

Microsserviço Java com Spring Boot para upload de templates **Word (`.docx`)**, **OpenDocument Text (`.odt`)**, **Excel (`.xlsx`)**, **OpenDocument Calc (`.ods`)**, **HTML (`.html`)**, **XML (`.xml`)**, **CSV (`.csv`)** e **TXT (`.txt`)** e geração síncrona de documentos em **DOCX**, **ODT**, **XLSX**, **ODS**, **PDF**, **PDF/A-2b (`PDFA`)** *(com opção `pdfUa` ISO 14289)*, **HTML**, **XML**, **CSV** e **TXT** *(com `charset` e `lineEnding` configuráveis)*, construído com Arquitetura Hexagonal (Ports & Adapters).

## Stack

| Categoria | Tecnologia | Versão | Finalidade |
| :--- | :--- | :--- | :--- |
| **Linguagem** | Java (OpenJDK / Temurin) | `26` | Runtime com Virtual Threads habilitadas |
| **Framework** | Spring Boot | `4.0.4` | Web, Validation, Actuator, Cache, Data MongoDB e Docker Compose |
| **Word (`.docx`)** | POI-TL | `1.12.2` | Preenchimento de templates Word (texto, Base64, tabelas e páginas dinâmicas) |
| **Excel (`.xlsx`)** | JXLS | `3.2.0` | Preenchimento de templates Excel preservando estilos, fórmulas e listas `jx:each` |
| **OpenDocument (`.odt` / `.ods`)** | OpenDocument XML + FreeMarker | `ISO 26300` | Templates nativos LibreOffice Writer/Calc (padrão e-PING) com sintaxe XML-válida `[#list]` e `mimetype` OASIS |
| **HTML / XML / CSV / TXT** | Apache FreeMarker | `2.3.34` | Templates textuais com auto-escape (HTML/XML), proteção SSTI e `charset`/`CRLF` configurável |
| **Conversão PDF / PDF/A / PDF/UA** | Gotenberg (LibreOffice + Chromium) | `8` | Conversão `.docx`/`.odt`/`.xlsx`/`.ods` (LibreOffice) e `.html` (Chromium) → PDF, `PDF/A-2b` e `PDF/UA` |
| **Banco & Storage** | MongoDB + GridFS | `8` | Metadados (`document_templates`, `generated_documents`, `audit_logs`) e streaming de binários |
| **Documentação** | Springdoc OpenAPI 3 | `3.3.0` | Swagger UI (`/swagger-ui.html`) e especificação `/v3/api-docs` |
| **Produtividade & Qualidade** | Lombok & Checkstyle | `3.6.0` | Redução de boilerplate e padronização (`config/checkstyle/checkstyle.xml`) |

## Endpoints

### 1. Upload de Template (`POST /api/v1/templates`)
`multipart/form-data`:
- `file` (obrigatório): arquivo `.docx`, `.odt`, `.xlsx`, `.ods`, `.html`, `.xml`, `.csv` ou `.txt`
- `name` (obrigatório): nome amigável do template
- `code` (opcional): código único (se omitido, gerado a partir de `name`)
- `description` (opcional): descrição do template

Outros endpoints de gerenciamento de templates:
- `GET /api/v1/templates` — lista paginada (`PagedModel`) de templates com filtros opcionais (`?type=DOCX&search=contrato&page=0&size=20&sort=createdAt,desc`)
- `GET /api/v1/templates/{id}` — busca metadados e variáveis de um template por ID
- `GET /api/v1/templates/{id}/download` — baixa o arquivo original do template (streaming direto do GridFS)
- `PUT /api/v1/templates/{id}` — atualiza metadados e/ou substitui o arquivo do template (re-extrai variáveis)
- `GET /api/v1/templates/code/{code}` — busca metadados e variáveis de um template pelo código único
- `GET /api/v1/templates/{id}/example-payload` — retorna o JSON de exemplo pronto para `POST /api/v1/documents/generate`
- `GET /api/v1/templates/code/{code}/example-payload` — retorna o JSON de exemplo pelo código único (aceita `?outputFormat=PDF`)
- `DELETE /api/v1/templates/{id}` — remove metadados e binário no GridFS

### 2. Exemplos de Templates para Upload (`/api/v1/template-examples`)
- `GET /api/v1/template-examples` — lista guias de sintaxe, exemplos e links de download para criar templates (`DOCX`, `ODT`, `XLSX`, `ODS`, `HTML`, `XML`, `CSV` e `TXT`)
- `GET /api/v1/template-examples/{type}` — retorna o guia e exemplo de um tipo específico
- `GET /api/v1/template-examples/{type}/download` — baixa um arquivo de template real de exemplo pronto para upload

### 3. Geração e Histórico de Documentos (`POST /api/v1/documents/generate`)
`application/json` (retorna o arquivo em streaming binário `ResponseEntity<Resource>` com `Content-Type`, `Content-Disposition` e `Content-Length`):

```json
{
  "code": "contrato-padrao",
  "outputFormat": "PDFA",
  "fileName": "contrato-joao",
  "storeCopy": true,
  "pdfUa": true,
  "data": {
    "cliente": "João da Silva",
    "logo": "data:image/png;base64,iVBORw0KGgo...",
    "assinatura": {
      "base64": "iVBORw0KGgo...",
      "width": 160,
      "height": 60
    },
    "lista": [
      { "titulo": "Anexo 1", "logo": "data:image/png;base64,iVBORw0KGgo...", "texto": "Página 1" },
      { "titulo": "Anexo 2", "logo": "data:image/png;base64,iVBORw0KGgo...", "texto": "Página 2" }
    ]
  }
}
```

Opções avançadas de geração no JSON:
- `pdfUa` (`boolean`, opcional): habilita tags de acessibilidade **PDF/UA (ISO 14289)** quando `outputFormat` for `PDF` ou `PDFA`.
- `charset` (`UTF_8`, `UTF_8_BOM`, `ISO_8859_1`, `WINDOWS_1252`, opcional): codificação da saída para formatos textuais (`HTML`, `XML`, `CSV`, `TXT`).
- `lineEnding` (`LF`, `CRLF`, opcional): normalização de quebra de linha para formatos textuais (ideal para Excel e sistemas legados CNAB/SPED).

Quando `"storeCopy": true`, uma cópia do arquivo gerado é gravada no MongoDB (`generated_documents` + GridFS) e o ID gerado retorna no header `X-Generated-Document-Id`.

Endpoints de cópias armazenadas e metadados:
- `GET /api/v1/documents/supported-types` — lista os tipos de documentos compatíveis (extensão, MIME type e formatos de saída aceitos)
- `GET /api/v1/documents/retention-policy` — retorna a política ativa de retenção e limpeza automática de cópias salvas e logs de auditoria
- `GET /api/v1/documents` — lista paginada (`PagedModel`) de cópias armazenadas (`?page=0&size=20&sort=createdAt,desc&templateId=...&code=...`)
- `GET /api/v1/documents/{id}` — consulta metadados de uma cópia armazenada
- `GET /api/v1/documents/{id}/download` — faz download da cópia armazenada
- `DELETE /api/v1/documents/{id}` — remove a cópia armazenada (metadados + GridFS)

### 4. Logs de Auditoria (`/api/v1/audit-logs`)
- `GET /api/v1/audit-logs` — lista paginada (`PagedModel`) dos eventos gravados automaticamente em `audit_logs` (`TEMPLATE_CREATED`, `TEMPLATE_UPDATED`, `TEMPLATE_DELETED`, `DOCUMENT_GENERATED` com ou sem `storeCopy`, e `DOCUMENT_GENERATION_FAILED`), com filtros opcionais (`?eventType=...&status=...&templateCode=...&templateId=...&requestId=...`) e retenção configurável (`app.retention.audit-logs-days`, padrão `90` dias).

#### Recursos suportados nos templates
- **Análise automática de variáveis no upload**: ao enviar um template, o serviço extrai as variáveis (`TEXT`, `IMAGE`, `LIST`, `TABLE`, `SECTION`, com `repeatable` e `fields` internos), salva no MongoDB e devolve nos endpoints de consulta.
- **Imagens em Base64 (`DOCX`, `ODT`, `XLSX`, `ODS` e `HTML`)**:
  - **Word (`{{@logo}}`)**, **Excel (`${@logo}`)** e **OpenDocument (`${@logo}` em `ODT`/`ODS`)**: aceitam Data URI (`data:image/png;base64,...`), Base64 puro ou objeto `{ "base64": "...", "width": 64, "height": 64 }` (ou `widthCm`/`heightCm`), inclusive dentro de listas dinâmicas — o backend decodifica e converte automaticamente para imagem binária nativa (OOXML `XSSFDrawing` no `.xlsx` e `Pictures/` + `manifest.xml` no `.odt`/`.ods`).
  - **HTML (`<img src="${logo}" />`)**: aceita Data URI (`data:image/png;base64,...`) diretamente como string.
  - Formatos puramente de dados/texto (`XML`, `CSV`, `TXT`) **não** embutem imagens dinâmicas.
- **Marcador de quebra de página `[[PAGE_BREAK]]` (somente `DOCX`, `ODT` e `HTML`)**:
  - Insira `[[PAGE_BREAK]]` em qualquer ponto do template (isolado ou dentro de uma lista repetível) para forçar quebra de página nativa — o marcador **não** é exigido no JSON `data`.
  - Planilhas (`XLSX`, `ODS`) usam abas (`multisheet`), e `XML`, `CSV` e `TXT` não possuem paginação.
- **Listas e tabelas dinâmicas**:
  - **Word (`DOCX`)**: `{{?lista}}...{{/lista}}` para blocos (adicione `[[PAGE_BREAK]]` dentro para 1 item por página); `{{itens}}` na linha do cabeçalho (ex.: `Produto{{itens}}`) e `[campo]` na linha abaixo.
  - **OpenDocument (`ODT` / `ODS`)**: sintaxe XML-válida `[#list lista as trecho]...[/#list]` (editável diretamente no LibreOffice Writer/Calc sem corrupção).
  - **Excel (`XLSX`)**: `jx:each(items="itens" var="item" lastCell="...")` (ou `multisheet` para múltiplas abas).
  - **Templates textuais (`HTML`, `XML`, `CSV` e `TXT` — FreeMarker)**: `${variavel}`, `<#list itens as item>...</#list>` e `<#if condicao>...</#if>`, com auto-escape em HTML/XML.

Regras de formato:
- Templates **`.docx`**, **`.odt`**, **`.xlsx`** e **`.ods`** → geram o formato nativo, **`PDF`** ou **`PDFA` (PDF/A-2b)** via Gotenberg LibreOffice (com suporte opcional a `pdfUa`).
- Template **`.html`** → gera **`HTML`**, **`PDF`** ou **`PDFA` (PDF/A-2b)** via Gotenberg Chromium (com suporte opcional a `pdfUa`).
- Templates **`.xml`**, **`.csv`** e **`.txt`** → geram o mesmo formato de saída (com `charset` e `lineEnding` configuráveis). Solicitar formato incompatível retorna `422 Unprocessable Entity`.

## Executando Localmente

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

> Com o perfil `local` e o Docker ativo, o `spring-boot-docker-compose` sobe automaticamente **MongoDB** e **Gotenberg** (`rss-doc-generator_infra`). Em produção (`prod`), o Docker Compose fica desabilitado automaticamente.

### Relatórios de Testes & Cobertura

Ao executar `./mvnw test` (ou `.\mvnw.cmd test` no Windows), os relatórios são gerados automaticamente:

- **Relatório HTML de Testes Unitários (Surefire):** `target/reports/surefire-report.html`
- **Relatório HTML de Cobertura de Código (JaCoCo):** `target/site/jacoco/index.html` (também gera `jacoco.xml` e `jacoco.csv` para CI/SonarQube)

Para gerar os relatórios e **abri-los automaticamente no navegador padrão** (Windows, Linux e macOS):

```bash
./mvnw test -Popen-reports
```

### URLs Úteis

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI Docs:** `http://localhost:8080/v3/api-docs`
- **Health Check:** `http://localhost:8080/actuator/health`

<div align="center">
  <hr>
  <p>Desenvolvido com 💻 e ☕ por <strong>Rodrigo S. Santos</strong></p>
  <img src="https://img.shields.io/badge/Local-Imbé%2C%20RS-blue?style=flat-square&logo=googlemaps&logoColor=white" alt="Local">
  <a href="mailto:rodrigoss.br%40gmail.com" target="_blank">
    <img src="https://img.shields.io/badge/Email-rodrigoss.br%40gmail.com-green?style=flat-square&logo=gmail&logoColor=white" alt="Email">
  </a>
  <a href="../LICENSE">
    <img src="https://img.shields.io/badge/Licen%C3%A7a-MIT-yellow?style=flat-square&logo=opensourceinitiative&logoColor=white" alt="Licença: MIT">
  </a>
  <p>© 2026 Todos os direitos reservados.</p>
</div>
