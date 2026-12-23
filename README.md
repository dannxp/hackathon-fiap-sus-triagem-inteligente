# API de Triagem e Fila SUS

MVP de back-end para demonstrar apoio à organização da fila de uma unidade de saúde. A API recebe sinais de avaliação informados pela equipe, gera uma sugestão explicável, permite revisão profissional e registra alterações de prioridade.

> **Demonstração acadêmica:** P1/P2/P3 e os sinais de avaliação são categorias ilustrativas, não um protocolo clínico validado. A API não diagnostica, não substitui profissionais e não deve ser usada em atendimento real. Use somente dados fictícios; não envie dados pessoais ou de saúde reais.

## Arquitetura

Monólito organizado em arquitetura hexagonal:

```text
REST / Spring MVC (adaptador de entrada)
              |
       Portas de entrada
              |
     Casos de uso da aplicação
              |
   Domínio e política demonstrativa
              |
        Portas de saída
          /          \
 PostgreSQL/JPA    Relógio
 SQL Server/JPA    (adaptador)
```

- `domain`: entidades, estados, prioridades e política demonstrativa; sem dependência de Spring ou JPA.
- `application`: casos de uso e portas de entrada/saída.
- `adapter/in/rest`: API HTTP, validação e tradução de erros.
- `adapter/out/persistence`: adaptador JPA para PostgreSQL local ou SQL Server/Azure SQL.
- Flyway usa migrações separadas por banco; Hibernate valida o esquema, sem alterá-lo automaticamente.

## Executar localmente

Requisitos: JDK 21, Maven 3.9+ e Docker Compose.

```powershell
docker compose up -d db
mvn spring-boot:run
```

A aplicação fica em `http://localhost:8080`. Swagger UI: `http://localhost:8080/swagger-ui.html`; saúde: `http://localhost:8080/actuator/health`.

O `docker-compose.yml` usa usuário e senha fixos **somente para desenvolvimento local**. Em outros ambientes, configure `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD` como variáveis protegidas.

## Fluxo para demonstração

Crie um atendimento fictício:

```powershell
curl.exe -X POST http://localhost:8080/api/v1/atendimentos `
  -H "Content-Type: application/json" `
  -d '{\"referenciaPaciente\":\"demo-001\",\"queixaPrincipal\":\"Exemplo fictício para apresentação\",\"sinaisAvaliacao\":[\"REVISAR_PRIORIDADE\"]}'
```

A resposta usa campos em português, como `prioridadeSugerida`, `prioridade`, `justificativa` e `situacao`. Os sinais são informados pela equipe e apenas mapeados pela regra de demonstração; não são inferidos da queixa.

Exemplo de resposta:

```json
{
  "id": "ef8a3d92-fac5-4e1f-bede-37a7250654df",
  "referenciaPaciente": "demo-001",
  "queixaPrincipal": "Exemplo fictício para apresentação",
  "prioridadeSugerida": "P2",
  "prioridade": "P2",
  "justificativa": "Sinal de avaliação prioritária informado; confirmar prioridade com profissional.",
  "situacao": "AGUARDANDO",
  "criadoEm": "2026-12-22T18:00:00Z",
  "atualizadoEm": "2026-12-22T18:00:00Z"
}
```

| Operação | Endpoint |
|---|---|
| Registrar chegada | `POST /api/v1/atendimentos` |
| Consultar fila aguardando, por prioridade e antiguidade | `GET /api/v1/atendimentos/fila` |
| Consultar resumo da fila aguardando por prioridade atual | `GET /api/v1/atendimentos/fila/resumo` |
| Consultar atendimento | `GET /api/v1/atendimentos/{id}` |
| Revisar prioridade (motivo e referência do profissional obrigatórios) | `PUT /api/v1/atendimentos/{id}/prioridade` |
| Consultar histórico de revisões | `GET /api/v1/atendimentos/{id}/revisoes-prioridade` |
| Atualizar situação (`AGUARDANDO` → `EM_ATENDIMENTO` → `CONCLUIDO`) | `PATCH /api/v1/atendimentos/{id}/situacao` |

O resumo considera apenas atendimentos `AGUARDANDO`, usa a prioridade atual após revisões e retorna zero para categorias sem itens:

```json
{
  "totalAguardando": 2,
  "quantidadePorPrioridade": {
    "P1": 1,
    "P2": 0,
    "P3": 1
  }
}
```

Exemplo de revisão:

```json
{
  "prioridade": "P1",
  "referenciaProfissional": "profissional-demo-01",
  "motivo": "Reavaliação fictícia para a demonstração"
}
```

Para atualizar a situação, envie `{"situacao":"EM_ATENDIMENTO"}` para `PATCH /api/v1/atendimentos/{id}/situacao`.

## Testes

```powershell
mvn --batch-mode verify
```

Os testes cobrem precedência das regras demonstrativas, justificativas e transições válidas de estado.

