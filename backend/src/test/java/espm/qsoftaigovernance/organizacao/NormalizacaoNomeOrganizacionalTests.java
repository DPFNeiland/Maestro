package espm.qsoftaigovernance.organizacao;

import espm.qsoftaigovernance.organizacao.domain.NormalizacaoNomeOrganizacional;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NormalizacaoNomeOrganizacionalTests {

    @Test
    void listaControladaDeEspacosPreservaOStripDoJavaAtual() {
        for (int codigo = 0; codigo <= Character.MAX_VALUE; codigo++) {
            var nome = (char) codigo + "Engenharia" + (char) codigo;
            assertThat(NormalizacaoNomeOrganizacional.removerEspacosDeBorda(nome))
                    .as("caractere Unicode U+%04X", codigo)
                    .isEqualTo(nome.strip());
        }
    }

    @Test
    void normalizaEspacoUnicodeECapitalizacaoSemRemoverEspacoInterno() {
        assertThat(NormalizacaoNomeOrganizacional.normalizar("\u2002ENGENHARIA\u2002"))
                .isEqualTo("engenharia");
        assertThat(NormalizacaoNomeOrganizacional.normalizar("Pessoa\u2002QA"))
                .isEqualTo("pessoa\u2002qa");
    }
}
