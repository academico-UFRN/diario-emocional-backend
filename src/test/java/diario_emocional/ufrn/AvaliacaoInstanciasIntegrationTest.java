package diario_emocional.ufrn;

import diario_emocional.ufrn.framework.entity.Usuario;
import diario_emocional.ufrn.framework.repository.AvaliacaoRepository;
import diario_emocional.ufrn.framework.repository.RelatoDiaRepository;
import diario_emocional.ufrn.framework.repository.RelatoHigieneSonoRepository;
import diario_emocional.ufrn.framework.repository.StreakPeriodRepository;
import diario_emocional.ufrn.framework.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AvaliacaoRepository avaliacaoRepository;

    @Autowired
    private RelatoDiaRepository relatoDiaRepository;

    @Autowired
    private RelatoHigieneSonoRepository relatoHigieneSonoRepository;

    @Autowired
    private StreakPeriodRepository streakPeriodRepository;

    private MockMvc mockMvc;
    private Long usuarioId;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        avaliacaoRepository.deleteAll();
        relatoDiaRepository.deleteAll();
        relatoHigieneSonoRepository.deleteAll();
        streakPeriodRepository.deleteAll();
        usuarioRepository.deleteAll();
        Usuario usuario = usuarioRepository.save(new Usuario("usuario_teste_" + System.nanoTime(), "senha123"));
        this.usuarioId = usuario.getId();
    }

    private Long extractId(MvcResult result) throws Exception {
        String content = result.getResponse().getContentAsString();
        return objectMapper.readTree(content).get("id").asLong();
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

        MvcResult createResult = mockMvc.perform(post("/avaliar-sentimentos/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.dataRegistro").value(hoje))
                .andExpect(jsonPath("$.avaliacaoDia").value(3))
                .andExpect(jsonPath("$.sentimentos[0].sentimento").value("ANSIOSO"))
                .andExpect(jsonPath("$.gatilhos[0]").value("PROVAS_FACULDADE"))
                .andReturn();

        Long avaliacaoId = extractId(createResult);

        mockMvc.perform(get("/avaliar-sentimentos/{usuarioId}", usuarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(avaliacaoId))
                .andExpect(jsonPath("$[0].dataRegistro").value(hoje));

        mockMvc.perform(get("/avaliar-sentimentos/{usuarioId}/{id}", usuarioId, avaliacaoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(avaliacaoId))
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

        mockMvc.perform(put("/avaliar-sentimentos/{usuarioId}/{id}", usuarioId, avaliacaoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(avaliacaoId))
                .andExpect(jsonPath("$.avaliacaoDia").value(4))
                .andExpect(jsonPath("$.gatilhos[0]").value("ENTREGA_CONCLUIDA"));

        mockMvc.perform(delete("/avaliar-sentimentos/{usuarioId}/{id}", usuarioId, avaliacaoId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/avaliar-sentimentos/{usuarioId}/{id}", usuarioId, avaliacaoId))
                .andExpect(status().isNotFound());
    }

    @Test
    void devePermitirMultiplasAvaliacoesNoMesmoDiaPorId() throws Exception {
        String createPayload1 = """
                {
                  "avaliacaoDia": 2,
                  "sentimentos": [
                    {"sentimento": "CANSADO", "intensidade": 4}
                  ],
                  "gatilhos": ["MANHA_CORRIDA"],
                  "textoLivre": "Registro da manhã."
                }
                """;
        String createPayload2 = """
                {
                  "avaliacaoDia": 5,
                  "sentimentos": [
                    {"sentimento": "FELIZ", "intensidade": 5}
                  ],
                  "gatilhos": ["DESCANSO"],
                  "textoLivre": "Registro da noite."
                }
                """;

        Long id1 = extractId(mockMvc.perform(post("/avaliar-sentimentos/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload1))
                .andExpect(status().isCreated())
                .andReturn());

        Long id2 = extractId(mockMvc.perform(post("/avaliar-sentimentos/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload2))
                .andExpect(status().isCreated())
                .andReturn());

        assertNotEquals(id1, id2);

        mockMvc.perform(get("/avaliar-sentimentos/{usuarioId}", usuarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(delete("/avaliar-sentimentos/{usuarioId}/{id}", usuarioId, id1))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/avaliar-sentimentos/{usuarioId}/{id}", usuarioId, id1))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/avaliar-sentimentos/{usuarioId}/{id}", usuarioId, id2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avaliacaoDia").value(5));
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

        MvcResult createResult = mockMvc.perform(post("/avaliacoes/profissional-saude/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.dataRegistro").value(hoje))
                .andExpect(jsonPath("$.usuarioId").value(usuarioId))
                .andExpect(jsonPath("$.avaliacaoDia").value(3))
                .andExpect(jsonPath("$.tempoPlantaoHoras").value(12))
                .andExpect(jsonPath("$.pacientesAtendidos").value(28))
                .andExpect(jsonPath("$.nivelEstresse").value(4))
                .andExpect(jsonPath("$.nivelSatisfacaoTrabalho").value(4))
                .andReturn();

        Long avaliacaoId = extractId(createResult);

        mockMvc.perform(get("/avaliacoes/profissional-saude/{usuarioId}", usuarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(avaliacaoId))
                .andExpect(jsonPath("$[0].tempoPlantaoHoras").value(12));

        mockMvc.perform(get("/avaliacoes/profissional-saude/{usuarioId}/{id}", usuarioId, avaliacaoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(avaliacaoId))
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

        mockMvc.perform(put("/avaliacoes/profissional-saude/{usuarioId}/{id}", usuarioId, avaliacaoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(avaliacaoId))
                .andExpect(jsonPath("$.avaliacaoDia").value(4))
                .andExpect(jsonPath("$.tempoPlantaoHoras").value(14))
                .andExpect(jsonPath("$.pacientesAtendidos").value(32))
                .andExpect(jsonPath("$.nivelEstresse").value(5))
                .andExpect(jsonPath("$.nivelSatisfacaoTrabalho").value(3));

        mockMvc.perform(delete("/avaliacoes/profissional-saude/{usuarioId}/{id}", usuarioId, avaliacaoId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/avaliacoes/profissional-saude/{usuarioId}/{id}", usuarioId, avaliacaoId))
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

        MvcResult createResult = mockMvc.perform(post("/avaliacoes/musculacao/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.dataRegistro").value(hoje))
                .andExpect(jsonPath("$.usuarioId").value(usuarioId))
                .andExpect(jsonPath("$.avaliacaoDia").value(5))
                .andExpect(jsonPath("$.tempoTreinoMinutos").value(75))
                .andExpect(jsonPath("$.intensidadeTreino").value("ALTA"))
                .andExpect(jsonPath("$.motivadores", contains("PROGRESSAO_DE_CARGA", "ENERGIA_POS_TRABALHO")))
                .andExpect(jsonPath("$.disposicaoPosTreino").value(5))
                .andExpect(jsonPath("$.qualidadeAlimentacao").value(4))
                .andReturn();

        Long avaliacaoId = extractId(createResult);

        mockMvc.perform(get("/avaliacoes/musculacao/{usuarioId}", usuarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(avaliacaoId))
                .andExpect(jsonPath("$[0].intensidadeTreino").value("ALTA"));

        mockMvc.perform(get("/avaliacoes/musculacao/{usuarioId}/{id}", usuarioId, avaliacaoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(avaliacaoId))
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

        mockMvc.perform(put("/avaliacoes/musculacao/{usuarioId}/{id}", usuarioId, avaliacaoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(avaliacaoId))
                .andExpect(jsonPath("$.avaliacaoDia").value(4))
                .andExpect(jsonPath("$.tempoTreinoMinutos").value(90))
                .andExpect(jsonPath("$.intensidadeTreino").value("MUITO_ALTA"))
                .andExpect(jsonPath("$.motivadores", contains("TREINO_COM_PARCEIRO")))
                .andExpect(jsonPath("$.disposicaoPosTreino").value(4))
                .andExpect(jsonPath("$.qualidadeAlimentacao").value(5));

        mockMvc.perform(delete("/avaliacoes/musculacao/{usuarioId}/{id}", usuarioId, avaliacaoId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/avaliacoes/musculacao/{usuarioId}/{id}", usuarioId, avaliacaoId))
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

    @Test
    void devePermitirMultiplosRelatosDoDiaNoMesmoDiaEOperarPorId() throws Exception {
        String hoje = LocalDate.now().toString();
        String relato1 = """
                {
                  "dataRegistro": "%s",
                  "titulo": "Manhã",
                  "conteudoHtml": "<p>Primeiro relato do dia</p>",
                  "favorito": false
                }
                """.formatted(hoje);
        String relato2 = """
                {
                  "dataRegistro": "%s",
                  "titulo": "Noite",
                  "conteudoHtml": "<p>Segundo relato do dia</p>",
                  "favorito": true
                }
                """.formatted(hoje);

        Long id1 = extractId(mockMvc.perform(post("/relato/criar/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(relato1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.dataRegistro").value(hoje))
                .andReturn());

        Long id2 = extractId(mockMvc.perform(post("/relato/criar/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(relato2))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.dataRegistro").value(hoje))
                .andReturn());

        assertNotEquals(id1, id2);

        mockMvc.perform(get("/relato/buscarVarios/{usuarioId}", usuarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/relato/buscarEspecifico/{usuarioId}/{relatoId}", usuarioId, id1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id1))
                .andExpect(jsonPath("$.titulo").value("Manhã"));

        String editarPayload = """
                {
                  "titulo": "Manhã Editada",
                  "conteudoHtml": "<p>Editado</p>",
                  "favorito": true
                }
                """;

        mockMvc.perform(put("/relato/editar/{usuarioId}/{relatoId}", usuarioId, id1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(editarPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id1))
                .andExpect(jsonPath("$.titulo").value("Manhã Editada"));

        mockMvc.perform(delete("/relato/deletar/{usuarioId}/{relatoId}", usuarioId, id1))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/relato/buscarEspecifico/{usuarioId}/{relatoId}", usuarioId, id1))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/relato/buscarEspecifico/{usuarioId}/{relatoId}", usuarioId, id2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Noite"));
    }

    @Test
    void devePermitirMultiplosRelatosDeHigieneSonoNoMesmoDia() throws Exception {
        String hoje = LocalDate.now().toString();
        String sono1 = """
                {
                  "dataRegistro": "%s",
                  "horaDormir": "23:00:00",
                  "horaAcordar": "07:00:00",
                  "qualidadeSono": "BOA",
                  "usouCelular": false,
                  "tevePesadelos": false,
                  "comentarioSonhos": "Dormi bem",
                  "nivelDisposicao": "ALTA"
                }
                """.formatted(hoje);
        String sono2 = """
                {
                  "dataRegistro": "%s",
                  "horaDormir": "14:00:00",
                  "horaAcordar": "15:00:00",
                  "qualidadeSono": "REGULAR",
                  "usouCelular": true,
                  "tevePesadelos": false,
                  "comentarioSonhos": "Cochilo da tarde",
                  "nivelDisposicao": "MEDIA"
                }
                """.formatted(hoje);

        Long id1 = extractId(mockMvc.perform(post("/api/higiene-sono/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sono1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn());

        Long id2 = extractId(mockMvc.perform(post("/api/higiene-sono/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sono2))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn());

        assertNotEquals(id1, id2);

        mockMvc.perform(get("/api/higiene-sono/{usuarioId}", usuarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(put("/api/higiene-sono/{usuarioId}/{id}", usuarioId, id2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sono1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id2))
                .andExpect(jsonPath("$.comentarioSonhos").value("Dormi bem"));
    }
}
