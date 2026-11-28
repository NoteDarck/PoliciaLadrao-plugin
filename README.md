# PoliciaLadrao

Plugin Paper de minigame Polícia e Ladrão, com arquitetura modular e configuração por arena.

## Release 0.1.0 para Paper 26.2

Esta entrega implementa arenas configuráveis, filas e partidas isoladas, balanceamento automático, captura temporizada, prisão, entrada/saída e restauração do estado original do jogador. Objetivos de fuga, resgate, scoreboard e integração avançada com inventários ficam preparados para as próximas etapas.

A versão alvo é **Paper 26.2**, usando a API `26.2.build.135-stable` e **Java 25**. Paper 26.2 introduziu uma mudança de versionamento e removeu APIs anteriormente deprecated; o projeto usa apenas a API Bukkit/Paper necessária para esta primeira etapa.

## Compilar

```bash
mvn clean package
```

O arquivo gerado é `target/policia-ladrao-0.1.0.jar`.

## Comandos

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

A captura é iniciada pelo policial agachado ao interagir com um ladrão durante a partida.

## Permissões

`policialadrao.entrar`, `policialadrao.espectador` e `policialadrao.admin`.

## Configuração de uma arena

1. `/pl admin criararena cidade`
2. Posicione-se nos locais desejados e execute os comandos `setlobby`, `setpolicia`, `setladrao`, `setprisao` e `setfuga`.
3. Verifique com `/pl arenas` e permita a entrada com `/pl entrar cidade`.

O servidor precisa estar rodando Java 25 ou superior. Multiverse-Core e Multiverse-Inventories são reconhecidos como dependências opcionais; esta etapa não altera inventários de outros mundos.
