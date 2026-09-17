package espm.qsoftaigovernance.ingestao.application;

/** Falha controlada do fluxo de importação, sem incluir conteúdo do arquivo. */
public class ImportacaoException extends RuntimeException {

    private final Tipo tipo;

    public ImportacaoException(Tipo tipo, String mensagem) {
        super(mensagem);
        this.tipo = tipo;
    }

    public Tipo tipo() {
        return tipo;
    }

    public enum Tipo {
        REQUISICAO_INVALIDA,
        TIPO_ARQUIVO_DESCONHECIDO,
        ESQUEMA_INVALIDO,
        ARQUIVO_MUITO_GRANDE,
        LOTE_NAO_ENCONTRADO,
        LOTE_NAO_CONFIRMAVEL,
        LOTE_NAO_CANCELAVEL,
        CONFLITO_DE_REPROCESSAMENTO,
        CONFLITO_NA_CONFIRMACAO
    }
}
