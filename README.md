# MixedMines

Plugin de gerenciamento de minas para servidores **Spigot/Paper 1.8.8**, compilado para **Java 8**.

## Recursos implementados

- Criação de minas por seleção de duas posições (p1 / p2) ou wand.
- Composição configurável de blocos por porcentagem.
- Reset manual e automático por percentual de blocos minerados.
- Delay antes do reset e opção de reset silencioso.
- Reset processado em lotes por tick para reduzir picos de lag.
- Limite de volume por mina para evitar operações excessivamente grandes.
- PlaceholderAPI opcional.
- HolographicDisplays opcional, com atualização periódica das informações.
- Salvamento de minas em mines.yml.

## Requisitos

- Spigot ou Paper 1.8.8.
- Java 8.
- PlaceholderAPI (opcional).
- HolographicDisplays 2.4.9 (opcional).

## Instalação

1. Compile com mvn clean package.
2. Copie o JAR gerado em target/ para a pasta plugins.
3. Inicie o servidor para gerar os arquivos de configuração.
4. Instale PlaceholderAPI e/ou HolographicDisplays caso deseje essas integrações.

## Comandos

| Comando | Função |
|---|---|
| /mixedmines help | Exibe os comandos. |
| /mixedmines version | Exibe a versão. |
| /mixedmines wand | Entrega a ferramenta de seleção. |
| /mixedmines p1 e p2 | Define as posições pela localização do jogador. |
| /mixedmines create <nome> | Cria uma mina com a seleção atual. |
| /mixedmines redefine <mina> | Altera a região da mina. |
| /mixedmines list | Lista as minas. |
| /mixedmines info <mina> | Exibe informações da mina. |
| /mixedmines reset <mina> | Inicia o reset manual. |
| /mixedmines set <mina> <bloco> <percentual> | Define a participação de um bloco na composição. |
| /mixedmines unset <mina> <bloco> | Remove um bloco da composição. |
| /mixedmines flag <mina> reset-percent <1-100> | Define o percentual de reset. |
| /mixedmines flag <mina> reset-delay <segundos> | Define o atraso do reset. |
| /mixedmines flag <mina> silent <true/false> | Ativa/desativa o anúncio global. |
| /mixedmines reload | Recarrega as configurações. |

Os comandos de gerenciamento exigem a permissão mixedmines.manage; o reload exige mixedmines.reload. Ambas são concedidas por padrão a operadores.

## Configuração

config.yml:

    language:
      default: pt_br
      fallback: en_us

    settings:
      reset-batch-size: 500
      reset-max-blocks: 250000
      default-reset-seconds: 300

    holograms:
      enabled: true
      update-ticks: 40

- reset-batch-size: quantidade máxima de blocos substituídos por tick.
- reset-max-blocks: volume máximo permitido para um reset.
- holograms.enabled: habilita hologramas quando HolographicDisplays estiver instalado.
- holograms.update-ticks: intervalo de atualização dos hologramas.

As minas ficam em plugins/MixedMines/mines.yml.

## PlaceholderAPI

Formato: %mixedmines_<mina>_<campo>%

Campos disponíveis: broken, percentage, volume, reset_percent, reset_delay, silent, composition_total, width, height, depth e world.

Exemplo: %mixedmines_pvp_percentage%.

## Roadmap

Os seguintes recursos ainda não estão implementados nesta versão: reset periódico por tempo, ranking persistente, sistema de bônus/recompensas, GUI administrativa, eventos globais de mina, integração com Vault e API pública.

## Build

    mvn clean package

O projeto usa dependências com escopo provided; elas não são incorporadas ao JAR final. Instale os plugins opcionais no servidor para ativar seus hooks.

Desenvolvido por **Hognose**.

Build de teste 1.1.0: gerado automaticamente pelo GitHub Actions.
