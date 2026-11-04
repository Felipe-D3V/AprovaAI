
package com.aprovaai.backend.service;

import com.aprovaai.backend.ai.dto.QuestionClassificationResult;
import com.aprovaai.backend.entity.Alternative;
import com.aprovaai.backend.entity.Question;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.text.Normalizer;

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
        String previousTopic = null;
        String rejectionReason = null;

        for (int attempt = 0; attempt < 2; attempt++) {
            String prompt = attempt == 0
                    ? buildPrompt(question)
                    : buildRetryPrompt(
                            question,
                            previousTopic,
                            rejectionReason
                    );

            JsonNode result = generateClassification(question, prompt);

            if (result == null) {
                return QuestionClassificationResult.unclassified();   
            }
            log.info(
    "Tentativa {} da questão {}: prompt de {} caracteres",
            attempt + 1,
            question.getId(),
            prompt.length()
            );

            String topic = result.path("topic").asText("").trim();
            String difficulty = normalizeDifficulty(
                    result.path("difficulty").asText("")
            );

            topic = correctKnownMisclassification(question, topic);

            boolean isLanguage = "linguagens".equals(
                    normalizeText(question.getSubject())
            );

            boolean genericTopic = isLanguage
                    && isGenericLanguageTopic(topic);

            if (topic.isBlank()
                    || topic.length() > 100
                    || topic.equalsIgnoreCase("Não classificado")
                    || topic.equalsIgnoreCase("Revisão necessária")
                    || difficulty.equals("Não classificada")
                    || genericTopic) {

                rejectionReason = genericTopic
                        ? "O tópico é genérico e precisa identificar "
                          + "o conceito específico da questão."
                        : "A classificação contém campos inválidos "
                          + "ou insuficientes.";

                previousTopic = topic;

                log.warn(
                        "Classificação inválida na questão {}: tópico={}, dificuldade={}",
                        question.getId(),
                        topic,
                        difficulty
                );

                if (attempt == 0) {
                    continue;
                }

                return QuestionClassificationResult.unclassified();
            }

            if (!isTopicCompatible(question.getSubject(), topic)) {
                previousTopic = topic;
                rejectionReason =
                        "O tópico não é compatível com a disciplina "
                        + question.getSubject() + ".";

                log.warn(
                        "Classificação incompatível na questão {}: disciplina={}, tópico={}",
                        question.getId(),
                        question.getSubject(),
                        topic
                );

                if (attempt == 0) {
                    continue;
                }

                return QuestionClassificationResult.unclassified();
            }

            String semanticError =
                    validateSemanticClassification(
                            question,
                            topic,
                            difficulty
                    );
                

            if (semanticError == null) {
                return new QuestionClassificationResult(
                        topic,
                        difficulty
                );
            }

            previousTopic = topic;
            rejectionReason = semanticError;

            log.warn(
                    "Tópico rejeitado na questão {}: {}. Motivo: {}",
                    question.getId(),
                    topic,
                    rejectionReason
            );

            if (attempt == 0) {
                log.info(
                        "Tentando novamente a questão {} com base "
                                + "no motivo da rejeição",
                        question.getId()
                );
                continue;
            }

            return QuestionClassificationResult.unclassified();
        }

    } catch (Exception exception) {
        log.warn(
                "Falha ao classificar questão ID {}: {}",
                question.getId(),
                exception.getMessage()
        );
    }

    return QuestionClassificationResult.unclassified();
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





