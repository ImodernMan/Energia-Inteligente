package com.energiainteligente.service;

import com.energiainteligente.model.Simulacao;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class InteligenciaArtificialService {
    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://integrate.api.nvidia.com").build();

    public String prepararPrompt(Simulacao simulacao) {
        return "Analise esta simulação de energia residencial. Responda em português, "
                + "em no máximo 5 linhas, informando se o investimento parece viável "
                + "e esclarecendo que se trata de estimativa. Consumo mensal: "
                + simulacao.getConsumoMensal() + " kWh, Área: "
                + simulacao.getAreaDisponivel() + " m², Investimento: R$ "
                + simulacao.getInvestimento() + ", Localização: "
                + simulacao.getLocalizacao();
    }

    public String analisar(Simulacao simulacao) {
        String apiKey = System.getenv("NVIDIA_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Serviço de análise indisponível: configure NVIDIA_API_KEY.");
        }

        Map<String, Object> request = Map.of(
                "model", "nvidia/nemotron-3-super-120b-a12b",
                "messages", List.of(Map.of("role", "user",
                        "content", prepararPrompt(simulacao))),
                "max_tokens", 1500, "temperature", 0.3);

        try {
            Map<?, ?> response = restClient.post().uri("/v1/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .body(request).retrieve().body(Map.class);

            if (response == null || !(response.get("choices") instanceof List<?> choices)
                    || choices.isEmpty()
                    || !(choices.get(0) instanceof Map<?, ?> choice)
                    || !(choice.get("message") instanceof Map<?, ?> message)
                    || !(message.get("content") instanceof String content)
                    || content.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "A API de IA retornou uma resposta em formato inesperado.");
            }
            return content;
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Não foi possível obter a análise do provedor de IA.", exception);
        }
    }
}
