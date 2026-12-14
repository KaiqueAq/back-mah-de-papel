# Mah de Papel — backend

Backend Spring Boot 4.2, Java 25, Spring Data JPA e PostgreSQL. A API preserva os campos e os rótulos de status usados pelo Angular, que consome os endpoints públicos e administrativos descritos abaixo.

## Requisitos

- JDK 25 ou mais recente
- PostgreSQL 16 ou mais recente
- Maven Wrapper (`mvnw.cmd` no Windows ou `./mvnw` no Linux/macOS)

## Criar o banco local

Execute no PostgreSQL:

```sql
CREATE USER mah_dev WITH PASSWORD 'mah_dev';
CREATE DATABASE mah_de_papel OWNER mah_dev;
```

Essas credenciais são somente um exemplo para um PostgreSQL local de desenvolvimento. Use outro usuário e senha em ambientes compartilhados.

O profile `dev` é o padrão e aplica as migrations Flyway antes de validar o schema. Pode-se substituir host, porta, banco, usuário e senha por variáveis de ambiente:

```powershell
$env:DB_HOST = 'localhost'
$env:DB_PORT = '5432'
$env:DB_NAME = 'mah_de_papel'
$env:DB_USERNAME = 'mah_dev'
$env:DB_PASSWORD = 'mah_dev'
$env:ADMIN_USERNAME = 'admin'
$env:ADMIN_PASSWORD = 'local-dev-only-change-this-123!'
$env:JWT_SECRET = 'troque-este-segredo-local-por-uma-chave-aleatoria-com-32-bytes'
$env:FRONTEND_ORIGIN = 'http://localhost:4200'
```

O profile `dev` usa `spring.jpa.hibernate.ddl-auto=update` para criar e atualizar as tabelas durante o desenvolvimento. Na primeira inicialização, `DataInitializer` cadastra o administrador e o catálogo inicial compatível com os seis produtos do Angular.

## Iniciar a aplicação

Na pasta `mah`:

```powershell
.\mvnw.cmd spring-boot:run
```

O Maven Wrapper está configurado para Maven 3.9.16. Para outro ambiente, use `./mvnw spring-boot:run`.

## Iniciar junto com o frontend Angular

Inicie primeiro o backend e então, na pasta `front-mah-de-papel/mah-de-papel`, execute:

```powershell
npm start
```

O Angular usa `http://localhost:8080/api` em desenvolvimento local e `https://mah-api.onrender.com/api` no site publicado. Para outra URL, defina `window.__MAH_API_BASE__` antes dos scripts Angular serem carregados no `src/index.html`, por exemplo `window.__MAH_API_BASE__ = 'https://api.exemplo.com/api'`. O token JWT é obtido no login e enviado automaticamente nas operações administrativas. Em produção, ajuste `FRONTEND_ORIGIN` para a origem pública do frontend.

Swagger UI: `http://localhost:8080/swagger-ui.html`  
OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Perfil de produção

Ative `prod` e forneça todos os valores por ambiente ou por um gerenciador de segredos. Não há credenciais de produção no repositório. O profile usa PostgreSQL com SSL obrigatório, aplica migrations Flyway e valida o schema com Hibernate.

```text
SPRING_PROFILES_ACTIVE=prod
DB_HOST=<host>
DB_PORT=<porta>
DB_NAME=<banco>
DB_USERNAME=<usuario>
DB_PASSWORD=<segredo>
JWT_SECRET=<segredo aleatorio com pelo menos 32 bytes>
JWT_EXPIRATION_MINUTES=60
ADMIN_USERNAME=<usuario administrativo>
ADMIN_PASSWORD=<senha inicial com 12 a 72 bytes>
FRONTEND_ORIGIN=<origem do frontend>
```

Produção mantém `spring.jpa.hibernate.ddl-auto=validate`; as migrations versionadas em `src/main/resources/db/migration` criam e atualizam as tabelas antes da validação do Hibernate.

## Deploy no Render

O arquivo `render.yaml` configura um serviço Docker com Java 25 e um PostgreSQL gerenciado na região da Virgínia. No dashboard do Render, crie um Blueprint apontando para este repositório e confirme os recursos gratuitos. O Blueprint gera automaticamente os segredos JWT e a senha inicial do administrador. Consulte e guarde `ADMIN_PASSWORD` nas variáveis de ambiente do serviço para fazer login; o usuário inicial é `admin`.

`FRONTEND_ORIGIN` está configurado como `https://front-mah-de-papel.vercel.app`; mantenha esse valor nas variáveis de ambiente do backend para permitir chamadas do site publicado. O plano gratuito do serviço pode suspender a aplicação após inatividade; o PostgreSQL gratuito expira 30 dias após a criação. Faça export dos dados antes da expiração ou migre o banco para um plano persistente. O plano gratuito é para testes e não deve ser usado em produção.

O usuário inicial é criado apenas se ainda não existir. Alterar `ADMIN_PASSWORD` depois da primeira inicialização não troca a senha persistida; faça a rotação por um procedimento administrativo controlado.

## Executar os testes

```powershell
.\mvnw.cmd test
```

