# Just Gash Loot

Mod de Minecraft por **Gasharaujo**, versão **3.2.0**. **All Rights Reserved**.

O Loot Generator reproduz loot tables capturadas com o Loot Tablet, usando FE ou um combustível líquido configurável, com lava por padrão.
Possui armazenamento de grandes contagens e upgrades de economia, velocidade, quantidade,
luck e contexto de jogador.

## Instalação

Instale o mesmo JAR no cliente e no servidor, escolhendo a versão correspondente:

| Minecraft | Loader de referência | Arquivo em `artifacts/` |
| --- | --- | --- |
| 1.20.1 | Forge 47.4.10 | `justgashloot-forge-1.20.1-3.2.0.jar` |
| 1.21.1 | NeoForge 21.1.248 | `justgashloot-neoforge-1.21.1-3.2.0.jar` |
| 26.1.2 | NeoForge 26.1.2.109 | `justgashloot-neoforge-26.1.2-3.2.0.jar` |
| 26.3 | NeoForge 26.3.0.113 | `justgashloot-neoforge-26.3-3.2.0.jar` |

O Loot Generator e o Void Filter estão disponíveis nas quatro versões. O Trial
Simulator requer uma versão de Minecraft com Trial Chambers, disponível nas
três builds NeoForge desta release.

JEI, Jade, Lootr e SCC são opcionais. Referências de integração:

| Minecraft | Jade | Lootr |
| --- | --- | --- |
| 1.21.1 | 15.10.6 | 1.11.38.127 |
| 26.1.2 | 26.1.12 | 1.23.38.123 |

Os IDs anteriores foram preservados. Máquinas da 0.1.0 mantêm estoques, upgrades,
lava e FE, começando sem tabela configurada. Um Player Upgrade antigo deve ser
retirado e reinstalado para registrar seu instalador.

## Loot Tablet

1. Use botão direito em um recipiente ou vault com uma loot table para aprender e ativar a tabela.
   O padrão é uma captura; a config pode exigir mais fontes distintas.
2. Use Shift + botão direito para abrir a coleção pessoal, buscar por ID e selecionar outra tabela.
3. Use botão direito no Loot Generator ou Trial Simulator para aplicar a tabela ativa ao bloco.
   Recompensas de vault exigem o Trial Simulator e as chaves correspondentes.

Todos os tablets de um jogador compartilham sua coleção e seleção neste mundo.
Morrer, reconectar ou trocar de dimensão não apaga a coleção. A seleção aparece
na tooltip do tablet. Máquinas já configuradas mantêm sua própria tabela quando
o jogador muda a seleção pessoal. Capturar ou configurar não consome o tablet.

A captura não abre nem esvazia o recipiente. No vanilla, é necessário capturar
antes de a tabela ser apagada pela geração do conteúdo. O ID é o da tabela real,
por exemplo `minecraft:chests/nether_bridge`.

Lootr é reconhecido pelos provedores disponíveis em cada versão: baús, barris,
shulkers, carrinhos, jarros, blocos arqueológicos, item frames e demais provedores
compatíveis. **Só tabelas reais são copiadas**. Conteúdos fixos por jogador e tabelas
auxiliares vazias, inclusive as usadas por certos item frames, são recusados com aviso.
Drops de mobs não são capturados. Tabelas indisponíveis continuam na coleção, mas
não podem ser aplicadas até voltarem a existir.

## Loot Core e JEI

A cada 50 baús com loot gerados ao abrir, o jogador encontra um Loot Core.
O progresso é individual e fica salvo no mundo. O gerador não produz o núcleo,
mesmo com Player Upgrade ou uma tabela personalizada que inclua o item.

A categoria **Saídas do Gerador de Loot** no JEI mostra os itens possíveis por
tabela do servidor. Ela considera referências entre tabelas e tags de itens.
Condições, sorte e funções podem alterar o resultado de um sorteio. Para abrir a
categoria, consulte os usos do Loot Generator no JEI.

## Configuração e Trial Simulator

Edite `justgashloot-server.toml` no diretório `serverconfig/` do mundo
(Forge 1.20.1 e NeoForge 1.21.1) ou no diretório `config/` da instância
(NeoForge 26.1.2 e 26.3).

