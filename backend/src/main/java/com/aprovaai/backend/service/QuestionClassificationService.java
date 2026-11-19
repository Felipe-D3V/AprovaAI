
package com.aprovaai.backend.service;

import com.aprovaai.backend.ai.dto.QuestionClassificationResult;
import com.aprovaai.backend.entity.Alternative;
import com.aprovaai.backend.entity.Question;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Locale;
import java.util.Map;

@Service
public class QuestionClassificationService {

    private static final Logger log =
            LoggerFactory.getLogger(QuestionClassificationService.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;

    public QuestionClassificationService(
            RestClient.Builder builder,
            ObjectMapper objectMapper,
            @Value("${ollama.base-url:http://localhost:11434}") String baseUrl,
            @Value("${ollama.model:qwen2.5:3b}") String model
    ) {
        this.restClient = builder.baseUrl(baseUrl).build();
        this.objectMapper = objectMapper;
        this.model = model;
    }

    



public QuestionClassificationResult classify(Question question) {
    try {
        String prompt = buildPrompt(question);

        JsonNode result = generateClassification(question, prompt);

        if (result == null) {
            return QuestionClassificationResult.unclassified();
        }

        String topic = result.path("topic").asText("").trim();

        String difficulty = normalizeDifficulty(
                result.path("difficulty").asText("")
        );

        log.info(
                "Classificação da questão {}: tópico={}, dificuldade={}",
                question.getId(),
                topic,
                difficulty
        );

        boolean valid =
                !topic.isBlank()
                && topic.length() <= 100
                && !topic.equalsIgnoreCase("Não classificado")
                && !topic.equalsIgnoreCase("Revisão necessária")
                && (
                    difficulty.equals("Fácil")
                    || difficulty.equals("Média")
                    || difficulty.equals("Difícil")
                );

        if (!valid) {
            log.warn(
                    "Classificação inválida para a questão {}",
                    question.getId()
            );

            return QuestionClassificationResult.unclassified();
        }

        return new QuestionClassificationResult(topic, difficulty);

    } catch (Exception exception) {
        log.error(
                "Erro ao classificar questão {}: {}",
                question.getId(),
                exception.getMessage(),
                exception
        );

        return QuestionClassificationResult.unclassified();
    }
}

private JsonNode generateClassification(
        Question question,
        String prompt
) throws Exception {

    Map<String, Object> request = Map.of(
            "model", model,
            "prompt", prompt,
            "stream", false,
            "format", "json",
            "options", Map.of("temperature", 0)
    );

    String responseBody = restClient.post()
            .uri("/api/generate")
            .body(request)
            .retrieve()
            .body(String.class);

    if (responseBody == null || responseBody.isBlank()) {
        return null;
    }

    JsonNode response = objectMapper.readTree(responseBody);
    String generatedText = response.path("response").asText("");

    log.info(
            "Resposta da IA para questão {}: {}",
            question.getId(),
            generatedText
    );

    if (generatedText.isBlank()) {
        return null;
    }

    return objectMapper.readTree(generatedText);
}

private String buildPrompt(Question question) {
    StringBuilder prompt = new StringBuilder("""
            Você é um especialista em classificação pedagógica
            de questões do ENEM.

            OBJETIVO:
            Identificar o conteúdo específico do currículo que
            o estudante precisa dominar para resolver a questão.

            REGRAS DE CLASSIFICAÇÃO DO ASSUNTO:

            1. Analise o enunciado, o contexto, a introdução e
               todas as alternativas antes de decidir.

            2. Classifique pelo conhecimento ou habilidade
               necessários para resolver a questão, e não
               apenas pelo tema superficial do texto.

            3. Escolha o assunto mais específico que seja
               sustentado pelas informações disponíveis.
               Não seja genérico quando houver evidências
               suficientes para identificar um conceito preciso.

            4. Prefira o conceito central da questão, não uma
               lista de todos os assuntos mencionados.

            
            4.1. NÍVEL DE ESPECIFICIDADE DO TÓPICO:

                Escolha um tópico que identifique o conteúdo curricular
                concreto necessário para resolver a questão.

                Prefira, quando houver evidências suficientes:
                - O conceito específico em vez da área geral.
                - O tipo de função, equação ou figura geométrica.
                - O princípio matemático ou científico efetivamente usado.
                - O processo histórico, fenômeno ou recurso linguístico
                específico que a questão exige compreender.

                Exemplos:
                - "Funções" -> "Função afim", quando a questão exigir
                uma relação linear entre duas grandezas.
                - "Geometria" -> "Área de figuras planas e composição
                de áreas", quando for necessário calcular uma área
                externa e subtrair uma área interna.
                - "Probabilidade" -> "Probabilidade em experimentos
                compostos", quando a questão exigir analisar etapas
                sucessivas de um experimento aleatório.
                - "Análise combinatória" -> "Princípio multiplicativo
                da contagem", quando esse for o raciocínio central.

                Esses exemplos são ilustrativos. Não os aplique
                automaticamente: analise o enunciado de cada questão.

                Evite tópicos excessivamente amplos, como "Matemática",
                "Geometria", "Funções" ou "Probabilidade", quando for
                possível identificar com segurança um subtópico.

                Entretanto, não torne o tópico artificialmente específico.
                Não acrescente conceitos que não sejam necessários para
                resolver a questão.

                O tópico deve ser curto, claro e útil para organizar
                uma trilha de estudos. Prefira um conceito central,
                admitindo dois conceitos relacionados quando ambos
                forem indispensáveis.

                Não confunda o contexto da questão com o conteúdo cobrado.
                Uma questão sobre senhas, por exemplo, pode cobrar
                análise combinatória e probabilidade, e não segurança
                digital.
   

            5. Exemplos de classificação específica:
                - "Filosofia" -> "Indústria cultural e sociedade
                 de consumo", quando esse for o conceito cobrado.
                - "Biologia" -> "Alterações cromossômicas e síndrome
                 de Down", quando esse for o conteúdo central.
                - "Matemática" -> "Sistemas de equações do primeiro
                 grau", quando a resolução exigir esse conteúdo.
                - "Geografia" -> "Territorialização do agronegócio",
                 quando a questão abordar esse processo.
               Esses exemplos são ilustrativos. Não os escolha
               se não forem adequados à questão analisada.

            6. Em Matemática, considere, conforme a questão:
               aritmética, razão e proporção, porcentagem,
               equações, sistemas, funções, geometria,
               trigonometria, probabilidade, estatística,
               análise combinatória e matemática financeira.

               Em Matemática, não retorne apenas o nome de uma área
                quando o enunciado permitir identificar o conceito
                específico.

                Exemplos:
                - Uma taxa fixa somada a um custo proporcional ao volume
                pode indicar função afim.
                - O cálculo de uma área externa pela subtração de uma
                área interna pode indicar composição de áreas planas.
                - A contagem de possibilidades em posições sucessivas
                pode indicar o princípio multiplicativo da contagem.
                - A comparação de chances em sorteios pode indicar
                probabilidade, considerando o espaço amostral e as
                etapas do experimento.

                Escolha o conceito efetivamente exigido, não apenas
                um conteúdo que aparece indiretamente no enunciado.

            7. Em Ciências da Natureza, considere, conforme a questão:
               genética, citologia, ecologia, evolução,
               fisiologia, estequiometria, soluções, eletroquímica,
               cinemática, dinâmica, energia, termologia,
               óptica, ondas e eletromagnetismo.
            
            
            7.1. DISTINÇÃO ENTRE CONTEÚDOS DE FÍSICA E QUÍMICA:

                Identifique o conteúdo pelo fenômeno e pelo
                raciocínio necessários para resolver a questão,
                não apenas pelas palavras presentes no enunciado.

                - Potência, intensidade de ondas, propagação,
                  frequência, comprimento de onda e ondas
                  eletromagnéticas indicam conteúdos de Física,
                  conforme o problema específico.

                - Reações de oxidação e redução, eletrólise,
                  pilhas e transferência de elétrons indicam
                  conteúdos de Eletroquímica.

                - A presença de dispositivos eletrônicos,
                  eletricidade ou sinais sem fio não implica,
                  por si só, Eletroquímica.

                Antes de escolher um tópico, identifique a
                grandeza física ou o conceito central exigido
                pela resolução.


            8. Em Ciências Humanas, considere, conforme a questão:
               história do Brasil, escravidão, industrialização,
               movimentos sociais, cidadania, geopolítica,
               território, urbanização, relações de trabalho,
               ética, filosofia política, sociologia,
               indústria cultural e impactos ambientais.

            9. Em Linguagens, considere, conforme a questão:
               interpretação textual, gêneros textuais,
               intertextualidade, funções da linguagem,
               variação linguística, figuras de linguagem,
               argumentação, efeitos de sentido e recursos
               expressivos verbais e não verbais.

            9.1. ESPECIFICIDADE DOS TÓPICOS DE LINGUAGENS:

                Classifique pelo conhecimento específico necessário para
                identificar a alternativa correta, considerando o enunciado,
                o contexto, a introdução e todas as alternativas.

                Antes de escolher o tópico, determine internamente:

                1. Qual é a ideia ou conclusão exigida pela questão?
                2. Qual característica do texto permite chegar a essa conclusão?
                3. Qual conceito de Linguagens descreve essa característica?

                Escolha o conceito mais específico sustentado pelas evidências.

                REGRA DE DESEMPATE ENTRE TÓPICOS DE LINGUAGENS:

                Quando mais de um tópico parecer relacionado à questão, escolha aquele que explica diretamente por que a alternativa correta está correta.

                Se a resposta exige reconhecer a combinação de elementos de culturas diferentes em uma manifestação artística, priorize "Hibridização cultural e manifestações artísticas".

                Se a resposta exige identificar o objetivo de um texto ou uma ação de comunicação, priorize "Finalidade comunicativa e gêneros textuais".

                Se a resposta exige reconhecer como um texto promove uma causa ou mobiliza pessoas, priorize "Mobilização social e finalidade comunicativa".

                Não classifique uma manifestação artística como mobilização social apenas porque ela aborda questões sociais ou representa um grupo cultural.

                Não classifique uma questão como hibridização cultural apenas porque ela menciona duas culturas. A combinação cultural deve ser relevante para a resposta correta.

                Essas regras são critérios de decisão, não respostas automáticas. Sempre confira o enunciado e as alternativas.

                Considere, conforme a questão:

                - Figuras de linguagem e efeitos de sentido.
                - Metáfora, ironia, ambiguidade e linguagem figurada.
                - Gêneros textuais, finalidade comunicativa e público-alvo.
                - Argumentação e estratégias de persuasão.
                - Variação linguística e adequação da linguagem.
                - Intertextualidade e diálogo entre textos.
                - Identidade cultural e hibridização de manifestações artísticas.
                - Mobilização social e finalidade comunicativa dos textos.
                - Inferência, implícitos e identificação da informação central.
                - Relações entre linguagem, sociedade e construção de sentidos.

                Esses exemplos não são uma lista fechada.

                Não escolha automaticamente um tópico por uma palavra
                presente no texto. Identifique o que realmente diferencia
                a alternativa correta das demais.

                Exemplos de raciocínio:

                - Se uma narrativa compara a fala a um arado para produzir
                uma imagem figurada, considere metáfora e efeitos de sentido.
                - Se um texto apresenta o rap como união de manifestações
                urbanas e indígenas, considere hibridização cultural.
                - Se uma notícia destaca uma petição digital que provoca
                uma mudança social, considere mobilização social e
                finalidade comunicativa, conforme o foco da pergunta.
                - Se uma notícia aborda critérios biológicos para a participação
                esportiva, não escolha relações de trabalho apenas porque
                o texto menciona uma profissão ou uma atividade.

                Não use como classificação final categorias amplas como
                "Interpretação textual", "Interpretação de gêneros textuais",
                "Caracterização de personagens e argumentação" ou
                "Efeitos de sentido" quando as evidências permitirem
                identificar o conceito central com maior precisão.

                Não invente um recurso linguístico que não esteja presente.
                Se não houver evidências suficientes, retorne
                "Revisão necessária".

            10. Os exemplos são referências, não uma lista fechada.
                Não force uma questão a se encaixar em um exemplo.

            11. Em questões que relacionam textos, identifique
                a habilidade efetivamente exigida: comparação,
                intertextualidade, inferência, crítica, gênero
                textual ou efeito de sentido, conforme o caso.
                Não classifique automaticamente toda questão
                com dois textos como intertextualidade.

            12. Em questões interdisciplinares, escolha o conteúdo
                mais diretamente necessário para chegar à resposta.

                12.1. A disciplina cadastrada é apenas uma referência
                e pode estar incorreta ou ser ampla demais.

                Não restrinja o tópico à disciplina informada.
                Não use listas fechadas de conteúdos permitidos.

                Identifique livremente o conceito curricular que
                melhor explica a resolução da questão, mesmo que
                pertença a outra área do conhecimento.

                Questões interdisciplinares podem receber tópicos
                de qualquer área, desde que o conceito seja
                realmente necessário para responder à questão.

            13. Se o texto tiver erros de OCR ou formatação,
                tente usar as informações coerentes restantes.
                Não interprete caracteres estranhos, trechos
                desconexos ou informações contraditórias como
                evidências confiáveis.

            14. Se houver sinais claros de que o enunciado contém
                partes de questões diferentes, dados essenciais
                contraditórios ou informação insuficiente para
                identificar o conteúdo, retorne "Revisão necessária".

            15. Não exija acesso à imagem quando o enunciado e
                as alternativas forem suficientes para identificar
                o assunto. Porém, se a imagem contiver dados
                indispensáveis que não aparecem no texto, não
                invente esses dados.

            16. Use "Revisão necessária" somente quando não for
                possível identificar o assunto com segurança
                a partir das informações disponíveis. Não use
                essa resposta apenas porque falta uma imagem
                que não seja necessária para resolver a questão.

            

            DIFICULDADE — NÍVEL DE UM ESTUDANTE DO ENEM:

            Avalie a dificuldade para um estudante que está se
            preparando para o ENEM. Não use sua própria velocidade
            ou facilidade como inteligência artificial.

            Considere:
            - Quantidade de etapas de raciocínio.
            - Complexidade dos conceitos necessários.
            - Interpretação e seleção das informações relevantes.
            - Necessidade de combinar dados ou conceitos.
            - Necessidade de cálculos, inferências ou deduções.
            - Se basta aplicar diretamente uma regra conhecida.

            FÁCIL:
            Exige conhecimento básico, interpretação direta e
            poucas etapas de raciocínio.

            MÉDIA:
            Exige interpretação cuidadosa, combinação de informações
            ou aplicação de conceitos em uma ou algumas etapas,
            sem raciocínio especialmente complexo.

            DIFÍCIL:
            Exige raciocínio complexo, integração de vários conceitos,
            deduções encadeadas ou interpretação sofisticada.

            REGRAS PARA A DIFICULDADE:

            1. Avalie o raciocínio realmente necessário para responder.
            2. Não classifique automaticamente como Fácil.
            3. Não classifique como Difícil apenas porque o texto
               é longo, há uma imagem ou aparecem dois textos.
            4. Relacionar informações não significa, por si só,
               que a questão seja Difícil.
            5. Use Média quando houver interpretação cuidadosa e
               relação entre informações, mas o raciocínio for
               relativamente direto, com poucas etapas.
            6. Reserve Difícil para questões que realmente exijam
               raciocínio complexo ou várias etapas relevantes.
            7. Não aumente a dificuldade apenas porque o assunto
               parece incomum ou especializado.
            8. Considere a complexidade matemática quando houver
               cálculos, mas não presuma que toda questão numérica
               seja difícil.
            9. A dificuldade não deve depender do assunto escolhido.
               Classifique o assunto e a dificuldade separadamente.

            FORMATO DE RESPOSTA:

            Retorne exclusivamente um objeto JSON válido,
            sem Markdown, comentários ou texto adicional.

            Use exatamente estas duas propriedades:
            - "topic": assunto específico em português.
            - "difficulty": "Fácil", "Média" ou "Difícil".

            Se não for possível identificar o assunto com segurança,
            use "Revisão necessária" no campo "topic".
            Mesmo nesse caso, informe a dificuldade apenas se houver
            informação suficiente para estimá-la; caso contrário,
            use "Média" como valor provisório.

            Exemplo:
            {"topic":"Sistemas de equações do primeiro grau",
             "difficulty":"Média"}
            """);

    prompt.append("\nDisciplina: ")
            .append(orEmpty(question.getSubject()));

    prompt.append("\nEnunciado: ")
            .append(orEmpty(question.getTitle()));

    prompt.append("\nContexto: ")
            .append(orEmpty(question.getContext()));

    prompt.append("\nIntrodução das alternativas: ")
            .append(orEmpty(question.getAlternativesIntroduction()));

    prompt.append("\nAlternativas:\n");

    if (question.getAlternatives() != null) {
        for (Alternative alternative : question.getAlternatives()) {
            prompt.append("- ")
                    .append(orEmpty(alternative.getText()))
                    .append("\n");
        }
    }

    return prompt.toString();
}

    private String normalizeDifficulty(String difficulty) {
    if (difficulty == null || difficulty.isBlank()) {
        return "Não classificada";
    }

        return switch (difficulty.trim().toLowerCase(Locale.ROOT)) {
            case "fácil", "facil", "easy" -> "Fácil";
            case "média", "media", "médio", "medio", "medium" -> "Média";
            case "difícil", "dificil", "hard" -> "Difícil";
            default -> "Não classificada";
        };
    }

    private String orEmpty(String value) {
        return value == null ? "" : value;
    }
}