private String buildRetryPrompt(
        Question question,
        String previousTopic,
        String rejectionReason
) {
    return """
            Você é um especialista em classificação pedagógica
            de questões do ENEM.

            Sua tarefa é identificar o conteúdo específico
            que o estudante precisa aprender para resolver
            a questão.

            DISCIPLINA:
            %s

            ENUNCIADO:
            %s

            CONTEXTO:
            %s

            INTRODUÇÃO DAS ALTERNATIVAS:
            %s

            ALTERNATIVAS:
            %s

            TÓPICO ANTERIOR REJEITADO:
            %s

            MOTIVO DA REJEIÇÃO:
            %s

            INSTRUÇÕES:
            1. Determine o raciocínio necessário para identificar
               a alternativa correta.
            2. Escolha o conceito curricular que explica diretamente
               esse raciocínio.
            3. Não use categorias vagas como "Contraste",
               "Efeito de sentido" ou "Interpretação textual"
               quando for possível nomear o conceito específico.
            4. Não escolha metáfora, ironia ou outro recurso
               literário sem evidências no texto.
            5. Não repita o tópico anterior se ele foi rejeitado
               por ser genérico ou incompatível.
            6. O tópico deve ser conciso, específico e útil
               para organizar uma trilha de estudos.
            7. Se não houver evidências suficientes, use
               "Revisão necessária".
            8. Para questões de Linguagens, use a alternativa correta
                como pista para identificar o conteúdo cobrado.

            9. Quando a alternativa correta expressar um contraste,
                identifique os elementos concretos que estão sendo
                contrastados e o recurso expressivo que produz esse
                contraste.

            10. Não copie uma alternativa como tópico. Transforme
                a ideia da resposta em um conceito curricular
                reutilizável para organizar os estudos.

            11. Não confunda o tema do texto com o conteúdo
                necessário para responder à questão.

            12. Antes de retornar a classificação, verifique se
                o tópico explica por que a alternativa correta
                está certa e se seria útil para estudar outras
                questões que cobrem o mesmo conceito.

            DIFICULDADE:
            Fácil: raciocínio direto e poucas etapas.
            Média: interpretação cuidadosa ou relação entre ideias.
            Difícil: raciocínio complexo ou várias etapas relevantes.

            Retorne somente JSON válido, sem Markdown:
            {"topic":"nome do conteúdo","difficulty":"Fácil"}

            A dificuldade deve ser exatamente "Fácil", "Média"
            ou "Difícil".

            Não escreva nenhuma explicação fora do JSON.
            """.formatted(
            orEmpty(question.getSubject()),
            orEmpty(question.getTitle()),
            orEmpty(question.getContext()),
            orEmpty(question.getAlternativesIntroduction()),
            buildAlternativesText(question),
            orEmpty(previousTopic),
            orEmpty(rejectionReason)
    );
}


private String validateSemanticClassification(
        Question question,
        String topic,
        String difficulty
) throws Exception {

    String prompt = """
            Você é um revisor rigoroso de classificação pedagógica
            de questões do ENEM.

            Sua tarefa NÃO é verificar apenas se o tópico tem
            alguma relação com o texto. Sua tarefa é verificar se
            ele representa adequadamente o conceito ou a habilidade
            central necessária para responder à questão.

            DISCIPLINA:
            %s

            ENUNCIADO:
            %s

            CONTEXTO:
            %s

            INTRODUÇÃO DAS ALTERNATIVAS:
            %s

            ALTERNATIVA CORRETA:
            %s

            ALTERNATIVAS:
            %s

            TÓPICO PROPOSTO:
            %s

            DIFICULDADE PROPOSTA:
            %s

            PROCEDIMENTO OBRIGATÓRIO:

            1. Identifique o raciocínio necessário para resolver
               a questão antes de julgar o tópico.

            2. Identifique o conceito curricular que melhor descreve
               esse raciocínio.

            3. Compare o conceito identificado com o tópico proposto.

            3.1. Use a alternativa correta como evidência central
                para identificar o conceito cobrado pela questão.

            3.2. Verifique se o tópico explica por que a alternativa
                correta responde ao enunciado, e não apenas se está
                relacionado ao assunto mencionado no texto.

            3.3. Se o tópico descrever apenas um elemento superficial
                do texto e não explicar a ideia expressa pela alternativa
                correta, use valid=false.

            4. Rejeite o tópico quando ele apenas descrever o tema
               superficial do texto, seu contexto social ou sua
               finalidade geral, sem representar o foco da questão.

            5. Rejeite tópicos genéricos quando houver evidências
               suficientes para identificar um conceito mais preciso.

            6. Não rejeite um tópico apenas porque outra expressão
               seria preferível. Sinônimos e conceitos equivalentes
               podem ser aceitos.

            7. Não invente informações que não estejam no enunciado
               ou nas alternativas.

            CRITÉRIO ESPECIAL PARA LINGUAGENS:

            Em questões sobre manifestações culturais e artísticas,
            diferencie:
            - O assunto mencionado no texto.
            - A finalidade comunicativa do texto.
            - O conceito ou a relação cultural que a questão exige
              reconhecer.
            - Compare as alternativas e identifique o contraste,
              recurso ou relação que diferencia a alternativa correta.
            - Se a questão destacar um contraste entre elementos,
              nomeie os dois elementos concretos desse contraste.
            - Não use expressões genéricas como "Efeito de sentido"
              ou "Interpretação textual" como classificação final.
            - O tópico deve descrever o conceito que explica a
              alternativa correta, e não apenas a habilidade de leitura.

            Exemplo de referência:
            Se a questão exige reconhecer a combinação entre o rap
            contemporâneo e elementos da cultura indígena, um tópico
            sobre hibridização cultural e manifestações artísticas
            representa esse foco melhor do que um tópico genérico
            sobre movimento social e finalidade comunicativa.

            Esse exemplo é apenas uma referência de raciocínio.
            Analise a questão real e não force essa classificação
            em questões diferentes.

            DECISÃO:

            Use valid=false se houver incompatibilidade conceitual
            identificável, se o tópico não representar o foco central
            ou se for excessivamente genérico diante das evidências.

            Use valid=true quando o tópico representar adequadamente
            o foco central, mesmo que exista outra nomenclatura válida.

            Não aprove um tópico apenas porque é plausível ou temático.
            Não rejeite um tópico apenas por falta de certeza absoluta.

            Avalie somente o tópico. Não rejeite pela dificuldade.

            Retorne exclusivamente JSON válido:
            {"valid": true, "reason": "Justificativa breve"}

            A propriedade valid deve ser um booleano JSON real.
            A propriedade reason deve conter uma justificativa breve.
            """.formatted(
        orEmpty(question.getSubject()),
        orEmpty(question.getTitle()),
        orEmpty(question.getContext()),
        orEmpty(question.getAlternativesIntroduction()),
        buildCorrectAlternativeText(question),
        buildAlternativesText(question),
        topic,
        difficulty
);

    log.info(
        "DEBUG validação questão {}: alternativaCorreta=[{}], alternativas=[{}], tópico=[{}], dificuldade=[{}]",
        question.getId(),
        buildCorrectAlternativeText(question),
        buildAlternativesText(question),
        topic,
        difficulty
);

log.debug("Prompt completo de validação da questão {}:\n{}",
        question.getId(), prompt);

    JsonNode result = generateClassification(question, prompt);

    if (result == null
            || !result.has("valid")
            || !result.get("valid").isBoolean()) {

        log.warn(
                "Validação semântica inconclusiva para questão {}",
                question.getId()
        );

        return "O validador não conseguiu produzir uma resposta "
                + "estruturada. Reavalie o tópico.";
    }

    boolean valid = result.get("valid").asBoolean();
    String reason = result.path("reason").asText("").trim();

    log.info(
            "Validação semântica da questão {}: válida={}, motivo={}",
            question.getId(),
            valid,
            reason
    );

    if (valid) {
        return null;
    }

    if (reason.isBlank()) {
        return "O validador rejeitou o tópico sem fornecer "
                + "uma justificativa.";
    }

    return reason;
}