~~~toml
[generation]
baseLootMultiplier = 0.5
baseSpeedMultiplier = 1.0
baseConsumptionMultiplier = 1.0
liquidFuel = "minecraft:lava"
lootMultipliers = ["minecraft:diamond=0.5"]

[consumption]
energyPerCycle = 100000
energyCapacity = 350000
lavaPerCycle = 800
legacyConsumption = false
surcharges = [
  "item minecraft:diamond multiplier=1.2",
  "item minecraft:netherite_ingot multiplier=2",
  "tag minecraft:storage_blocks multiplier=1.5",
  "table minecraft:chests/bastion_treasure total=350k",
]

[recipes]
legacyRecipes = false
lootgeneratorMaterials = []

[voidFilter]
blacklist = ["minecraft:book", "minecraft:enchanted_book", "minecraft:diamond_sword"]
whitelist = []
enchantmentWhitelist = ["minecraft:looting=3"]
~~~

Os valores de `lootMultipliers` e das listas do filtro são exemplos. Essas listas
vêm vazias por padrão. O multiplicador de um item ou tag é aplicado à chance já
ajustada pelo multiplicador base. Assim, uma chance de 3% após o ajuste base cai
para 1,5% com uma regra de 0,5. Uma regra de item tem prioridade sobre regras de
tag. Se várias tags corresponderem, vale a primeira da lista. Para um fator menor
que 1, o mod sorteia se mantém a pilha inteira. Fatores acima de 1 podem repetir a pilha.

A velocidade configura o tempo do ciclo e o consumo configura seu custo em FE
ou líquido. Os valores por nível de upgrade continuam disponíveis. A chave
`consumption.lavaPerCycle` mantém o nome usado nas versões anteriores e define o
custo do líquido selecionado, em mB. Use o ID de um fluido fonte para trocar a
lava. Se houver outro fluido no tanque, esvazie-o com baldes ou tubos antes de
abastecer com o novo.

As regras de custo em FE valem para os itens possíveis na tabela antes do sorteio.
Uma regra de item ou tag conta uma vez por operação. Some os multiplicadores
que correspondem e aplique o resultado ao consumo base. Se algum total fixo
corresponder, o maior total prevalece antes do desconto do upgrade Energy.
Use `k`, `m` ou `b` para milhares, milhões ou bilhões. O modo
`legacyConsumption` volta a 24.000 FE e desativa as sobretaxas. Se um mundo
existente tiver `energyPerCycle = 24000` configurado, altere-o para 100000
para adotar o novo custo base.

A receita aceita Loot Core, fragmento de eco, coração do mar, estrela do Nether,
totem da imortalidade, ovo de tartaruga, flor da tocha, planta-jarro, ovo de
farejador, molde de melhoria de netherita ou cabeça de dragão. O Loot Tablet é
devolvido ao fabricar. `legacyRecipes` volta a usar redstone e
`lootgeneratorMaterials` aceita uma lista de IDs de itens ou tags para substituir
os materiais da receita. Com a lista vazia, vale a tag do datapack.

Na aba Void, use o seletor de lista para alternar entre bloqueios e permissões.
Digite um ID de item, `#namespace:tag` ou `@namespace:encantamento=nível`.
A regra de encantamento permite o nível selecionado e todos os níveis superiores.
As listas de permissão têm prioridade sobre o filtro do servidor e o filtro de
cada máquina. Neste exemplo, espadas e livros encantados com Saque III passam.
`minecraft:looting` permite qualquer nível de Saque. Use `#minecraft:planks` para
incluir uma tag de itens em uma lista. Os filtros se aplicam aos novos drops.

`tablet.capturesRequired` continua com padrão 1. Capturas repetidas na mesma fonte
não acrescentam progresso.

O **Trial Simulator** usa a tabela selecionada no tablet e mantém a GUI e as regras
do gerador. O quinto slot recebe chaves em vez de Player Upgrade: cada ciclo
concluído consome uma chave, e Quantity multiplica os sorteios daquele ciclo.
Vault normal exige Trial Key; ominoso exige Ominous Trial Key. Sua receita é
`KLK`, com Loot Generator no centro e qualquer Trial Key em cada lado.

