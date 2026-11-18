# Just Gash Loot 2.5.0

## Mudanças

- Delete sobre um slot de saída exclui permanentemente todo o estoque daquele
  slot, inclusive grandes contagens. A tecla é configurável em
  **Opções → Controles → Just Gash Loot**, com a configuração atual no tooltip.
  A exclusão é validada no servidor, sincronizada com os jogadores com a GUI aberta e
  salva no mundo. Upgrades, outros slots e inventário do jogador são preservados.
- Botão ON/OFF ao lado de Void, sincronizado pelo menu vanilla e validado no servidor.
  OFF preserva o ciclo parcial, os créditos, o combustível e o estoque. A pausa é
  salva junto com os dados da máquina e também suspende o envio automático ao SCC.
  Máquinas antigas começam em ON. Retirada manual e por tubos permanece disponível.
- Inventário completo do jogador na tela do Void Filter. Shift + clique esquerdo
  copia o ID do item para as regras, incluindo os slots da hotbar. O pacote envia
  apenas o número do slot; o servidor lê a pilha real, sem retirar ou mover itens.
  Duplicatas e o limite de 64 regras mantêm as mesmas validações da entrada por texto.
- Pesquisa por trechos sem ordem obrigatória: `res c` encontra `#c:ores`, quando a
  tag existe no mundo. Sem `#`, são pesquisados IDs de itens e tags; com `#`, apenas
  tags. Até oito sugestões, ordenadas pelo tamanho do ID e depois alfabeticamente.
  As regras salvas continuam sendo IDs completos, sem correspondência aproximada.
- Compatibilidade opcional com Inventory Profiles Next e Mouse Tweaks. As telas
  e o menu declaram a exclusão da automação de inventário. Hooks opcionais do IPN
  impedem a inserção de botões e os overlays de slots nas telas do mod. Fora delas,
  o IPN continua funcionando normalmente. Não há dependência obrigatória desses mods.
- Layout do filtro com inventário ao lado em telas largas e abaixo em telas estreitas,
  incluindo o tamanho lógico mínimo de 320 × 240. Textos em português e inglês.

## Implementação e limites

As assinaturas de anotações em `compat-stubs/` servem apenas à compilação e não
entram nos JARs nem no classpath de execução do ambiente de desenvolvimento.
Os hooks opcionais são mixins `@Pseudo`, carregados somente no cliente e limitados
às telas de máquina, filtro e tablet. Mods que alterem interfaces por outros meios
precisam de compatibilidade específica; não se promete bloquear qualquer mod externo.

As APIs de referência são a [exclusão de telas do IPN](https://git.ipnmod.org/InventoryProfilesNext/IPN/compare/v0.7.3...v1.1.8)
e a [anotação do Mouse Tweaks](https://github.com/YaLTeR/MouseTweaks/blob/master/src/main/java/yalter/mousetweaks/api/MouseTweaksIgnore.java).

## Validação

Os resultados desta versão ficam em `verification/results/2.5.0/`.
Os testes de servidor cobrem persistência, continuidade do ciclo, consumo pausado,
busca de tags reais, cópia de IDs do inventário, duplicatas e pacotes inválidos.
O cliente exercita os botões, os pacotes reais, os 36 slots do inventário,
buscas por trechos, retorno à máquina e os layouts em diferentes escalas.

| Ambiente | Servidor, sem mods opcionais | Cliente com IPN |
| --- | --- | --- |
| Forge 1.20.1 | 204 verificações aprovadas | IPN 1.10.20, aprovado |
| NeoForge 1.21.1 | 184 verificações aprovadas | IPN 2.2.5, aprovado |
| NeoForge 26.1.2 | 199 verificações aprovadas | IPN 2.3.8 + Mouse Tweaks 2.31, aprovado |

As 19.235 verificações de lógica também passaram. O cliente 26.1.2 repetiu a
suíte sem mods opcionais e passou. Em 1.21.1, a automação aguarda a tela de título
antes de carregar o mundo: o Quick Play pode antecipar a leitura da configuração
do IPN e provocar uma falha de inicialização circular nas classes desse mod.
Esse ajuste pertence apenas ao ambiente de verificação.
Os clientes de verificação usam volume mestre zero durante os testes automáticos.

![Filtro com inventário](screenshots/2.5.0/filter.png)

![Filtro em 320 × 240](screenshots/2.5.0/filter-compact.png)

![Máquina pausada](screenshots/2.5.0/paused.png)

![Slots apagados com a tecla configurada](screenshots/2.5.0/delete-output.png)

Os três JARs de distribuição ficam em `artifacts/`, com SHA-256 no arquivo
`artifacts/SHA256SUMS.txt`. As versões anteriores nas instâncias de teste são
preservadas com a extensão `.disabled`.
