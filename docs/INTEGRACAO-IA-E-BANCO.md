# AI integration and database verification

## Request flow

1. Create a simulation with POST /api/simulacoes.
2. Request analysis with POST /api/simulacoes/{id}/analise.
3. The backend loads the simulation through SimulacaoRepository.
4. InteligenciaArtificialService sends the simulation data to NVIDIA Nemotron.
5. The returned text is assigned to Simulacao.analiseIa and saved with SimulacaoRepository.
6. GET /api/simulacoes reads the persisted record, including analiseIa.

## Configuration

Production uses PostgreSQL. Set DB_URL, DB_USERNAME and DB_PASSWORD in the deployment environment.
Set NVIDIA_API_KEY for the external AI provider. Never commit these secrets.

## Verification

The test profile uses an isolated H2 in-memory database. SimulacaoRepositoryIntegrationTest writes a simulation and its AI analysis, flushes the persistence context, reads the row back by ID, and asserts the persisted fields.

Run on Windows:

    .\mvnw.cmd test

A passing H2 integration test verifies JPA persistence against a relational test database. It does not prove connectivity to the hosted Supabase database. That requires the production connection variables and a read/write check against the intended environment.
