# RSS Document Generator API (`rss-doc-generator-api`)

> [!WARNING]
> **Projeto em desenvolvimento ativo (WIP):** esta API ainda está em fase de desenvolvimento e validação. Apesar de contar com testes unitários, ainda não foi testada de ponta a ponta em ambiente real/produção e pode sofrer alterações sem aviso prévio.

Microsserviço Java com Spring Boot para upload de templates **Word (`.docx`)**, **OpenDocument Text (`.odt`)**, **Excel (`.xlsx`)**, **OpenDocument Calc (`.ods`)**, **HTML (`.html`)**, **XML (`.xml`)**, **JSON (`.json`)**, **CSV (`.csv`)** e **TXT (`.txt`)** e geração síncrona de documentos em **DOCX**, **ODT**, **XLSX**, **ODS**, **PDF**, **PDF/A-2b (`PDFA`)** *(com opção `pdfUa` ISO 14289)*, **HTML**, **XML**, **JSON**, **CSV** e **TXT** *(com `charset` e `lineEnding` configuráveis)*, construído com Arquitetura Hexagonal (Ports & Adapters).

## Stack

| Categoria | Tecnologia | Versão | Finalidade |
| :--- | :--- | :--- | :--- |
| **Linguagem** | Java (OpenJDK / Temurin) | `26` | Runtime com Virtual Threads habilitadas |
| **Framework** | Spring Boot | `4.0.4` | Web, Validation, Actuator, Cache, Data MongoDB e Docker Compose |
| **Word (`.docx`)** | POI-TL | `1.12.2` | Preenchimento de templates Word (texto, Base64, tabelas e páginas dinâmicas) |
| **Excel (`.xlsx`)** | JXLS | `3.2.0` | Preenchimento de templates Excel preservando estilos, fórmulas e listas `jx:each` |
| **OpenDocument (`.odt` / `.ods`)** | OpenDocument XML + FreeMarker | `ISO 26300` | Templates nativos LibreOffice Writer/Calc (padrão e-PING) com `mimetype` conforme OASIS |
| **HTML / XML / JSON / CSV / TXT** | Apache FreeMarker + Jackson 3 | `2.3.34` | Templates textuais com auto-escape (HTML/XML), validação JSON, proteção SSTI e `charset`/`CRLF` configurável |
| **Conversão PDF / PDF/A / PDF/UA** | Gotenberg (LibreOffice + Chromium) | `8` | Conversão `.docx`/`.odt`/`.xlsx`/`.ods` (LibreOffice) e `.html` (Chromium) → PDF, `PDF/A-2b` e `PDF/UA` |
| **Banco & Storage** | MongoDB + GridFS | `latest` | Metadados (`document_templates`, `generated_documents`) e streaming de binários |
| **Documentação** | Springdoc OpenAPI 3 | `3.3.0` | Swagger UI (`/swagger-ui.html`) e especificação `/v3/api-docs` |
| **Produtividade & Qualidade** | Lombok & Checkstyle | `3.6.0` | Redução de boilerplate e padronização (`config/checkstyle/checkstyle.xml`) |

## Endpoints

### 1. Upload de Template (`POST /api/v1/templates`)
`multipart/form-data`:
- `file` (obrigatório): arquivo `.docx`, `.odt`, `.xlsx`, `.ods`, `.html`, `.xml`, `.json`, `.csv` ou `.txt`
- `name` (obrigatório): nome amigável do template
- `code` (opcional): código único (se omitido, gerado a partir de `name`)
- `description` (opcional): descrição do template

Outros endpoints de gerenciamento:
- `GET /api/v1/templates/examples` — lista guias de sintaxe, exemplos e links de download para criar templates (`DOCX`, `ODT`, `XLSX`, `ODS`, `HTML`, `XML`, `JSON`, `CSV` e `TXT`)
- `GET /api/v1/templates/examples/{type}` — retorna o guia e exemplo de um tipo específico
- `GET /api/v1/templates/examples/{type}/download` — baixa um arquivo de template real de exemplo pronto para upload
- `GET /api/v1/templates` — lista paginada (`PagedModel`) de templates com filtros opcionais (`?type=DOCX&search=contrato&page=0&size=20&sort=createdAt,desc`)
- `GET /api/v1/templates/{id}` — busca metadados e variáveis de um template por ID
- `GET /api/v1/templates/{id}/download` — baixa o arquivo original do template (streaming direto do GridFS)
- `PUT /api/v1/templates/{id}` — atualiza metadados e/ou substitui o arquivo do template (re-extrai variáveis)
- `GET /api/v1/templates/code/{code}` — busca metadados e variáveis de um template pelo código único
- `GET /api/v1/templates/{id}/example-payload` — retorna o JSON de exemplo pronto para `POST /api/v1/documents/generate`
- `GET /api/v1/templates/code/{code}/example-payload` — retorna o JSON de exemplo pelo código único (aceita `?outputFormat=PDF`)
- `DELETE /api/v1/templates/{id}` — remove metadados e binário no GridFS

