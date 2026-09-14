package espm.qsoftaigovernance.ingestao.infrastructure;

import espm.qsoftaigovernance.governanca.application.RegistrarConsumoIaCommand;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.Linha;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.Lote;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.PaginaLotes;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.StatusLote;
import espm.qsoftaigovernance.ingestao.application.spi.LoteImportacaoRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Adaptador JDBC do staging; nenhuma linha é gravada em {@code ai_usage_logs} aqui. */
@Repository
public class LoteImportacaoJdbcRepository implements LoteImportacaoRepository {

    private final JdbcTemplate jdbc;

    public LoteImportacaoJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void salvar(Lote lote, String usuarioId, List<Linha> linhas) {
        jdbc.update("""
                INSERT INTO import_batches (
                    batch_id, company_id, created_by_user_id, source_file_name, source_sha256,
                    status, total_rows, valid_rows, invalid_rows, created_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, lote.id(), lote.empresaId(), usuarioId, lote.nomeArquivo(), lote.sha256(),
                lote.status().name(), lote.totalLinhas(), lote.linhasValidas(), lote.linhasInvalidas(),
                Timestamp.from(lote.criadoEm()));

        jdbc.batchUpdate("""
                INSERT INTO import_batch_rows (
                    batch_id, row_number, valid, error_message, usage_id, occurred_at, employee_id,
                    company_id, department_id, ai_tool_id, model_id, application, request_count,
                    input_tokens, output_tokens, latency_ms, request_status, project_id, cost_center
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, linhas, 100, (statement, linha) -> {
            var dados = linha.dados();
            statement.setString(1, lote.id());
            statement.setInt(2, linha.numero());
            statement.setBoolean(3, linha.valida());
            statement.setString(4, linha.erro());
            if (dados == null) {
                for (var indice = 5; indice <= 19; indice++) {
                    statement.setNull(indice, Types.NULL);
                }
                return;
            }
            statement.setString(5, dados.id());
            statement.setObject(6, dados.ocorridoEm());
            statement.setString(7, dados.colaboradorId());
            statement.setString(8, dados.empresaId());
            statement.setString(9, dados.departamentoId());
            statement.setString(10, dados.ferramentaId());
            statement.setString(11, dados.modeloId());
            statement.setString(12, dados.aplicacao());
            statement.setInt(13, dados.quantidadeRequisicoes());
            statement.setLong(14, dados.tokensEntrada());
            statement.setLong(15, dados.tokensSaida());
            statement.setObject(16, dados.latenciaMs());
            statement.setString(17, dados.status());
            statement.setString(18, dados.projetoId());
            statement.setString(19, dados.centroCusto());
        });
    }

    @Override
    public Optional<Lote> buscar(String empresaId, String loteId) {
        return jdbc.query("""
                SELECT * FROM import_batches WHERE company_id = ? AND batch_id = ?
                """, LoteImportacaoJdbcRepository::mapearLote, empresaId, loteId).stream().findFirst();
    }

    @Override
    public List<Linha> buscarLinhas(String empresaId, String loteId, int pagina, int tamanho) {
        return jdbc.query("""
                SELECT linha.* FROM import_batch_rows linha
                JOIN import_batches lote ON lote.batch_id = linha.batch_id
                WHERE lote.company_id = ? AND lote.batch_id = ?
                ORDER BY linha.row_number
                LIMIT ? OFFSET ?
                """, LoteImportacaoJdbcRepository::mapearLinha, empresaId, loteId, tamanho, pagina * tamanho);
    }

    @Override
    public List<RegistrarConsumoIaCommand> buscarLinhasValidas(String empresaId, String loteId) {
        return buscarLinhas(empresaId, loteId, 0, Integer.MAX_VALUE).stream()
                .filter(Linha::valida)
                .map(Linha::dados)
                .toList();
    }

    @Override
    public PaginaLotes buscarHistorico(String empresaId, int pagina, int tamanho) {
        var total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM import_batches WHERE company_id = ?", Long.class, empresaId
        );
        var itens = jdbc.query("""
                SELECT * FROM import_batches WHERE company_id = ?
                ORDER BY created_at DESC, batch_id
                LIMIT ? OFFSET ?
                """, LoteImportacaoJdbcRepository::mapearLote, empresaId, tamanho, pagina * tamanho);
        return new PaginaLotes(itens, pagina, tamanho, total, totalPaginas(total, tamanho));
    }