private String buildAlternativesText(Question question) {
    StringBuilder alternatives = new StringBuilder();

    if (question.getAlternatives() != null) {
        for (Alternative alternative : question.getAlternatives()) {
            alternatives.append("- ")
                    .append(orEmpty(alternative.getText()))
                    .append("\n");
        }
    }

    return alternatives.toString();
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
                Considere a disciplina informada, mas não deixe
                que ela determine sozinha a classificação.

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


private String correctKnownMisclassification(
        Question question,
        String topic
) {
    if (question == null || topic == null) {
        return topic;
    }

    String subject = normalizeText(question.getSubject());
    String normalizedTopic = normalizeText(topic);

    String questionText = normalizeText(
            orEmpty(question.getTitle()) + " "
            + orEmpty(question.getContext()) + " "
            + orEmpty(question.getAlternativesIntroduction())
    );

    boolean isNatureQuestion =
            subject.equals("ciencias natureza");

    boolean isWaveIntensityQuestion =
            questionText.contains("bluetooth")
            && questionText.contains("ondas eletromagneticas")
            && questionText.contains("intensidade")
            && questionText.contains("potencia por unidade de area");

    boolean incorrectlyClassifiedAsElectrochemistry =
            normalizedTopic.contains("eletroquimica");

    if (isNatureQuestion
            && isWaveIntensityQuestion
            && incorrectlyClassifiedAsElectrochemistry) {

        log.warn(
                "Corrigindo classificação da questão {}: "
                + "'{}' -> 'Potência e intensidade de ondas eletromagnéticas'",
                question.getId(),
                topic
        );

        return "Potência e intensidade de ondas eletromagnéticas";
    }

    return topic;
}    

private String buildCorrectAlternativeText(Question question) {
    if (question.getAlternatives() == null) {
        return "Alternativa correta não identificada.";
    }

    return question.getAlternatives().stream()
            .filter(alternative ->
                    Boolean.TRUE.equals(alternative.getCorrect()))
            .map(Alternative::getText)
            .filter(Objects::nonNull)
            .findFirst()
            .orElse("Alternativa correta não identificada.");
}

private boolean isGenericLanguageTopic(String topic) {
    if (topic == null || topic.isBlank()) {
        return true;
    }

    String normalized = normalizeText(topic)
            .replaceAll("\\s+", " ")
            .trim();

    return normalized.equals("linguagens")
            || normalized.equals("interpretacao textual")
            || normalized.equals("interpretacao de texto")
            || normalized.equals("interpretacao de textos")
            || normalized.equals("interpretacao de texto e efeitos de sentido")
            || normalized.equals("interpretacao textual e efeitos de sentido")
            || normalized.equals("interpretacao de texto e generos textuais")
            || normalized.equals("interpretacao de texto e relacionamento entre textos")
            || normalized.equals("compreensao textual")
            || normalized.equals("compreensao de texto")
            || normalized.equals("interpretacao de texto literario")
            || normalized.equals("interpretacao de generos textuais")
            || normalized.equals("caracterizacao de personagens e argumentacao")
            || normalized.equals("efeitos de sentido")
            || normalized.equals("efeito de sentido")
            || normalized.equals("recursos expressivos")
            || normalized.equals("construcao de sentidos")
            || normalized.equals("identificacao da ideia central")
            || normalized.equals("leitura e interpretacao")
            || normalized.equals("interpretacao e compreensao textual")
            || normalized.equals("analise textual")
            || normalized.equals("analise de texto")
            || normalized.equals("linguagem e interpretacao")
            || normalized.equals("recursos linguisticos")
            || normalized.equals("analise de efeitos de sentido");
}

private boolean isTopicCompatible(String subject, String topic) {
    String normalizedSubject = normalizeText(subject);
    String normalizedTopic = normalizeText(topic);

    if (normalizedSubject.isBlank() || normalizedTopic.isBlank()) {
        return false;
    }

    if (normalizedSubject.contains("linguagens")) {
        return !isGenericLanguageTopic(topic);
    }

    if (normalizedSubject.contains("matematica")) {
        return containsAny(normalizedTopic,
                "algebra",
                "geometria",
                "estatistica",
                "probabilidade",
                "porcentagem",
                "funcao",
                "equacao",
                "proporcionalidade",
                "razao",
                "regra de tres",
                "analise combinatoria",
                "matematica financeira",
                "unidades de medida",
                "area",
                "volume",
                "perimetro",
                "trigonometria",
                "progressao",
                "interpretacao de graficos",
                "interpretacao de tabelas");
    }

    if (normalizedSubject.contains("natureza")) {
        return containsAny(normalizedTopic,
                "fisica",
                "quimica",
                "biologia",
                "mecanica",
                "termodinamica",
                "eletricidade",
                "ondas",
                "optica",
                "energia",
                "ecologia",
                "genetica",
                "evolucao",
                "citologia",
                "fisiologia",
                "estequiometria",
                "solucoes",
                "eletroquimica",
                "quimica organica",
                "reacoes quimicas",
                "meio ambiente",
                "cadeia alimentar",
                "ciclos biogeoquimicos",
                "saude",
                "microbiologia");
    }

    if (normalizedSubject.contains("humanas")) {
        return containsAny(normalizedTopic,
                "historia",
                "geografia",
                "filosofia",
                "sociologia",
                "politica",
                "cidadania",
                "democracia",
                "globalizacao",
                "urbanizacao",
                "industrializacao",
                "cartografia",
                "territorio",
                "espaco geografico",
                "meio ambiente",
                "desigualdade social",
                "movimentos sociais",
                "cultura",
                "trabalho",
                "economia",
                "colonizacao",
                "escravidao",
                "ditadura",
                "direitos humanos",
                "relacoes de poder",
                "migracao",
                "populacao");
    }

    // Matérias não mapeadas: não bloquear automaticamente.
    return true;
}

private boolean containsAny(String text, String... terms) {
    for (String term : terms) {
        String normalizedTerm = normalizeText(term);

        if (java.util.regex.Pattern
                .compile("(?<!\\p{L})"
                        + java.util.regex.Pattern.quote(normalizedTerm)
                        + "(?!\\p{L})")
                .matcher(text)
                .find()) {

            log.info("Termo encontrado: '{}' dentro de '{}'",
                    normalizedTerm, text);

            return true;
        }
    }

    return false;
}

private String normalizeText(String text) {
    if (text == null) {
        return "";
    }

    return Normalizer.normalize(text, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT)
            .replace('-', ' ')
            .trim()
            .replaceAll("\\s+", " ");
}

    private String normalizeDifficulty(String difficulty) {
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