O bloco usa as laterais do vault e topo/fundo da smithing table. Fica cinza parado
e usa o visual ominoso azul com fogo azul quando trabalha. Jade, Lootr, SCC,
Inventory Profiles Next e Mouse Tweaks continuam opcionais, sem versão máxima
nas dependências. Apenas Minecraft mantém seu limite de versão.

Consulte os campos da config e as regras completas em [FEATURES-3.0.0](docs/FEATURES-3.0.0.md).

## Geração e upgrades

Cada execução sorteia novamente a tabela, aplica os multiplicadores de loot e filtra os resultados antes de armazená-los. A máquina usa
20 ticks por segundo e só trabalha enquanto o chunk estiver carregado.

Cada coluna abaixo corresponde à sua própria categoria de upgrade:

| Nível | Energy: intervalo de cobrança | Speed: ciclo lava | Speed: ciclo FE | Quantity: execuções totais | Quality: luck adicional |
| --- | --- | --- | --- | --- | --- |
| Sem upgrade | 1 tick | 40 s | 20 s | 1 | 0 |
| T1 | 2 ticks | 20 s | 10 s | 2 | 1 |
| T2 | 4 ticks | 10 s | 5 s | 3 | 5 |
| T3 | 8 ticks | 5 s | 3 s | 5 | 15 |
| T4 | 16 ticks | 3 s | 1 s | 6 | 50 |
| T5 | 32 ticks | 2 s | 0,2 s | 8 | 100 |

**Speed acelera o consumo na mesma proporção que a geração.** A cobrança básica
é 1 mB de lava ou 60 FE, multiplicada pelo fator de velocidade da fonte. Sem Energy,
um ciclo inteiro custa 800 mB de lava ou 100.000 FE de base, qualquer que seja o Speed.
Quantity acrescenta sorteios independentes sem multiplicar o gasto novamente.

No Speed T5, cada cobrança é de 20 mB ou 6.000 FE. Com Energy T5, essa cobrança
concede 32 ticks ativos e pode alimentar oito ciclos rápidos com FE. O custo médio
é reduzido pelo intervalo do Energy. Frações, como 13⅓ mB no Speed T4, são acumuladas
sem perda de precisão.

A cada cobrança, FE tem prioridade se houver o valor completo; caso contrário,
a máquina tenta lava. A mudança de fonte preserva a fração concluída do ciclo.
Sem recursos, o progresso pausa. A bateria padrão armazena 350.000 FE. O custo por operação pode variar conforme a tabela.

Mudanças nos upgrades gerais entram no próximo ciclo e descartam créditos da
configuração anterior. Trocar a tabela ou o jogador associado reinicia o progresso.
Progresso, créditos e frações são salvos; tempo descarregado não é compensado.

Quality fornece luck ao contexto. Só tabelas que utilizam luck terão seus resultados
alterados; o upgrade não reescreve probabilidades de tabelas que ignoram esse atributo.

O Player Upgrade associa a máquina a quem o instalou. Online, usa o jogador real;
offline, um jogador simulado apenas com UUID e nome, sem copiar inventário,
equipamentos ou atributos. Quality continua válido. Mods podem distinguir o jogador
simulado. Remover e reinstalar o upgrade registra o novo instalador.

Se uma tabela desaparecer, a máquina pausa sem consumir. Erros de execução também
pausam a geração e ficam registrados no log; reaplicar a tabela ou recarregar seus
dados permite tentar novamente. **Resultados que não couberem serão descartados.**

## Void Filter

O texto **Void**, no canto superior direito da GUI, abre o filtro da máquina.
Ao lado dele, **ON/OFF** pausa e retoma a máquina. A pausa preserva o progresso,
os créditos de combustível e o estoque, e continua salva ao recarregar o mundo.
Enquanto pausada, a máquina não gera loot, não consome FE/lava e suspende
o envio automático ao SCC. Retirada manual e por tubos continua disponível.

Digite um ID de item (`minecraft:rotten_flesh`) ou uma tag de itens
(`#minecraft:planks`). As sugestões aparecem enquanto você digita; clique em uma
ou use Tab para completar e **Adicionar** para salvar. Clique numa regra para removê-la.

A busca aceita trechos em qualquer ordem: `res c` encontra `#c:ores` quando essa
tag está carregada. Sem `#`, a pesquisa consulta itens e tags; com `#`, apenas tags.
As oito sugestões priorizam IDs mais curtos.

