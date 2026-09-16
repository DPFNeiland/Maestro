package espm.qsoftaigovernance.organizacao.application;

import java.util.List;

public interface AdministrarDepartamentosUseCase {

    Pagina listar(Filtro filtro);

    Catalogos catalogos();

    DepartamentoResumo cadastrar(SalvarDepartamento comando);

    DepartamentoResumo atualizar(String empresaId, String departamentoId, SalvarDepartamento comando);

    void alterarStatus(String empresaId, String departamentoId, boolean ativo);

    Detalhe consultar(String empresaId, String departamentoId);

    record Filtro(
            String nome, List<String> empresas, List<String> gerentes, Boolean ativo,
            int pagina, int tamanho, String ordenarPor, boolean crescente
    ) {
    }

    record SalvarDepartamento(
            String id, String empresaId, String nome, String gerenteId, boolean ativo
    ) {
    }

    record DepartamentoResumo(
            String id, String empresaId, String empresaNome, String nome,
            String gerenteId, String gerenteNome, String gerenteEmail,
            long colaboradoresAtivos, boolean ativo
    ) {
    }

    record MembroResumo(String id, String nome, String email, String cargo, String senioridade, boolean ativo) {
    }

    record Detalhe(DepartamentoResumo departamento, List<MembroResumo> membros) {
    }

    record Opcao(String id, String nome, String empresaId, String departamentoId) {
    }

    record Catalogos(List<Opcao> empresas, List<Opcao> gerentes) {
    }

    record Pagina(List<DepartamentoResumo> itens, long total, int pagina, int tamanho, int totalPaginas) {
    }
}
