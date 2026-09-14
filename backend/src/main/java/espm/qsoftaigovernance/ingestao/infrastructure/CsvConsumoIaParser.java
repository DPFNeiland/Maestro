package espm.qsoftaigovernance.ingestao.infrastructure;

import espm.qsoftaigovernance.governanca.application.RegistrarConsumoIaCommand;
import espm.qsoftaigovernance.governanca.application.ValidarConsumoIaUseCase;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.Linha;
import espm.qsoftaigovernance.ingestao.application.ImportacaoException;
import espm.qsoftaigovernance.ingestao.application.NormalizadorBaseTratada;
import espm.qsoftaigovernance.ingestao.application.spi.ArquivoConsumoIaParser;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static espm.qsoftaigovernance.ingestao.application.ImportacaoException.Tipo.ARQUIVO_MUITO_GRANDE;
import static espm.qsoftaigovernance.ingestao.application.ImportacaoException.Tipo.REQUISICAO_INVALIDA;

/** Converte o CSV definitivo de {@code ai_usage_logs} para o contrato interno. */
@Component
public class CsvConsumoIaParser implements ArquivoConsumoIaParser {

    private static final int MAXIMO_REGISTROS_CSV = 10_001;
    private static final List<String> COLUNAS = List.of(
            "usage_id", "timestamp", "employee_id", "company_id", "department_id",
            "ai_tool_id", "model_id", "application", "request_count", "input_tokens",
            "output_tokens", "latency_ms", "request_status", "project_id", "cost_center"
    );
    private static final DateTimeFormatter DATA_HORA = new DateTimeFormatterBuilder()
            .appendValue(ChronoField.YEAR, 4).appendPattern("-MM-dd['T'][ ]HH:mm:ss")
            .toFormatter().withResolverStyle(ResolverStyle.STRICT);

    private final ValidarConsumoIaUseCase validarConsumo;

    public CsvConsumoIaParser(ValidarConsumoIaUseCase validarConsumo) {
        this.validarConsumo = validarConsumo;
    }

    @Override
    public List<Linha> analisar(byte[] conteudo, String empresaId) {
        var registros = lerCsv(decodificar(conteudo));
        if (registros.isEmpty()) {
            throw new ImportacaoException(REQUISICAO_INVALIDA, "O arquivo CSV deve conter um cabeçalho.");
        }
        var cabecalho = mapearCabecalho(registros.getFirst());
        var resultado = new ArrayList<Linha>();
        var idsNoArquivo = new HashSet<String>();

        for (var indice = 1; indice < registros.size(); indice++) {
            var numeroLinha = indice + 1;
            var valores = registros.get(indice);
            if (valores.stream().allMatch(String::isBlank)) {
                continue;
            }
            if (valores.size() != cabecalho.size()) {
                resultado.add(new Linha(numeroLinha, false,
                        "Quantidade de colunas diferente do cabeçalho.", null));
                continue;
            }

            try {
                var comando = converter(valores, cabecalho, empresaId);
                validarConsumo.validar(comando);
                if (!idsNoArquivo.add(comando.id())) {
                    resultado.add(new Linha(numeroLinha, false,
                            "usage_id duplicado dentro do arquivo.", null));
                } else {
                    resultado.add(new Linha(numeroLinha, true, null, comando));
                }
            } catch (CampoInvalidoException exception) {
                resultado.add(new Linha(numeroLinha, false, exception.getMessage(), null));
            } catch (IllegalArgumentException exception) {
                resultado.add(new Linha(numeroLinha, false,
                        "Campos fora do contrato permitido para ai_usage_logs.", null));
            }
        }

        if (resultado.isEmpty()) {
            throw new ImportacaoException(REQUISICAO_INVALIDA, "O arquivo CSV não contém linhas de dados.");
        }
        return List.copyOf(resultado);
    }

    private static RegistrarConsumoIaCommand converter(
            List<String> valores,
            Map<String, Integer> cabecalho,
            String empresaEsperada
    ) {
        var empresaArquivo = obrigatorio(valor(valores, cabecalho, "company_id"), "company_id");
        if (!empresaEsperada.equals(empresaArquivo)) {
            throw new CampoInvalidoException("company_id não corresponde ao tenant autenticado.");
        }
        return new RegistrarConsumoIaCommand(
                obrigatorio(valor(valores, cabecalho, "usage_id"), "usage_id"),
                dataHora(valor(valores, cabecalho, "timestamp")),
                obrigatorio(valor(valores, cabecalho, "employee_id"), "employee_id"),
                empresaArquivo,
                obrigatorio(valor(valores, cabecalho, "department_id"), "department_id"),
                obrigatorio(valor(valores, cabecalho, "ai_tool_id"), "ai_tool_id"),
                obrigatorio(valor(valores, cabecalho, "model_id"), "model_id"),
                obrigatorio(valor(valores, cabecalho, "application"), "application"),
                inteiro(valor(valores, cabecalho, "request_count"), "request_count"),
                longo(valor(valores, cabecalho, "input_tokens"), "input_tokens"),
                longo(valor(valores, cabecalho, "output_tokens"), "output_tokens"),
                latencia(valor(valores, cabecalho, "latency_ms")),
                obrigatorio(valor(valores, cabecalho, "request_status"), "request_status"),
                opcional(valor(valores, cabecalho, "project_id")),
                opcional(valor(valores, cabecalho, "cost_center"))
        );
    }

