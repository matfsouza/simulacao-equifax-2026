# Simulacao Arquitetural Equifax 2026 (Java)

Esta simulacao demonstra uma proposta arquitetural moderna para o caso Equifax, com foco em isolamento, validacao, auditoria, deteccao de exfiltracao e resiliencia.

## Padroes aplicados
- `Proxy`: `ApiGatewayProxy` centraliza controle de acesso e seguranca.
- `Strategy`: politicas de limite de exfiltracao por papel.
- `Observer`: eventos de auditoria e alerta via `EventBus`.
- `Factory`: `SecurityPolicyFactory` cria regras e estrategias.
- `Singleton`: `AuditLogSingleton` mantem trilha append-only em memoria.
- `Circuit Breaker`: isolamento de falhas de dependencia de score.

## Estrutura
- `src/com/equifax/simulation/core`
- `src/com/equifax/simulation/services`
- `src/com/equifax/simulation/gateway`
- `src/com/equifax/simulation/repositories`
- `src/com/equifax/simulation/observers`
- `src/com/equifax/simulation/models`

## Compilar e executar (PowerShell)
No diretorio `simulacao-equifax-2026`:

Opcao rapida com script:
```powershell
.\scripts\run.ps1
```

Opcao manual:
```powershell
New-Item -ItemType Directory -Force out | Out-Null
$files = Get-ChildItem -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
javac -encoding UTF-8 -d out $files
java -cp out com.equifax.simulation.Main
```

## Cenarios simulados
1. Consulta valida (`200`).
2. Payload malicioso bloqueado (`403`).
3. Exfiltracao detectada e bloqueada (`429` e depois `423`).
4. Dependencia indisponivel com Circuit Breaker (`502` e depois `503`).