### 2. Geração e Histórico de Documentos (`POST /api/v1/documents/generate`)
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
    "paginas": [
      { "titulo": "Anexo 1", "foto": "data:image/png;base64,iVBORw0KGgo..." },
      { "titulo": "Anexo 2", "foto": "data:image/png;base64,iVBORw0KGgo..." }
    ]
  }
}
```

Opções avançadas de geração no JSON:
- `pdfUa` (`boolean`, opcional): habilita tags de acessibilidade **PDF/UA (ISO 14289)** quando `outputFormat` for `PDF` ou `PDFA`.
- `charset` (`UTF_8`, `UTF_8_BOM`, `ISO_8859_1`, `WINDOWS_1252`, opcional): codificação da saída para formatos textuais (`HTML`, `XML`, `JSON`, `CSV`, `TXT`).
- `lineEnding` (`LF`, `CRLF`, opcional): normalização de quebra de linha para formatos textuais (ideal para Excel e sistemas legados CNAB/SPED).

Quando `"storeCopy": true`, uma cópia do arquivo gerado é gravada no MongoDB (`generated_documents` + GridFS) e o ID gerado retorna no header `X-Generated-Document-Id`.

Endpoints de cópias armazenadas e metadados:
- `GET /api/v1/documents/supported-types` — lista os tipos de documentos compatíveis (extensão, MIME type e formatos de saída aceitos)
- `GET /api/v1/documents` — lista paginada (`PagedModel`) de cópias armazenadas (`?page=0&size=20&sort=createdAt,desc&templateId=...&code=...`)
- `GET /api/v1/documents/{id}` — consulta metadados de uma cópia armazenada
- `GET /api/v1/documents/{id}/download` — faz download da cópia armazenada
- `DELETE /api/v1/documents/{id}` — remove a cópia armazenada (metadados + GridFS)

#### Recursos suportados nos templates
- **Análise automática de variáveis no upload**: ao enviar um `.docx` ou `.xlsx`, o serviço extrai as variáveis (`TEXT`, `IMAGE`, `LIST`, `TABLE`, `SECTION`, com `repeatable` e `fields` internos), salva no MongoDB e devolve no `POST /api/v1/templates`, `GET /api/v1/templates` e `GET /api/v1/templates/{id}`.
- **Imagens em Base64 (Word `{{@logo}}`)**: aceita Data URI (`data:image/png;base64,...`), Base64 puro ou objeto `{ "base64": "...", "width": 160, "height": 60 }` (ou `widthCm`/`heightCm`), inclusive dentro de listas/páginas dinâmicas.
- **Listagens que geram novas páginas dinamicamente**:
  - **Word (blocos/páginas)**: envolva o conteúdo + quebra de página no Word com `{{?paginas}}` ... `{{/paginas}}` (o POI-TL repete o bloco inteiro e gera uma página por item da lista).
  - **Word (linhas de tabela)**: coloque `{{itens}}` na linha superior e `[campo]` na linha de modelo da tabela.
  - **Excel**: use `jx:each(items="itens" var="item" lastCell="...")` (ou `multisheet` para múltiplas abas).

- **Templates textuais e OpenDocument (`ODT`, `ODS`, `HTML`, `XML`, `JSON`, `CSV` e `TXT` — FreeMarker)**: suportam `${variavel}`, `<#list itens as item>...</#list>` e `<#if condicao>...</#if>`, com auto-escape automático em HTML/XML/ODT/ODS e validação sintática Jackson 3 em JSON.

Regras de formato:
- Templates **`.docx`**, **`.odt`**, **`.xlsx`** e **`.ods`** → geram o formato nativo, **`PDF`** ou **`PDFA` (PDF/A-2b)** via Gotenberg LibreOffice (com suporte opcional a `pdfUa`).
- Template **`.html`** → gera **`HTML`**, **`PDF`** ou **`PDFA` (PDF/A-2b)** via Gotenberg Chromium (com suporte opcional a `pdfUa`).
- Templates **`.xml`**, **`.json`**, **`.csv`** e **`.txt`** → geram o mesmo formato de saída (com `charset` e `lineEnding` configuráveis). Solicitar formato incompatível retorna `422 Unprocessable Entity`.

## Executando Localmente

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

> Com o perfil `local` e o Docker ativo, o `spring-boot-docker-compose` sobe automaticamente **MongoDB** e **Gotenberg** (`infra/docker-compose.yml`). Em produção (`prod`), o Docker Compose fica desabilitado automaticamente.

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