    private static Map<String, Integer> mapearCabecalho(List<String> valores) {
        var mapa = new HashMap<String, Integer>();
        for (var indice = 0; indice < valores.size(); indice++) {
            var coluna = valores.get(indice).trim();
            if (mapa.put(coluna, indice) != null) {
                throw new ImportacaoException(REQUISICAO_INVALIDA, "O cabeçalho possui colunas duplicadas.");
            }
        }
        if (!mapa.keySet().equals(Set.copyOf(COLUNAS))) {
            throw new ImportacaoException(REQUISICAO_INVALIDA,
                    "O cabeçalho deve conter exatamente as colunas documentadas para ai_usage_logs.");
        }
        return mapa;
    }

    private static String decodificar(byte[] conteudo) {
        try {
            var decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT);
            var texto = decoder.decode(ByteBuffer.wrap(conteudo)).toString();
            return texto.startsWith("\uFEFF") ? texto.substring(1) : texto;
        } catch (CharacterCodingException exception) {
            throw new ImportacaoException(REQUISICAO_INVALIDA, "O arquivo deve utilizar codificação UTF-8.");
        }
    }

    private static List<List<String>> lerCsv(String texto) {
        var linhas = new ArrayList<List<String>>();
        var linha = new ArrayList<String>();
        var campo = new StringBuilder();
        var entreAspas = false;
        var aspasFechadas = false;
        for (var indice = 0; indice < texto.length(); indice++) {
            var atual = texto.charAt(indice);
            if (entreAspas) {
                if (atual == '"' && indice + 1 < texto.length() && texto.charAt(indice + 1) == '"') {
                    campo.append('"');
                    indice++;
                } else if (atual == '"') {
                    entreAspas = false;
                    aspasFechadas = true;
                } else {
                    campo.append(atual);
                }
            } else if (aspasFechadas && atual != ',' && atual != '\n' && atual != '\r') {
                throw new ImportacaoException(REQUISICAO_INVALIDA,
                        "O arquivo CSV contém caracteres após o fechamento de aspas.");
            } else if (atual == '"' && campo.isEmpty()) {
                entreAspas = true;
            } else if (atual == '"') {
                throw new ImportacaoException(REQUISICAO_INVALIDA,
                        "O arquivo CSV contém aspas em posição inválida.");
            } else if (atual == ',') {
                linha.add(campo.toString());
                campo.setLength(0);
                aspasFechadas = false;
            } else if (atual == '\n' || atual == '\r') {
                linha.add(campo.toString());
                campo.setLength(0);
                linhas.add(List.copyOf(linha));
                validarQuantidadeRegistros(linhas.size());
                linha.clear();
                aspasFechadas = false;
                if (atual == '\r' && indice + 1 < texto.length() && texto.charAt(indice + 1) == '\n') {
                    indice++;
                }
            } else {
                campo.append(atual);
            }
        }
        if (entreAspas) {
            throw new ImportacaoException(REQUISICAO_INVALIDA, "O arquivo CSV contém aspas não finalizadas.");
        }
        if (!campo.isEmpty() || !linha.isEmpty()) {
            linha.add(campo.toString());
            linhas.add(List.copyOf(linha));
            validarQuantidadeRegistros(linhas.size());
        }
        return linhas;
    }

    private static void validarQuantidadeRegistros(int quantidade) {
        if (quantidade > MAXIMO_REGISTROS_CSV) {
            throw new ImportacaoException(ARQUIVO_MUITO_GRANDE,
                    "O arquivo deve possuir no máximo 10000 linhas de dados.");
        }
    }

    private static String valor(List<String> valores, Map<String, Integer> cabecalho, String coluna) {
        return valores.get(cabecalho.get(coluna));
    }

    private static String obrigatorio(String valor, String campo) {
        var normalizado = opcional(valor);
        if (normalizado == null) {
            throw new CampoInvalidoException(campo + " é obrigatório.");
        }
        return normalizado;
    }

    private static String opcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private static LocalDateTime dataHora(String valor) {
        try {
            return LocalDateTime.parse(obrigatorio(valor, "timestamp"), DATA_HORA);
        } catch (DateTimeParseException exception) {
            throw new CampoInvalidoException("timestamp deve seguir uuuu-MM-dd HH:mm:ss.");
        }
    }

    private static Integer inteiro(String valor, String campo) {
        try {
            return Integer.valueOf(obrigatorio(valor, campo));
        } catch (NumberFormatException exception) {
            throw new CampoInvalidoException(campo + " deve ser um inteiro válido.");
        }
    }

    private static Long longo(String valor, String campo) {
        try {
            return Long.valueOf(obrigatorio(valor, campo));
        } catch (NumberFormatException exception) {
            throw new CampoInvalidoException(campo + " deve ser um inteiro válido.");
        }
    }

    private static BigDecimal latencia(String valor) {
        try {
            return NormalizadorBaseTratada.normalizarLatenciaMs(valor);
        } catch (IllegalArgumentException exception) {
            throw new CampoInvalidoException("latency_ms deve ser um decimal não negativo ou vazio.");
        }
    }

    private static final class CampoInvalidoException extends IllegalArgumentException {
        private CampoInvalidoException(String mensagem) {
            super(mensagem);
        }
    }
}
