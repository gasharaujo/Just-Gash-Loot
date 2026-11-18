# Just Gash Loot 3.0.0

Minecraft **1.21.1 / NeoForge** e **26.1.2 / NeoForge**. A versão 1.20.1 fica na 2.5.0.

## Configuração

O arquivo `config/justgashloot-server.toml` é criado pelo NeoForge e sincronizado
com os clientes. Os padrões preservam o balanceamento da 2.5.0.

| Campo | Padrão | Efeito |
| --- | --- | --- |
| `consumption.energyPerCycle` | 24000 | FE por ciclo completo, antes do Energy |
| `consumption.lavaPerCycle` | 800 | mB por ciclo completo, antes do Energy |
| `tablet.capturesRequired` | 1 | Fontes distintas necessárias por jogador e tabela |
| `upgrades.tier0` até `tier5` | Valores abaixo | Nível de cada categoria; tier0 representa ausência de upgrade |

Cada seção de nível possui campos independentes para as categorias:

| Campo | Categoria | Padrões de T0 até T5 |
| --- | --- | --- |
| `energyInterval` | Energy: ticks concedidos por cobrança | 1, 2, 4, 8, 16, 32 |
| `lavaCycleTicks` | Speed: duração com lava | 800, 400, 200, 100, 60, 40 |
| `energyCycleTicks` | Speed: duração com FE | 400, 200, 100, 60, 20, 4 |
| `quantityRolls` | Quantity: sorteios independentes | 1, 2, 3, 5, 6, 8 |
| `qualityLuck` | Quality: luck adicional | 0, 1, 5, 15, 50, 100 |

20 ticks equivalem a um segundo. Menos ticks acelera Speed; um intervalo maior
aumenta a economia de Energy. Quantity e Quality não multiplicam o combustível.
Consumo zero permite usar aquela fonte sem gasto. O tanque e a bateria continuam
com capacidade de 16.000 unidades; a cobrança calculada precisa caber neles.

Exemplo de alterações no arquivo gerado:

```toml
[consumption]
energyPerCycle = 24000
lavaPerCycle = 800

[tablet]
capturesRequired = 3

[upgrades.tier1]
energyInterval = 2
lavaCycleTicks = 400
energyCycleTicks = 200
quantityRolls = 2
qualityLuck = 1
```

O NeoForge acompanha alterações no arquivo. Consumo e efeitos dos upgrades entram
no próximo ciclo; o ciclo em andamento guarda seu próprio balanceamento, inclusive
ao salvar e reabrir o mundo. A exigência de capturas passa a valer nas próximas
capturas. Tabelas já aprendidas permanecem disponíveis.

## Aprendizagem do tablet

Uma fonte é um bloco em uma posição e dimensão, ou uma entidade com UUID próprio.
Repetir o clique na mesma fonte não aumenta a contagem. O progresso é individual
por jogador e tabela, persiste no mundo e é compartilhado por todos os tablets
daquele jogador. A mensagem informa o progresso e avisa quando a fonte se repete.

Ao atingir a exigência, a tabela é salva e selecionada automaticamente. Coleções
antigas continuam aprendidas. O padrão 1 mantém a captura com um clique.

Vaults fornecem sua **tabela real de recompensa** e a chave configurada. A tabela
de exibição do vault não é copiada. O tablet não abre o vault nem consome sua chave.
As tabelas vanilla normal e ominosa também são reconhecidas em coleções antigas.

## Trial Simulator

ID: `justgashloot:trial_simulator`.

Receita horizontal, em qualquer linha da bancada:

```text
K L K
```

`L` é um Loot Generator; cada `K` pode ser uma Trial Key normal ou ominosa.
Combinações misturadas funcionam. A receita consome o gerador e as duas chaves.

1. Capture e selecione uma loot table com o tablet.
2. Use o tablet no Trial Simulator para aplicar a seleção.
3. Abra a máquina e coloque chaves no quinto slot. Ele aceita uma pilha de até 64.
4. Forneça FE ou lava e instale os upgrades desejados nos quatro slots gerais.

O quinto slot substitui o Player Upgrade. Cada ciclo concluído consome uma chave;
Quantity acrescenta sorteios dentro desse mesmo ciclo. Vaults configurados com uma
quantidade maior de chaves mantêm essa quantidade. Normal exige Trial Key; ominoso
exige Ominous Trial Key. Tabelas de outros recipientes aceitam qualquer Trial Key.
Tabelas identificadas como recompensas de vault exigem o simulator, evitando gerar
essas recompensas no Loot Generator sem pagar chaves.

Sem chave adequada, combustível ou tabela disponível, a máquina para sem iniciar
outra cobrança. Pausar ou retirar as chaves preserva o progresso já pago. Chaves
só são consumidas depois de todos os sorteios terminarem com sucesso. Filtro Void
e falta de espaço mantêm as regras do gerador: resultados descartados continuam
custando o ciclo. As chaves entram manualmente pela GUI, seguindo as regras dos
slots de upgrade; funis e tubos continuam retirando apenas as 36 saídas.

Compartilha armazenamento de grandes contagens, quatro upgrades gerais, Void
Filter, botão ON/OFF, exclusão de saída, proteção de quebra, capacidades e depósito
opcional no SCC. Não oferece contexto de jogador via Player Upgrade.

O modelo utiliza as laterais do vault, com topo e fundo da smithing table.
Parado, usa o vault cinza; trabalhando, usa a variante ominosa azul e emite
partículas `soul_fire_flame`. O estado visual acompanha trabalho efetivo, inclusive
pausa, ausência de recursos e erro de tabela.

Mods e datapacks podem ampliar a receita e a entrada livre de chaves por meio da
tag de itens `justgashloot:trial_keys`. A chave registrada na captura de um vault
é validada pelo ID do item e sua quantidade.

## Compatibilidade e validação

Jade, Lootr, SCC, Inventory Profiles Next e Mouse Tweaks continuam opcionais.
Somente Minecraft possui limite máximo de versão nos metadados de dependência.
Os IDs e os dados anteriores do gerador e da coleção são preservados.

Foram executados testes do núcleo, servidores sem integrações, servidores com
Jade/Lootr/SCC e testes de cliente por pacotes reais nas duas versões. As imagens
foram capturadas pelo próprio Minecraft, com áudio mudo, sem automação da tela.
Os relatórios ficam em `verification/results/3.0.0/`.

| Verificação | 1.21.1 | 26.1.2 |
| --- | --- | --- |
| Servidor sem integrações | 224 aprovadas | 239 aprovadas |
| Servidor com Jade, Lootr e SCC 1.6.5 | 259 aprovadas | 277 aprovadas |
| Cliente: fontes distintas, GUI, Shift+clique de chaves, pausa e estado no servidor | Aprovado | Aprovado |

O núcleo independente do Minecraft passou em **19.271 verificações**, incluindo
custos e durações personalizados, frações por 1.000 ciclos e atualização da config.
Os JARs finais foram auditados para confirmar recursos, versões Java, ausência
das classes de teste e das APIs opcionais de terceiros, dependências sem teto
fora do Minecraft e hashes idênticos aos arquivos instalados nas instâncias.

![GUI](screenshots/3.0.0/neoforge-1.21.1-trial-gui-working.png)

![Estados e partículas](screenshots/3.0.0/neoforge-26.1.2-trial-world-states.png)
