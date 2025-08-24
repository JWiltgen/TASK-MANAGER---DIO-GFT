
# Task Manager Board


[![Java](https://img.shields.io/badge/Java-17%2B-blue?logo=java)](https://adoptopenjdk.net/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0%2B-blue?logo=mysql)](https://www.mysql.com/)
[![JavaFX](https://img.shields.io/badge/JavaFX-%3E=17-blue?logo=java)](https://openjfx.io/)
[![Build](https://img.shields.io/badge/build-batch-blue)](run_javafx_ui.bat)
[![License](https://img.shields.io/github/license/JWiltgen/TASK-MANAGER---DIO-GFT)](LICENSE)
[![Issues](https://img.shields.io/github/issues/JWiltgen/TASK-MANAGER---DIO-GFT)](../../issues)
[![Forks](https://img.shields.io/github/forks/JWiltgen/TASK-MANAGER---DIO-GFT?style=social)](../../network/members)
[![Stars](https://img.shields.io/github/stars/JWiltgen/TASK-MANAGER---DIO-GFT?style=social)](../../stargazers)
[![PRs](https://img.shields.io/github/issues-pr/JWiltgen/TASK-MANAGER---DIO-GFT)](../../pulls)
[![Last Commit](https://img.shields.io/github/last-commit/JWiltgen/TASK-MANAGER---DIO-GFT)](../../commits/main)

> Gerencie boards, colunas e cards de tarefas com interface JavaFX e persistência MySQL.

## Resumo
Projeto simples de Task Board com interface gráfica (JavaFX) e banco de dados MySQL. Permite criar boards, colunas e cards, mover cards, bloquear/desbloquear/cancelar cards, tudo integrado ao banco.

## Como rodar

1. Instale o [Java 17+](https://adoptopenjdk.net/), [JavaFX](https://openjfx.io/), [MySQL](https://dev.mysql.com/downloads/installer/) e baixe o [mysql-connector-j-9.3.0.jar](https://dev.mysql.com/downloads/connector/j/).
2. Coloque o .jar do MySQL em `lib/`.
3. Execute `run_javafx_ui.bat` ou use as tasks do VS Code (`Compilar JavaFX` e `Rodar JavaFX`).
4. Configure o banco no arquivo de conexão, se necessário.

## Estrutura
- `src/` - código-fonte Java
- `lib/` - dependências (ex: mysql-connector-j-9.3.0.jar)
- `bin/` - arquivos compilados
- `run_javafx_ui.bat` - script para compilar/rodar


## Utilitários
- [VS Code Java Pack](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack)
- [MySQL Workbench](https://dev.mysql.com/downloads/workbench/)
- [OpenJFX Scene Builder](https://gluonhq.com/products/scene-builder/)
- [Shields.io Badges](https://shields.io/)
- [GitHub Actions](https://github.com/features/actions)
- [GitHub Discussions](../../discussions)

---
Projeto para fins didáticos. Sinta-se livre para contribuir!