Os testes unitários usam Mockito e não acessam PostgreSQL. O teste de contexto/segurança usa H2 em memória no profile `test`; não é necessário um servidor PostgreSQL para testar.

## Autenticação e autorização

O login aceita `usuario` e `senha`. O usuário pode ficar em branco no login demonstrativo do Angular; nesse caso, o backend usa o usuário de administrador configurado.

```http
POST /api/auth/login
Content-Type: application/json

{"usuario":"admin","senha":"<ADMIN_PASSWORD>"}
```

Resposta: `token`, `tokenType` (`Bearer`), `expiresAt` e `usuario`. Envie `Authorization: Bearer <token>` nas rotas administrativas. O token recebe o papel `ROLE_ADMIN`; credenciais inválidas retornam `401`.

## Rotas

### Públicas

| Método | Rota | Uso |
| --- | --- | --- |
| `POST` | `/api/auth/login` | Login administrativo e emissão de JWT |
| `GET` | `/api/produtos` | Catálogo |
| `GET` | `/api/produtos/{id}` | Produto |
| `POST` | `/api/pedidos` | Criar pedido; preço e total são calculados no servidor |
| `POST` | `/api/pedidos/rastreamento` | Consultar pedidos pelo telefone |
| `GET` | `/api/agenda/disponibilidade?inicio=AAAA-MM-DD&fim=AAAA-MM-DD&produtoIds=1&produtoIds=2` | Dias úteis, capacidade, bloqueios e prazo mínimo |
| `GET` | `/swagger-ui.html` | Swagger UI |
| `GET` | `/v3/api-docs` | OpenAPI JSON |

Exemplo de pedido no formato do modelo Angular:

```json
{
  "cliente": "Ana Souza",
  "telefone": "(71) 98888-7777",
  "email": "ana@example.com",
  "tema": "Flores do campo",
  "nomeFrase": "Para Ana, com carinho",
  "paleta": "azul e rosa",
  "observacoes": "",
  "linkReferencia": "",
  "dataDesejada": "2027-01-15",
  "itens": [{"produtoId": 2, "quantidade": 2}]
}
```

Campos extras enviados pelo modelo Angular, como `valor`, `preco`, `nome` e `prazo` nos itens, não são usados para calcular o pedido. Os preços vêm do produto armazenado. O código é criado pelo backend no formato `MAH-XXXXXXXXXX`.

```http
POST /api/pedidos/rastreamento
Content-Type: application/json

{"telefone":"(71) 98888-7777"}
```

O rastreamento retorna uma lista ordenada do pedido mais recente ao mais antigo, contendo apenas os dados necessários à tela de acompanhamento. A tela permite selecionar entre vários pedidos associados ao mesmo telefone. Telefone sem pedidos produz `404`; o telefone é normalizado para dígitos antes da comparação.

No passo de referências, o cliente pode anexar uma imagem PNG, JPEG, WebP ou GIF, ou um PDF de até 3 MB. O arquivo é enviado junto à criação do pedido. A listagem administrativa mostra e-mail, link e nome do arquivo sem baixar o conteúdo; use **Ampliar detalhes** para visualizar a imagem ou abrir o PDF. Em produção, aplique a alteração de schema antes de iniciar a versão nova:

```sql
ALTER TABLE pedidos ADD COLUMN nome_arquivo_referencia VARCHAR(255) NULL;
ALTER TABLE pedidos ADD COLUMN arquivo_referencia LONGTEXT NULL;
```

### Administrativas (`ROLE_ADMIN`)

| Método | Rota | Uso |
| --- | --- | --- |
| `POST` | `/api/produtos` | Criar produto |
| `PUT` | `/api/produtos/{id}` | Editar produto |
| `DELETE` | `/api/produtos/{id}` | Excluir produto |
| `GET` | `/api/pedidos` | Listar pedidos |
| `GET` | `/api/pedidos/{codigo}` | Consultar detalhes administrativos |
| `GET` | `/api/pedidos/{codigo}/referencia` | Consultar o arquivo de referência do pedido |
| `PATCH` | `/api/pedidos/{id}/status` | Atualizar status |
| `GET` | `/api/agenda/bloqueios?inicio=AAAA-MM-DD&fim=AAAA-MM-DD` | Listar bloqueios |
| `PUT` | `/api/agenda/bloqueios/{data}` | Bloquear ou liberar data |

Status aceitos e devolvidos no formato esperado pelo Angular: `Novo`, `Aguardando Pagamento`, `Em Produção`, `Aguardando Aprovação`, `Finalizado`.

As operações de criação e finalização de pedidos bloqueiam a linha da data da agenda dentro da transação, verificam bloqueios, dias úteis, prazo de produção e o limite de três pedidos por dia antes de gravar.

## Configuração adicional

- CORS usa `FRONTEND_ORIGIN` (Vercel em produção; `http://localhost:4200` no ambiente local).
- Swagger documenta rotas públicas e marca as operações administrativas com Bearer JWT.
- Imagens de produto aceitam caminho de asset, URL ou Data URL enviada pelo formulário Angular.
