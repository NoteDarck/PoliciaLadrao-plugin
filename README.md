# PoliciaLadrao v0.4.0

Minigame de Polícia e Ladrão para Paper 26.2, com arenas independentes, captura, prisão, fuga, objetivos e restauração do mundo.

## Funcionalidades

- Partidas simultâneas por arena com estados `WAITING`, `STARTING`, `IN_GAME`, `ENDING` e `RESETTING`.
- Balanceamento automático entre policiais e ladrões.
- Policiais recebem arco encantado e flechas configuráveis em `items.yml`.
- Ladrões recebem ferramenta e podem quebrar/colocar blocos quando permitido.
- Rollback dos blocos quebrados e colocados ao finalizar, parar, esvaziar ou desligar o servidor.
- Objetivos configuráveis por arena e área de fuga.
- Fugitivos e vitória por quantidade configurável.
- Captura temporizada e resgate temporizado de ladrões presos.
- Fuga livre por padrão: objetivos e mecanismos são caminhos alternativos, não uma lista obrigatória.
- Ladrões começam como prisioneiros e retornam à prisão após morrer.
- Policiais e ladrões têm respawn controlado durante a rodada.
- Espectadores com snapshot e restauração do estado original.
- Scoreboard individual com tempo, equipes, presos, fugitivos e objetivos.
- Limites `pos1`/`pos2` para impedir saída da arena.
- Explosões e pistões bloqueados para evitar alterações não rastreadas.
- Snapshot de inventário, armadura, posição, vida, fome, experiência e gamemode.
- Livro de estatísticas entregue somente dentro da arena e atualizado ao abrir.

## Compatibilidade e build

Paper 26.2 (`paper-api:26.2.build.135-stable`) e Java 25.

```bash
mvn clean package
```

Copie `target/policia-ladrao-0.4.0.jar` para `plugins/` e reinicie o servidor. O `items.yml` será criado automaticamente.

## Configuração da arena

```text
/pl admin criararena cidade
/pl admin setlobby cidade
/pl admin setpolicia cidade
/pl admin setladrao cidade
/pl admin setprisao cidade
/pl admin setfuga cidade
/pl admin setpos1 cidade
/pl admin setpos2 cidade
/pl admin setobjetivo1 cidade
/pl admin info cidade
```

Uma arena exige lobby, spawns de policiais/ladrões, prisão e fuga. O ponto `thief` funciona como área inicial dos prisioneiros, enquanto `prison` é o retorno de capturados ou mortos. `pos1` e `pos2` ativam o limite. Objetivos são configurados com `setobjetivo1`, `setobjetivo2` etc. Todos os pontos devem estar no mundo da arena.

Por padrão, alcançar a área de fuga é suficiente para escapar. Para transformar objetivos em pré-requisito obrigatório, altere `game.escape-requires-objectives` para `true`. O desenho recomendado é usar objetivos para abrir caminhos, portas e atalhos do mapa, mantendo outras rotas possíveis para preservar a liberdade da fuga.

## Comandos de jogador

- `/pl entrar [arena]`
- `/pl espectador <arena>`
- `/pl sair`
- `/pl status`
- `/pl estatisticas` ou `/pl livro`
- `/pl arenas`
- `/pl ajuda`

## Comandos administrativos

- `/pl admin criararena <nome>`
- `/pl admin removerarena <nome>`
- `/pl admin info <arena>`
- `/pl admin setlobby|setpolicia|setladrao|setprisao|setfuga <arena>`
- `/pl admin setpos1|setpos2 <arena>`
- `/pl admin setobjetivo1|setobjetivo2 ... <arena>`
- `/pl admin iniciar <arena>`
- `/pl admin parar <arena>`
- `/pl admin reload`

## Permissões e LuckPerms

O plugin possui as seguintes permissões:

- `policialadrao.entrar`: permite entrar nas arenas. Padrão: `true`.
- `policialadrao.espectador`: permite entrar como espectador. Padrão: `true`.
- `policialadrao.admin`: permite usar todos os comandos administrativos. Padrão: somente operadores (`op`).

Para liberar as funções de jogador para o grupo padrão usando LuckPerms:

```text
/lp group default permission set policialadrao.entrar true
/lp group default permission set policialadrao.espectador true
```

Para criar um grupo de administradores do minigame e conceder acesso às funções administrativas:

```text
/lp creategroup policialadrao-admin
/lp group policialadrao-admin permission set policialadrao.admin true
```

Para adicionar um jogador ao grupo administrativo:

```text
/lp user NICK group set policialadrao-admin
```

Para adicionar o grupo administrativo como grupo secundário, preservando o grupo principal do jogador:

```text
/lp user NICK parent add policialadrao-admin
```

Substitua `NICK` pelo nome do jogador. O grupo `policialadrao-admin` pode ser aplicado apenas aos responsáveis pelas arenas, sem conceder permissões administrativas gerais do servidor.

## Limitações importantes

O rollback captura blocos alterados por jogadores nos eventos Bukkit de quebra e colocação. Explosões e pistões são cancelados por padrão. Alterações simultâneas de outros plugins no mesmo bloco podem ser restauradas, portanto o ideal é reservar o mundo da arena para o minigame. A integração com Multiverse permanece opcional e não altera a lógica de inventários do servidor.
