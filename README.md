# Trama ERP — gestão de uma loja de roupas

Trabalho final da disciplina **Desenvolvimento de Back-end II** (TSI-4AN, IFSul Charqueadas).

Sistema web de gestão (ERP) para uma empresa de roupas: cadastro de categorias, fornecedores, produtos (SKU por tamanho e cor) e clientes, registro de vendas com baixa automática de estoque, painel com indicadores e exportação de dados em **JSON** e **XML**.

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.1 (Spring Web MVC, Spring Data JPA, Bean Validation) |
| Banco de dados | H2 (padrão, em arquivo) ou MySQL 8 (opcional) |
| Exportação | Jackson (JSON) e jackson-dataformat-xml (XML) |
| Documentação da API | SpringDoc OpenAPI (Swagger UI) |
| Front-end | HTML, CSS e JavaScript puro, servidos pelo próprio Spring Boot |
| Build | Maven (wrapper `mvnw` incluso — não precisa instalar o Maven) |

## Como executar

**Requisito:** JDK 21 instalado (`java -version` deve mostrar 21). A primeira execução precisa de internet para baixar as dependências.

### Pelo terminal

Windows (PowerShell), dentro da pasta do projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

### Pelo IntelliJ IDEA

1. *File → Open* e selecione a pasta do projeto (a que contém o `pom.xml`).
2. Em *File → Project Structure → Project*, defina o SDK como Java 21.
3. Aguarde o Maven baixar as dependências.
4. Abra `src/main/java/br/edu/ifsul/erpmoda/ErpModaApplication.java` e clique no botão verde de executar.

### Endereços

| O quê | Endereço |
|---|---|
| Interface web | http://localhost:8080 |
| Documentação da API (Swagger) | http://localhost:8080/swagger-ui.html |
| Console do H2 | http://localhost:8080/h2-console |

Na primeira execução o banco está vazio e a aplicação cadastra **dados de exemplo** (5 categorias, 3 fornecedores, 14 produtos, 4 clientes e 4 vendas) para a demonstração. Para desligar, use `app.carga-inicial=false` em `application.properties`.

## Banco de dados

### H2 (padrão — não precisa instalar nada)

Os dados ficam gravados em `./data/erp-moda.mv.db` e continuam lá depois de reiniciar. Para começar do zero, pare a aplicação e apague a pasta `data/`.

Console do H2: http://localhost:8080/h2-console

- JDBC URL: `jdbc:h2:file:./data/erp-moda`
- Usuário: `sa`
- Senha: *(vazia)*

### MySQL (opcional)

1. Crie o banco executando `database/criar_banco_mysql.sql` (as tabelas são criadas pelo Hibernate na primeira execução).
2. Informe a senha por variável de ambiente (nunca no código) e rode com o perfil `mysql`:

```powershell
$env:DB_PASSWORD="sua_senha"; .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

Variáveis aceitas: `DB_HOST` (padrão `localhost`), `DB_PORT` (`3306`), `DB_USER` (`root`) e `DB_PASSWORD`.

## Testes

```powershell
.\mvnw.cmd test
```

São 13 testes de integração (`ErpModaApplicationTests`) que sobem a aplicação com H2 em memória e verificam o CRUD, as validações, as regras de negócio e a exportação.

## Estrutura do código

```
src/main/java/br/edu/ifsul/erpmoda
├── controller/   Endpoints REST (recebem e devolvem DTOs)
├── service/      Regras de negócio e transações
├── repository/   Interfaces Spring Data JPA (consultas ao banco)
├── entity/       Entidades JPA (tabelas) e enums
├── dto/          Records de entrada (com validação) e de saída
├── exception/    Exceções do domínio e tratamento global de erros
└── config/       Carga inicial de dados de exemplo
src/main/resources
├── static/       Interface web (index.html, css/, js/)
└── application*.properties   Configuração (perfis h2 e mysql)
```

O fluxo de uma requisição é sempre **Controller → Service → Repository → Banco**. O controller nunca expõe entidades: converte para DTOs (`ProdutoResponse`, `VendaResponse`...), o que evita expor dados internos e problemas de serialização com relacionamentos.

## Entidades e relacionamentos

```
Categoria 1 ──── N Produto N ──── 1 Fornecedor
                     │
                     1
                     │
                     N
