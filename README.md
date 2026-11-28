# PoliciaLadrao

Minigame de Polícia e Ladrão para **Paper 26.2**, com uma estrutura de arenas e configuração inspirada no projeto Esconde-Esconde do mesmo servidor, mas com implementação própria e mecânicas de captura, prisão e fuga.

## Release 0.2.0

A versão alvo é Paper 26.2 (`paper-api:26.2.build.135-stable`) com Java 25. O plugin usa configuração central em `config.yml` e itens separados em `items.yml`.

## Diferenças principais do Polícia e Ladrão

- Policiais recebem um arco configurável em `items.yml`, com Power IV, Flame e Infinity por padrão, além de flechas.
- Ladrões recebem uma ferramenta configurável e podem quebrar e colocar blocos durante a partida, quando habilitado em `settings`.
- Cada arena mantém um histórico dos estados originais dos blocos alterados. Ao finalizar, parar, desligar o servidor ou esvaziar a partida, o histórico é restaurado e o mundo volta ao estado anterior.
- O primeiro estado de cada bloco é salvo apenas uma vez; quebrar e recolocar o mesmo bloco não cria uma cadeia de snapshots.
- Eventos de explosão e pistão são bloqueados durante partidas para impedir alterações não rastreadas.

## Compilar e instalar

```bash
mvn clean package
```

Copie `target/policia-ladrao-0.2.0.jar` para `plugins/` e reinicie o Paper usando Java 25 ou superior. O arquivo `items.yml` será criado automaticamente na primeira inicialização.

## Arenas e comandos

- `/pl entrar [arena]`
- `/pl sair`
- `/pl status`
- `/pl arenas`
- `/pl ajuda`
- `/pl admin criararena <nome>`
- `/pl admin removerarena <nome>`
- `/pl admin setlobby <arena>`
- `/pl admin setpolicia <arena>`
- `/pl admin setladrao <arena>`
- `/pl admin setprisao <arena>`
- `/pl admin setfuga <arena>`
- `/pl admin iniciar <arena>`
- `/pl admin parar <arena>`
- `/pl admin reload`

Para configurar uma arena, use `criararena` e depois os comandos `setlobby`, `setpolicia`, `setladrao`, `setprisao` e `setfuga enquanto estiver nos locais correspondentes. A arena fica pronta quando lobby, spawns das duas equipes e prisão estiverem configurados.

## Configuração importante

```yaml
settings:
  allow-thief-block-break: true
  allow-thief-block-place: true
  restore-world-after-game: true
```

O rollback restaura blocos quebrados e blocos colocados. Alterações feitas por outros plugins no mesmo mundo durante a partida podem ser sobrescritas se ocorrerem no mesmo bloco; por isso, recomenda-se reservar o mundo da arena para o minigame.

## Permissões

`policialadrao.entrar`, `policialadrao.espectador` e `policialadrao.admin`.