## Entrega do hackathon

Hospedar na Azure **não é um requisito do enunciado FIAP**. O MVP pode ser demonstrado localmente com Docker/PostgreSQL e Swagger ou Postman. A entrega também inclui pitch em vídeo (até 8 minutos), demonstração do MVP em vídeo (até 8 minutos), relatório e links do repositório/material conforme as instruções do hackathon.

## Hospedagem opcional: Azure SQL Database e App Service

O perfil local continua usando PostgreSQL. Para Azure SQL, ative o perfil `sqlserver`; ele seleciona as migrações SQL Server do Flyway. O enunciado FIAP não exige hospedagem Azure.

### Azure SQL Database Free

A oferta Azure SQL Free anuncia até 10 bancos por assinatura, cada um com 100.000 vCore-segundos mensais e 32 GB para dados e backup. No assistente de criação, aplique a oferta gratuita e selecione **Auto-pause the database until next month** ao atingir o limite. Não selecione a opção para continuar com cobranças. A oferta pode depender do tipo de assinatura; confirme se aparece no seu Portal. Consulte [detalhes e limites da oferta](https://learn.microsoft.com/en-us/azure/azure-sql/database/free-offer?view=azuresql) e a [FAQ de elegibilidade](https://learn.microsoft.com/en-us/azure/azure-sql/database/free-tier-faq?view=azuresql).

### App Service

O plano Linux F1 tem limites de CPU/armazenamento e não oferece SLA; pode servir para testes curtos, mas não garante disponibilidade contínua. Um plano B1 tem custo e consome o crédito da assinatura. Confira SKU, região e estimativa antes de confirmar. Veja os [limites do App Service Linux](https://azure.microsoft.com/en-us/pricing/details/app-service/linux/).

### Configuração e deploy manual

1. Use uma região permitida pela assinatura (por exemplo, `South Africa North`) e confirme que tanto o Azure SQL Free quanto o App Service escolhido estão disponíveis nela.
2. No App Service, configure `SPRING_PROFILES_ACTIVE=sqlserver`, `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD` em **Settings → Environment variables**. Formato da URL:

   ```text
   jdbc:sqlserver://<servidor>.database.windows.net:1433;databaseName=triagem;encrypt=true;trustServerCertificate=false;hostNameInCertificate=*.database.windows.net;loginTimeout=30;
   ```

3. No firewall do logical server SQL, permita somente os IPs de saída do App Service. Não habilite a regra ampla que permite acesso de todos os serviços Azure.
4. Configure o comando de inicialização do App Service para `java -jar /home/site/wwwroot/app.jar`.
5. Execute `mvn --batch-mode clean verify` localmente e faça deploy manual com Azure CLI:

   ```powershell
   az login
   az account set --subscription "Azure for Students"
   az webapp deploy --resource-group rg-sus-triagem-dev --name <nome-do-app> --src-path target\sus-triagem-api-0.0.1-SNAPSHOT.jar --type jar
   ```

   Consulte [deploy de JAR no App Service](https://learn.microsoft.com/en-us/azure/app-service/deploy-zip). Nenhuma senha deve ser commitada ou enviada pelo chat.

6. Valide `https://<nome-do-app>.azurewebsites.net/actuator/health` e `/swagger-ui.html`.

O workflow `.github/workflows/deploy-azure.yml` executa testes e publica automaticamente no App Service quando mudanças em `pom.xml`, `src/` ou no próprio workflow chegam à branch `main`; também pode ser iniciado manualmente. Antes de publicar, ele verifica a cota do App Service; depois, reinicia a aplicação e exige tanto `/actuator/health` em `UP` quanto `GET /api/v1/atendimentos/fila` disponível. Ele usa minutos do GitHub Actions. Configure no repositório as variáveis `AZURE_WEBAPP_NAME`, `AZURE_CLIENT_ID`, `AZURE_TENANT_ID` e `AZURE_SUBSCRIPTION_ID`. O workflow usa o resource group `rg-sus-triagem-dev`; atualize-o nele se mover o App Service. Crie no Microsoft Entra ID uma identidade federada para `dannxp/hackathon-fiap-sus-triagem-inteligente` com permissão **Website Contributor** limitada a este App Service. A autenticação usa OIDC, sem senha ou publish profile permanente no GitHub. A API não tem autenticação ainda: use somente dados fictícios e adicione controle de acesso antes de compartilhar publicamente.

## Limites e próximos passos

- Não há autenticação/autorização nesta versão; mantenha a demonstração em ambiente controlado e não use dados reais.
- As referências de paciente e profissional são identificadores fictícios fornecidos pelo cliente, não identidades autenticadas.
- Antes de qualquer uso real, seriam necessários protocolo de triagem aprovado por profissionais, segurança/autorização, auditoria de acesso, avaliação de privacidade/LGPD, monitoramento e validação clínica e operacional.
