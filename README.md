# Haval Impulse

Aplicativo Android não oficial para estudo e extensão da central multimídia Haval/GWM. O projeto reúne um host Android em Kotlin/Java, UI em Compose, temas HTML executados em WebView, integração por Shizuku e experimentos isolados de projeção no cluster.

O projeto não é afiliado, patrocinado ou aprovado pela Haval, GWM ou empresas relacionadas. É software experimental, sem garantia. Operações em veículo devem ser feitas apenas pelo proprietário ou por pessoa expressamente autorizada, em condições seguras.

## Começando

1. Leia [AGENTS.md](AGENTS.md) e o topo de [.ai-context/HANDOFF.md](.ai-context/HANDOFF.md).
2. Siga [docs/onboarding.md](docs/onboarding.md) para preparar o ambiente.
3. Consulte [docs/architecture/overview.md](docs/architecture/overview.md) antes de alterar contratos, displays ou bridges.
4. Use [docs/quality.md](docs/quality.md) para escolher a validação proporcional ao risco.

Builds Android, Gradle e Kotlin são executados exclusivamente na fila autorizada do Mac Mini, a partir de um commit Git imutável e auditado. Não rode Gradle no host coordenador e não faça fallback local.

## Estrutura

- `app/`: aplicativo Android e recursos embarcados.
- `cluster-widgets/`: fontes e artefatos dos temas do cluster.
- `docs/architecture/`: decisões e contratos técnicos canônicos.
- `docs/operations/`: procedimentos operacionais.
- `tools/headunit-dev/`: ferramentas de diagnóstico e implantação autorizada.
- `.ai-context/`: estado corrente, pendências e histórico de handoff.

## Documentação

- [Produto e limites](PRODUCT.md)
- [Arquitetura](docs/architecture/overview.md)
- [Design e temas](docs/design.md)
- [Qualidade e evidências](docs/quality.md)
- [Ferramentas e configuração](docs/setup.md)
- [Documentação legada do projeto](DOCS/README.md): arquitetura, como adicionar funcionalidades e funcionamento interno.

## Licença

HavalShisuku é licenciado sob a **GNU Affero General Public License v3.0 ou posterior (AGPL-3.0-or-later)** — veja [LICENSE](LICENSE). Até 18/08/2026 o projeto era licenciado sob MIT; veja [LICENSE_CHANGE.md](LICENSE_CHANGE.md) para o motivo da troca, o que isso significa para código/forks obtidos antes dessa data e o registro de consentimento dos contribuidores. O uso de componentes e marcas de terceiros continua sujeito aos respectivos termos.

*(EN) HavalShisuku is licensed under the **GNU Affero General Public License v3.0 or later (AGPL-3.0-or-later)** — see [LICENSE](LICENSE) and [LICENSE_CHANGE.md](LICENSE_CHANGE.md).*
