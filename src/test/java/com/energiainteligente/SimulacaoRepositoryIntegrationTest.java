package com.energiainteligente;

import com.energiainteligente.model.Simulacao;
import com.energiainteligente.repository.SimulacaoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SimulacaoRepositoryIntegrationTest {
    @Autowired
    private SimulacaoRepository repository;

    @Test
    void devePersistirERecuperarSimulacaoComAnaliseIa() {
        Simulacao simulacao = new Simulacao(null, 350, 40, 15000, "Jandira-SP");
        simulacao.setAnaliseIa("Análise de teste persistida.");
        Simulacao salva = repository.saveAndFlush(simulacao);
        Simulacao recuperada = repository.findById(salva.getId()).orElseThrow();

        assertThat(recuperada.getId()).isEqualTo(salva.getId());
        assertThat(recuperada.getConsumoMensal()).isEqualTo(350);
        assertThat(recuperada.getAnaliseIa()).isEqualTo("Análise de teste persistida.");
    }
}