Cliente 1 ── N Venda 1 ── N ItemVenda
```

| Entidade | Principais campos |
|---|---|
| `Categoria` | nome (único), descrição |
| `Fornecedor` | razão social, CNPJ (único), e-mail, telefone, cidade |
| `Produto` | SKU (único), nome, tamanho (PP…XG, Único), cor, preço de custo, preço de venda, estoque, estoque mínimo, ativo, categoria, fornecedor |
| `Cliente` | nome, CPF (único), e-mail, telefone, cidade, data de cadastro |
| `Venda` | cliente, data, status (concluída/cancelada), forma de pagamento, subtotal, desconto, total, observação, itens |
| `ItemVenda` | venda, produto, quantidade, preço unitário (congelado no momento da venda), subtotal |

## Regras de negócio

1. **SKU, CNPJ, CPF e nome de categoria são únicos** (409 se repetir). CPF e CNPJ são aceitos com ou sem máscara e salvos só com dígitos.
2. **Preço de venda não pode ser menor que o preço de custo.**
3. **Venda baixa o estoque** de cada peça; não é possível vender mais do que há em estoque nem vender produto inativo.
4. Itens repetidos do mesmo produto numa venda são **agrupados** antes de validar o estoque.
5. O **preço do item fica gravado** na venda: mudar o preço do produto depois não altera vendas antigas.
6. O **desconto não pode passar do subtotal**.
7. **Cancelar uma venda devolve as peças ao estoque**; uma venda cancelada não pode ser cancelada de novo nem editada.
8. Só **vendas canceladas podem ser excluídas** (vendas concluídas compõem o faturamento).
9. **Ajuste manual de estoque** (entrada/saída) exige motivo e não deixa o estoque negativo.
10. **Não se exclui** categoria ou fornecedor com produtos, produto que já foi vendido (deve ser inativado) nem cliente com compras.
11. Produtos com **estoque igual ou abaixo do mínimo** aparecem no painel em *Repor estoque*.

## API REST

Todas as rotas começam com `/api`. Erros voltam sempre no mesmo formato:

```json
{ "timestamp": "2026-12-15T16:33:32", "status": 400, "erro": "Bad Request",
  "mensagem": "Dados inválidos. Verifique os campos destacados.", "caminho": "/api/produtos",
  "campos": { "sku": "O SKU é obrigatório" } }
```

| Código | Quando |
|---|---|
| 200 / 201 / 204 | Sucesso (201 no cadastro, com cabeçalho `Location`; 204 na exclusão) |
| 400 | Validação dos campos ou parâmetro inválido |
| 404 | Registro não encontrado |
| 409 | Regra de negócio violada |

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/categorias` | Lista categorias (com total de produtos) |
| GET / POST / PUT / DELETE | `/api/categorias/{id}` | CRUD de categoria |
| GET / POST / PUT / DELETE | `/api/fornecedores[/{id}]` | CRUD de fornecedor |
| GET | `/api/produtos?busca=&categoriaId=&estoqueBaixo=` | Lista produtos com filtros |
| GET / POST / PUT / DELETE | `/api/produtos[/{id}]` | CRUD de produto |
| POST | `/api/produtos/{id}/estoque` | Ajuste de estoque `{ "quantidade": 10, "motivo": "..." }` |
| GET | `/api/clientes?busca=` | Lista clientes (busca por nome ou CPF) |
| GET / POST / PUT / DELETE | `/api/clientes[/{id}]` | CRUD de cliente |
| GET | `/api/vendas?status=CONCLUIDA` | Lista vendas |
| POST | `/api/vendas` | Registra venda (baixa estoque) |
| PUT | `/api/vendas/{id}` | Corrige forma de pagamento/observação |
| PATCH | `/api/vendas/{id}/cancelar` | Cancela e devolve estoque |
| DELETE | `/api/vendas/{id}` | Exclui venda cancelada |
| GET | `/api/dashboard` | Indicadores do painel |
| GET | `/api/exportar/produtos?formato=json\|xml` | Exporta catálogo |
| GET | `/api/exportar/vendas?formato=json\|xml&status=` | Exporta vendas com itens |
| GET | `/api/exportar/clientes?formato=json\|xml` | Exporta clientes |

Exemplo de venda:

```json
POST /api/vendas
{
  "clienteId": 1,
  "formaPagamento": "PIX",
  "desconto": 10.00,
  "observacao": "Cliente fidelidade",
  "itens": [ { "produtoId": 2, "quantidade": 2 }, { "produtoId": 8, "quantidade": 1 } ]
}
```

## Exportação JSON e XML

A tela **Exportar dados** tem botões para baixar cada lista nos dois formatos e uma pré-visualização. Os arquivos são gerados em `ExportacaoService` a partir dos mesmos DTOs da API, embrulhados num envelope com data de geração e total:

```xml
<?xml version='1.0' encoding='UTF-8'?>
<produtos geradoEm="2026-12-15T16:36:06" total="14">
  <produto>
    <id>1</id>
    <sku>CAM-BAS-P-BR</sku>
    <nome>Camiseta Básica Algodão</nome>
    ...
  </produto>
</produtos>
```

```json
{ "geradoEm": "2026-12-15T16:36:06", "total": 14, "produtos": [ { "id": 1, "sku": "CAM-BAS-P-BR", ... } ] }
```

O controller devolve o cabeçalho `Content-Disposition: attachment; filename="produtos-AAAA-MM-DD.xml"`, então o navegador baixa o arquivo.

## Roteiro para a apresentação

1. **Tema e objetivo** — ERP de uma loja de roupas: controlar estoque por SKU (tamanho/cor), vendas e clientes.
2. **Entidades** — mostrar o diagrama acima e os `@ManyToOne`/`@OneToMany` em `Produto` e `Venda`.
3. **Camadas** — abrir `ProdutoController` → `ProdutoService` → `ProdutoRepository` → `Produto` e os DTOs.
4. **CRUD na interface** — cadastrar uma categoria, um produto (tentar salvar vazio para mostrar a validação), editar e excluir.
5. **Integração front/back** — `static/js/api.js` faz `fetch` para `/api/...`; mostrar no DevTools (aba Rede).
6. **Venda** — registrar venda em *Nova venda*, ver o estoque baixar e o painel atualizar; cancelar e ver o estoque voltar.
7. **Exportação** — baixar produtos em XML e vendas em JSON na tela *Exportar dados*.
8. **Regras** — tentar vender acima do estoque, excluir categoria com produtos, preço de venda abaixo do custo (todas retornam 409 com mensagem clara).
