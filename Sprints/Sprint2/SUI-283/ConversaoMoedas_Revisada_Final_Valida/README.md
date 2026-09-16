# Conversão de Moedas

API REST simples para conversão de moedas com taxa de câmbio fornecida por um provider substituível. A implementação atual possui um provider real baseado no Frankfurter no profile `prod` e um provider mockado com taxas fixas para desenvolvimento/testes. O profile `prod` é ativado por padrão e usa o provider real Frankfurter. O mock fica disponível apenas no profile `mock` para desenvolvimento/testes. A origem informada na resposta vem do próprio provider e não fica acoplada ao serviço. Conversões entre a mesma moeda usam taxa 1.0000 sem consultar o provider. Essa é uma regra explícita do domínio: a conversão é concluída localmente, mantendo valor e moeda originais, registrando a taxa 1.0000, a fonte `SYSTEM` e a data de processamento como referência da taxa.

## Execução

Requisitos:
- JDK 25
- acesso à rede para o Maven Wrapper baixar o Maven quando necessário
- o profile `prod` usa o provider real Frankfurter; o profile `mock` deve ser usado apenas para desenvolvimento/testes
- com o `prod` padrão, a aplicação usa o provider real; se um ambiente desativar esse profile, ele precisa fornecer outra implementação de `ExchangeRateProvider`

Para executar a aplicação localmente com o provider mock:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=mock
```

Em produção, o profile `prod` é o padrão e usa o provider real Frankfurter. Para desenvolvimento/testes com taxas determinísticas, ative explicitamente o profile `mock`.

Para validar o projeto e os testes (JDK 25):

```bash
./mvnw -B verify
```

A regra de determinismo é validada no teste de reprocessamento: para a mesma entrada e a mesma cotação, os campos de conversão e auditoria (`originalAmount`, moedas, `exchangeRate`, `rateDate`, `source` e `targetAmount`) permanecem iguais entre execuções. `quoteId` continua diferente em cada processamento porque identifica a ocorrência de auditoria, e `convertedAt` representa o instante de cada processamento.

No Windows:

```powershell
.\mvnw.cmd -B verify
```

## Endpoint

`POST /api/currency/convert`

Exemplo:

```json
{
  "originalAmount": 100.00,
  "originalCurrency": "BRL",
  "targetCurrency": "USD"
}
```

Códigos de moeda são normalizados para maiúsculas e o valor de entrada aceita no máximo 18 dígitos inteiros e 2 casas decimais. A taxa do provider deve ter no máximo 18 dígitos inteiros; sua precisão pode ser superior a 4 casas na entrada, mas a taxa usada no cálculo é arredondada para 4 casas com `HALF_UP` e o valor final para 2 casas com `HALF_UP`. A resposta bem-sucedida também informa `rateDate`, que representa a data da cotação usada. Uma taxa positiva que arredonde para `0.0000` é rejeitada como cotação incompatível com a precisão suportada; um valor final positivo antes do arredondamento pode resultar em `0.00`. O valor convertido suporta no máximo 18 dígitos inteiros; quando a conversão ultrapassa esse limite, a API retorna `422 Unprocessable Entity`. Quando a taxa não está disponível (`Optional.empty()` no contrato do provider), a API retorna `202 Accepted` com status `PENDING_RATE`, preservando os dados de origem e deixando `rateDate`, `exchangeRate` e `targetAmount` nulos. Isso é diferente de falha de integração: indisponibilidade, resposta inválida ou erro inesperado do provider retorna `503 Service Unavailable` e nunca é convertido silenciosamente em pendência. Erros de entrada retornam `400` no formato Problem Details.

### Provider real

O profile `prod` utiliza o endpoint público v2 do Frankfurter para buscar a taxa mais recente disponível para o par solicitado. O serviço público não exige chave de API. Falhas temporárias ou respostas inválidas do provider são convertidas em `503`; um `404` do Frankfurter significa que não há cotação disponível para o par e é representado por `Optional.empty()`, que o serviço expõe como `PENDING_RATE` (`202`). Códigos de moeda rejeitados (`400`/`422`) retornam `400`.

Para usar outro endpoint compatível, sobrescreva `exchange-rate.provider.base-url`, `exchange-rate.provider.connect-timeout-ms` e `exchange-rate.provider.read-timeout-ms` por configuração de ambiente. Essas propriedades são validadas na inicialização.

### Contrato do provider

`ExchangeRateQuote` representa a cotação bruta recebida do provider, incluindo a data da cotação. Essa cotação pode possuir mais de 4 casas decimais, desde que respeite o limite de magnitude. Antes do cálculo, o serviço normaliza a taxa para 4 casas com `HALF_UP`. A taxa exposta no resultado representa essa versão normalizada. No contrato de `ExchangeRateProvider`, `Optional.empty()` significa exclusivamente que não há cotação disponível para o par solicitado; falhas de integração e respostas inválidas devem ser comunicadas por exceção.

Respostas inválidas do provider resultam em `503 Service Unavailable`, exceto rejeições de entrada/moeda (`400`/`422`), que são convertidas pelo serviço em `400 Bad Request`. Erros de integração permanecem encapsulados em `ExchangeRateProviderException` e não vazam detalhes internos. Exceções inesperadas do provider continuam resultando em `503 Service Unavailable`. Exceções não previstas fora da integração são convertidas em `500 Internal Server Error` sem exposição de detalhes internos ao cliente.