O inventário do jogador aparece no filtro. **Shift + clique esquerdo** em um item
adiciona seu ID à lista sem mover nem consumir a pilha. O servidor valida o slot
e aplica os mesmos limites e a mesma proteção contra regras duplicadas.

As telas e o menu usam as APIs de exclusão do Inventory Profiles Next e do
Mouse Tweaks para preservar os controles e as contagens especiais. Nenhum
dos dois mods é obrigatório. Outros mods precisam respeitar suas próprias APIs
de compatibilidade; não há bloqueio genérico de código que altere telas.

Cada máquina salva até 64 regras. Itens correspondentes são descartados durante
a geração, antes de entrar no armazenamento. Itens que já estavam guardados
permanecem disponíveis. As tags acompanham os dados carregados do mundo.

## Integração opcional com SCC

Nas versões NeoForge 1.21.1 e 26.1.2, conecte um cabo ou nó de rede do
**SCC — Super Cool Calculator** a uma face do Loot Generator. Os itens gerados
passam primeiro pelo Void Filter e são depositados diretamente na rede.

O depósito usa as prioridades, filtros, modos de fluxo e políticas de descarte
do próprio SCC. Itens recusados, sem espaço ou sem uma rede disponível ficam no
armazenamento local, seguindo a capacidade existente. Os itens guardados são
reenviados em lotes limitados quando a rede volta a aceitá-los.

Quando a conexão usa um Transfer Calculator, o depósito automático respeita o
recebimento de itens: ele precisa mirar o Loot Generator e permitir `Import` ou
`Both`. Configurações manuais dos lados dos itens prevalecem sobre o modo geral.
Se ele estiver apenas enviando, essa conexão não recolhe o loot automaticamente;
o envio de lava e FE continua disponível. A regra também vale para o painel
montado no cabo e acompanha as mudanças de estado sem botão ou reinício.
Outras conexões diretas com a rede mantêm seu funcionamento.

O mod funciona sem SCC. A integração não transforma o Loot Generator em uma
ponte entre redes SCC separadas.

## Inventário e automação

- 36 saídas em grade 9×4, exclusivamente para retirada.
- Cada saída guarda um tipo de item com seus dados e até `9.223.372.036.854.775.807` unidades.
- Quatro slots recebem Energy, Speed, Quantity e Quality em qualquer ordem, sem repetir categoria.
- No gerador, o quinto recebe exclusivamente Player; no simulator, recebe chaves. Cada upgrade empilha uma unidade.
- Esquerdo retira uma pilha normal; direito retira uma unidade; Shift preenche o espaço disponível no inventário.
- A GUI mostra contagens abreviadas e o tooltip mostra o valor completo.
- Com o mouse sobre uma saída, **Delete** exclui permanentemente todo o estoque
  daquele slot. Altere a tecla em **Opções → Controles → Just Gash Loot**; a dica
  do item acompanha a configuração. Upgrades e inventário do jogador são preservados.

O tanque comporta 16.000 mB de lava e a bateria 350.000 FE por padrão. Baldes e tubulações
acessam qualquer face. FE é somente de entrada; água e outros fluidos são rejeitados.
Esses recursos aparecem no Jade e nas APIs dos loaders, sem barras na GUI.

Funis e tubos só retiram itens das saídas; inserção externa é bloqueada. Upgrades
são manuais. O Jade recebe as contagens exatas separadas dos ícones dos itens.

Em 1.20.1 e 1.21.1, a consulta padrão `IItemHandler` usa `int` e satura em
2.147.483.647 por slot; estoque real e Jade permanecem exatos. Cabos que consultam
apenas essa interface podem mostrar esse teto. O handler do NeoForge 26.1.2 informa
as contagens completas em `long`. A compatibilidade individual de cada cabo de
modpack não foi verificada.

## Receitas

Todas produzem uma unidade e consomem os ingredientes da matriz:

