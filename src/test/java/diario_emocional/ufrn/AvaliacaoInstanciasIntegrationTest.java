package diario_emocional.ufrn;

import diario_emocional.ufrn.framework.entity.Usuario;
import diario_emocional.ufrn.framework.repository.AvaliacaoRepository;
import diario_emocional.ufrn.framework.repository.StreakPeriodRepository;
import diario_emocional.ufrn.framework.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:avaliacao_test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driverClassName=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "gemini.api-key=test-key",
        "spring.ai.google.genai.api-key=test-key"
})
class AvaliacaoInstanciasIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AvaliacaoRepository avaliacaoRepository;

    @Autowired
    private StreakPeriodRepository streakPeriodRepository;

    private MockMvc mockMvc;
    private Long usuarioId;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        avaliacaoRepository.deleteAll();
        streakPeriodRepository.deleteAll();
        usuarioRepository.deleteAll();
        Usuario usuario = usuarioRepository.save(new Usuario("usuario_teste_" + System.nanoTime(), "senha123"));
        this.usuarioId = usuario.getId();
    }

    @Test
    void deveExecutarCrudCompletoParaEstudanteViaControllerGenerico() throws Exception {
        String hoje = LocalDate.now().toString();
        String createPayload = """
                {
                  "avaliacaoDia": 3,
                  "sentimentos": [
                    {"sentimento": "ANSIOSO", "intensidade": 4}
                  ],
                  "gatilhos": ["PROVAS_FACULDADE"],
                  "textoLivre": "Semana intensa de provas."
                }
                """;

        mockMvc.perform(post("/avaliar-sentimentos/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dataRegistro").value(hoje))
                .andExpect(jsonPath("$.avaliacaoDia").value(3))
                .andExpect(jsonPath("$.sentimentos[0].sentimento").value("ANSIOSO"))
                .andExpect(jsonPath("$.gatilhos[0]").value("PROVAS_FACULDADE"));

        mockMvc.perform(get("/avaliar-sentimentos/{usuarioId}", usuarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].dataRegistro").value(hoje));

        mockMvc.perform(get("/avaliar-sentimentos/{usuarioId}/{dataRegistro}", usuarioId, hoje))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avaliacaoDia").value(3));

        String updatePayload = """
                {
                  "avaliacaoDia": 4,
                  "sentimentos": [
                    {"sentimento": "ALIVIADO", "intensidade": 4}
                  ],
                  "gatilhos": ["ENTREGA_CONCLUIDA"],
                  "textoLivre": "Terminei as entregas."
                }
                """;

        mockMvc.perform(put("/avaliar-sentimentos/{usuarioId}/{dataRegistro}", usuarioId, hoje)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avaliacaoDia").value(4))
                .andExpect(jsonPath("$.gatilhos[0]").value("ENTREGA_CONCLUIDA"));

        mockMvc.perform(delete("/avaliar-sentimentos/{usuarioId}/{dataRegistro}", usuarioId, hoje))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/avaliar-sentimentos/{usuarioId}/{dataRegistro}", usuarioId, hoje))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveExecutarCrudCompletoParaProfissionalSaude() throws Exception {
        String hoje = LocalDate.now().toString();
        String createPayload = """
                {
                  "avaliacaoDia": 3,
                  "tempoPlantaoHoras": 12,
                  "pacientesAtendidos": 28,
                  "nivelEstresse": 4,
                  "nivelSatisfacaoTrabalho": 4,
                  "textoLivre": "Plantão intenso na emergência."
                }
                """;

        mockMvc.perform(post("/avaliacoes/profissional-saude/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dataRegistro").value(hoje))
                .andExpect(jsonPath("$.usuarioId").value(usuarioId))
                .andExpect(jsonPath("$.avaliacaoDia").value(3))
                .andExpect(jsonPath("$.tempoPlantaoHoras").value(12))
                .andExpect(jsonPath("$.pacientesAtendidos").value(28))
                .andExpect(jsonPath("$.nivelEstresse").value(4))
                .andExpect(jsonPath("$.nivelSatisfacaoTrabalho").value(4));

        mockMvc.perform(get("/avaliacoes/profissional-saude/{usuarioId}", usuarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].tempoPlantaoHoras").value(12));

        mockMvc.perform(get("/avaliacoes/profissional-saude/{usuarioId}/{dataRegistro}", usuarioId, hoje))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pacientesAtendidos").value(28));

        String updatePayload = """
                {
                  "avaliacaoDia": 4,
                  "tempoPlantaoHoras": 14,
                  "pacientesAtendidos": 32,
                  "nivelEstresse": 5,
                  "nivelSatisfacaoTrabalho": 3,
                  "textoLivre": "Plantão estendido."
                }
                """;

        mockMvc.perform(put("/avaliacoes/profissional-saude/{usuarioId}/{dataRegistro}", usuarioId, hoje)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avaliacaoDia").value(4))
                .andExpect(jsonPath("$.tempoPlantaoHoras").value(14))
                .andExpect(jsonPath("$.pacientesAtendidos").value(32))
                .andExpect(jsonPath("$.nivelEstresse").value(5))
                .andExpect(jsonPath("$.nivelSatisfacaoTrabalho").value(3));

        mockMvc.perform(delete("/avaliacoes/profissional-saude/{usuarioId}/{dataRegistro}", usuarioId, hoje))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/avaliacoes/profissional-saude/{usuarioId}/{dataRegistro}", usuarioId, hoje))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveValidarRegrasDeProfissionalSaude() throws Exception {
        String plantaoInvalido = """
                {
                  "avaliacaoDia": 3,
                  "tempoPlantaoHoras": 25,
                  "pacientesAtendidos": 10,
                  "nivelEstresse": 3,
                  "nivelSatisfacaoTrabalho": 4,
                  "textoLivre": "Teste"
                }
                """;

        mockMvc.perform(post("/avaliacoes/profissional-saude/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(plantaoInvalido))
                .andExpect(status().isBadRequest());

        String estresseInvalido = """
                {
                  "avaliacaoDia": 3,
                  "tempoPlantaoHoras": 12,
                  "pacientesAtendidos": 10,
                  "nivelEstresse": 6,
                  "nivelSatisfacaoTrabalho": 4,
                  "textoLivre": "Teste"
                }
                """;

        mockMvc.perform(post("/avaliacoes/profissional-saude/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(estresseInvalido))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveExecutarCrudCompletoParaMusculacao() throws Exception {
        String hoje = LocalDate.now().toString();
        String createPayload = """
                {
                  "avaliacaoDia": 5,
                  "tempoTreinoMinutos": 75,
                  "intensidadeTreino": "ALTA",
                  "motivadores": ["PROGRESSAO_DE_CARGA", "ENERGIA_POS_TRABALHO"],
                  "disposicaoPosTreino": 5,
                  "qualidadeAlimentacao": 4,
                  "textoLivre": "Treino excelente."
                }
                """;

        mockMvc.perform(post("/avaliacoes/musculacao/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dataRegistro").value(hoje))
                .andExpect(jsonPath("$.usuarioId").value(usuarioId))
                .andExpect(jsonPath("$.avaliacaoDia").value(5))
                .andExpect(jsonPath("$.tempoTreinoMinutos").value(75))
                .andExpect(jsonPath("$.intensidadeTreino").value("ALTA"))
                .andExpect(jsonPath("$.motivadores", contains("PROGRESSAO_DE_CARGA", "ENERGIA_POS_TRABALHO")))
                .andExpect(jsonPath("$.disposicaoPosTreino").value(5))
                .andExpect(jsonPath("$.qualidadeAlimentacao").value(4));

        mockMvc.perform(get("/avaliacoes/musculacao/{usuarioId}", usuarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].intensidadeTreino").value("ALTA"));

        mockMvc.perform(get("/avaliacoes/musculacao/{usuarioId}/{dataRegistro}", usuarioId, hoje))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tempoTreinoMinutos").value(75));

        String updatePayload = """
                {
                  "avaliacaoDia": 4,
                  "tempoTreinoMinutos": 90,
                  "intensidadeTreino": "MUITO_ALTA",
                  "motivadores": ["TREINO_COM_PARCEIRO"],
                  "disposicaoPosTreino": 4,
                  "qualidadeAlimentacao": 5,
                  "textoLivre": "Treino com cardio extra."
                }
                """;

        mockMvc.perform(put("/avaliacoes/musculacao/{usuarioId}/{dataRegistro}", usuarioId, hoje)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avaliacaoDia").value(4))
                .andExpect(jsonPath("$.tempoTreinoMinutos").value(90))
                .andExpect(jsonPath("$.intensidadeTreino").value("MUITO_ALTA"))
                .andExpect(jsonPath("$.motivadores", contains("TREINO_COM_PARCEIRO")))
                .andExpect(jsonPath("$.disposicaoPosTreino").value(4))
                .andExpect(jsonPath("$.qualidadeAlimentacao").value(5));

        mockMvc.perform(delete("/avaliacoes/musculacao/{usuarioId}/{dataRegistro}", usuarioId, hoje))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/avaliacoes/musculacao/{usuarioId}/{dataRegistro}", usuarioId, hoje))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveValidarRegrasDeMusculacao() throws Exception {
        String disposicaoInvalida = """
                {
                  "avaliacaoDia": 4,
                  "tempoTreinoMinutos": 60,
                  "intensidadeTreino": "MODERADA",
                  "motivadores": ["SAUDE"],
                  "disposicaoPosTreino": 0,
                  "qualidadeAlimentacao": 4,
                  "textoLivre": "Teste"
                }
                """;

        mockMvc.perform(post("/avaliacoes/musculacao/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(disposicaoInvalida))
                .andExpect(status().isBadRequest());

        String alimentacaoInvalida = """
                {
                  "avaliacaoDia": 4,
                  "tempoTreinoMinutos": 60,
                  "intensidadeTreino": "MODERADA",
                  "motivadores": ["SAUDE"],
                  "disposicaoPosTreino": 4,
                  "qualidadeAlimentacao": 6,
                  "textoLivre": "Teste"
                }
                """;

        mockMvc.perform(post("/avaliacoes/musculacao/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(alimentacaoInvalida))
                .andExpect(status().isBadRequest());
    }
}