    @Override
    public List<String> validarReferencias(RegistrarConsumoIaCommand comando) {
        var erros = new ArrayList<String>();
        if (!existe("SELECT COUNT(*) FROM employees WHERE company_id = ? AND employee_id = ?",
                comando.empresaId(), comando.colaboradorId())) {
            erros.add("employee_id não existe no tenant.");
        }
        if (!existe("SELECT COUNT(*) FROM departments WHERE company_id = ? AND department_id = ?",
                comando.empresaId(), comando.departamentoId())) {
            erros.add("department_id não existe no tenant.");
        }
        if (!existe("""
                SELECT COUNT(*) FROM ai_models modelo
                WHERE modelo.ai_tool_id = ? AND modelo.model_id = ?
                """, comando.ferramentaId(), comando.modeloId())) {
            erros.add("ai_tool_id/model_id não formam uma referência válida.");
        }
        if (comando.projetoId() != null && !existe(
                "SELECT COUNT(*) FROM projects WHERE company_id = ? AND project_id = ?",
                comando.empresaId(), comando.projetoId())) {
            erros.add("project_id não existe no tenant.");
        }
        if (existe("SELECT COUNT(*) FROM ai_usage_logs WHERE usage_id = ?", comando.id())) {
            erros.add("usage_id já foi importado.");
        }
        return List.copyOf(erros);
    }

    @Override
    public boolean transicionar(
            String empresaId,
            String loteId,
            StatusLote origem,
            StatusLote destino,
            Instant instante
    ) {
        var colunaData = destino == StatusLote.CONFIRMADO ? "confirmed_at" : "cancelled_at";
        var alterados = jdbc.update("UPDATE import_batches SET status = ?, " + colunaData
                        + " = ? WHERE company_id = ? AND batch_id = ? AND status = ?",
                destino.name(), Timestamp.from(instante), empresaId, loteId, origem.name());
        return alterados == 1;
    }

    private boolean existe(String sql, Object... argumentos) {
        return jdbc.queryForObject(sql, Integer.class, argumentos) > 0;
    }

    private static Lote mapearLote(java.sql.ResultSet resultado, int linha) throws java.sql.SQLException {
        return new Lote(
                resultado.getString("batch_id"),
                resultado.getString("company_id"),
                resultado.getString("source_file_name"),
                resultado.getString("source_sha256"),
                StatusLote.valueOf(resultado.getString("status")),
                resultado.getInt("total_rows"),
                resultado.getInt("valid_rows"),
                resultado.getInt("invalid_rows"),
                resultado.getTimestamp("created_at").toInstant(),
                instante(resultado.getTimestamp("confirmed_at")),
                instante(resultado.getTimestamp("cancelled_at"))
        );
    }

    private static Linha mapearLinha(java.sql.ResultSet resultado, int linha) throws java.sql.SQLException {
        var valida = resultado.getBoolean("valid");
        RegistrarConsumoIaCommand dados = null;
        if (valida) {
            dados = new RegistrarConsumoIaCommand(
                    resultado.getString("usage_id"),
                    resultado.getObject("occurred_at", java.time.LocalDateTime.class),
                    resultado.getString("employee_id"),
                    resultado.getString("company_id"),
                    resultado.getString("department_id"),
                    resultado.getString("ai_tool_id"),
                    resultado.getString("model_id"),
                    resultado.getString("application"),
                    resultado.getInt("request_count"),
                    resultado.getLong("input_tokens"),
                    resultado.getLong("output_tokens"),
                    resultado.getBigDecimal("latency_ms"),
                    resultado.getString("request_status"),
                    resultado.getString("project_id"),
                    resultado.getString("cost_center")
            );
        }
        return new Linha(resultado.getInt("row_number"), valida, resultado.getString("error_message"), dados);
    }

    private static Instant instante(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }

    private static int totalPaginas(long total, int tamanho) {
        return (int) ((total + tamanho - 1) / tamanho);
    }
}
