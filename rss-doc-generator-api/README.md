# RSS Document Generator API (`rss-doc-generator-api`)

Microsserviço Java com Spring Boot para upload de templates **Word (`.docx`)**, **Excel (`.xlsx`)**, **HTML (`.html`)**, **XML (`.xml`)**, **CSV (`.csv`)** e **TXT (`.txt`)** e geração síncrona de documentos em **DOCX**, **XLSX**, **PDF** (sempre gerado a partir de um template `.docx`), **HTML**, **XML**, **CSV** e **TXT**, construído com Arquitetura Hexagonal (Ports & Adapters).

## Stack

| Categoria | Tecnologia | Versão | Finalidade |
| :--- | :--- | :--- | :--- |
| **Linguagem** | Java (OpenJDK / Temurin) | `26` | Runtime com Virtual Threads habilitadas |
| **Framework** | Spring Boot | `4.0.4` | Web, Validation, Actuator, Cache, Data MongoDB e Docker Compose |
| **Word (`.docx`)** | POI-TL | `1.12.2` | Preenchimento de templates Word (texto, Base64, tabelas e páginas dinâmicas) |
| **Excel (`.xlsx`)** | JXLS | `3.2.0` | Preenchimento de templates Excel preservando estilos, fórmulas e listas `jx:each` |
| **HTML / XML / CSV / TXT** | Apache FreeMarker | `2.3.34` | Templates textuais com auto-escape (HTML/XML) e proteção contra SSTI |
| **Conversão PDF** | Gotenberg (LibreOffice) | `8` | Conversão `.docx` → `.pdf` via HTTP com timeouts e health check |
| **Banco & Storage** | MongoDB + GridFS | `latest` | Metadados (`document_templates`, `generated_documents`) e streaming de binários |
| **Documentação** | Springdoc OpenAPI 3 | `3.3.0` | Swagger UI (`/swagger-ui.html`) e especificação `/v3/api-docs` |
| **Produtividade & Qualidade** | Lombok & Checkstyle | `3.6.0` | Redução de boilerplate e padronização (`config/checkstyle/checkstyle.xml`) |

## Endpoints

### 1. Upload de Template (`POST /api/v1/templates`)
`multipart/form-data`:
- `file` (obrigatório): arquivo `.docx`, `.xlsx`, `.html`, `.xml`, `.csv` ou `.txt`
- `name` (obrigatório): nome amigável do template
- `code` (opcional): código único (se omitido, gerado a partir de `name`)
- `description` (opcional): descrição do template

Outros endpoints de gerenciamento:
- `GET /api/v1/templates/examples` — lista guias de sintaxe, exemplos e links de download para criar templates (DOCX, XLSX, HTML, XML, CSV e TXT)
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
  "outputFormat": "PDF",
  "fileName": "contrato-joao",
  "storeCopy": true,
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

- **Templates textuais (HTML, XML, CSV e TXT — FreeMarker)**: suportam `${variavel}`, `<#list itens as item>...</#list>` e `<#if condicao>...</#if>`, com auto-escape automático em HTML e XML.

Regras de formato:
- Template **`.docx`** → gera **DOCX** ou **PDF** (preenche com POI-TL e converte para PDF via Gotenberg).
- Template **`.xlsx`** → gera **XLSX** (preenche com JXLS).
- Templates **`.html`**, **`.xml`**, **`.csv`** e **`.txt`** → geram o mesmo formato de saída (via FreeMarker). Solicitar PDF a partir de qualquer formato que não seja `.docx` retorna `422 Unprocessable Entity`.

## Executando Localmente

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

> Com o perfil `local` e o Docker ativo, o `spring-boot-docker-compose` sobe automaticamente **MongoDB** e **Gotenberg** (`infra/docker-compose.yml`). Em produção (`prod`), o Docker Compose fica desabilitado automaticamente.

### URLs Úteis

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI Docs:** `http://localhost:8080/v3/api-docs`
- **Health Check:** `http://localhost:8080/actuator/health`