| Item | Matriz | Ingredientes |
| --- | --- | --- |
| Loot Tablet, devolvido ao fabricar | `nnn / cac / nnn` | `n`: pepita de ferro; `c`: painel de vidro ciano; `a`: painel de vidro azul-claro |
| Loot Generator | `frf / btb / frf` | `f`: barra de ferro; `r`: material da tag #justgashloot:lootgenerator_materials; `b`: baú; `t`: Loot Tablet, devolvido ao fabricar |
| Trial Simulator | `KLK` | `K`: Trial Key normal ou ominosa; `L`: Loot Generator |
| Upgrade Base | `nMn / MUM / nMn` | `n`: pepita de ferro; `M`: ardósia polida; `U`: bloco de redstone |
| Upgrades | `nMn / MUM / nMn` | Regras abaixo |

Nos upgrades com níveis, `M` progride por blocos de ferro, ouro, diamante, esmeralda
e obsidiana chorona. `U` é Upgrade Base no T1 e o upgrade da mesma categoria e nível
anterior nos demais. Os quatro `n` são blocos de redstone para Energy, relógios para
Speed, itens/livros com Fortune exatamente III para Quantity e itens/livros com Looting
exatamente III para Quality. Outros encantamentos e dano são permitidos, e os quatro
itens encantados podem ser diferentes. Níveis II e IV não servem.

Player tem um único nível: quatro estrelas do Nether, quatro blocos de ferro e
Upgrade Base no centro.

## Quebra

Até 300 pilhas normais, contando saídas, upgrades e o bloco quando aplicável,
a quebra é normal. Acima disso, o jogador recebe aviso e precisa agachar para
confirmar. A confirmação derruba todas as pilhas; estoques extremos podem causar lag.

Explosões e mineração automática identificável pelos eventos dos loaders são
bloqueadas acima do limite. Fake players não confirmam por Shift. Remoções que
ignorem esses eventos ficam fora da proteção. Lava e FE são perdidos, e o bloco
recolhido fica vazio.

## Desenvolvimento e verificação

Os projetos usam JDK 17, 21 e 25. Código comum mantém armazenamento e regras;
adaptadores por versão cobrem APIs do Minecraft e dos loaders.

```powershell
python .\tools\generate_resources.py
.\tools\test-core.ps1
.\tools\build.ps1 -Offline -Install
```

`-Install` copia os JARs para as instâncias CurseForge `21` e `26.1.2`,
desativando versões anteriores do mod. Os originais gráficos permanecem em `assets/`.

Para testes, em cada módulo com o JDK correspondente:

```powershell
.\gradlew.bat -Pverification verifyServer
```

Use diretório isolado e aceite o EULA do Minecraft nele. Para verificar a coleção
salva por uma execução anterior, acrescente `-PexpectLibrary`. Nos NeoForge, carregue
Jade e Lootr usando `-PjadeJar=C:\caminho\Jade.jar` e `-PlootrJar=C:\caminho\Lootr.jar`.
Para SCC, acrescente `-PsccJar=C:\caminho\scc.jar`.

O teste de cliente da 3.0 usa `-Pverification -PuiVerification -PtrialVerification runClient`, com um mundo
`JglGuiTest` previamente criado em `build/ui-client/saves/`. Testa aprendizagem por
fontes distintas, configuração pelo tablet, GUI, chaves e pausa por pacotes reais.
Sem `-PtrialVerification`, a suíte anterior testa busca, paginação e seleção.
Comandos, classes e loot tables
de verificação são excluídos dos JARs de distribuição.

As mudanças da 3.0.0 estão em [docs/FEATURES-3.0.0.md](docs/FEATURES-3.0.0.md).
As mudanças da 2.5.0 estão em [docs/FEATURES-2.5.0.md](docs/FEATURES-2.5.0.md).
A correção da 2.1.1 está em [docs/FIX-2.1.1.md](docs/FIX-2.1.1.md).
As funcionalidades da 2.1.0 estão em [docs/FEATURES-2.1.0.md](docs/FEATURES-2.1.0.md).
A correção anterior de receitas está em [docs/FIX-2.0.1.md](docs/FIX-2.0.1.md).
Resultados da validação inicial e limites estão em [docs/VALIDATION.md](docs/VALIDATION.md).

![Loot Generator](docs/screenshots/neoforge-26.1.2-gui.png)

![Coleção pessoal do tablet em ambiente de teste](docs/screenshots/neoforge-26.1.2-tablet.png)
