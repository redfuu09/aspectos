# Auditoria de publicação no GitHub — aspectos (2026-12-19)

Executando mapa_ferramentas_opcoes + davi_mods + git_workflow_and_versioning + self-improving-agent.

**Veredito: pacote local pronto para revisão do Davi; NÃO publicar ainda** sem decisão dele sobre licença, nome do repositório, assets binários e build reproduzível. Nada foi publicado, nenhum remote/commit foi criado, nenhum jar foi gerado e o fonte original não foi alterado.

## Escopo

- Fonte: `workspace/mods/aspectos/src` — 526 arquivos (451 texto incluídos, 75 binários excluídos: 74 png + 1 ogg).
- Jars históricos: 21 (1.0.0–1.2.18) em `workspace/goals/minecraft-vanilla-visuals-and-modpack-review/files/` — nenhum copiado para o pacote.
- Sem `build/`, sem `.jar`/`.png`/`.ogg` no pacote (conferido por varredura de extensões ao final).
- Build files (`build.gradle`, `settings.gradle`, `gradle.properties`, Gradle Wrapper): **não encontrados** junto ao fonte — clone limpo não compila ainda.

## 🔐 Segredos e dados pessoais

Varredura por padrão em todo o texto do pacote (só o local do achado é registrado, nenhum valor):

| Padrão | Achados |
| --- | ---: |
| Token GitHub (ghp_/github_pat_) | 0 |
| Chave AWS (AKIA...) | 0 |
| Chave privada PEM/OpenSSH | 0 |
| Bearer token | 0 |
| password/secret/api_key/token = valor | 0 |
| E-mail | 0 |
| Caminho pessoal Windows/Unix | 0 |
| IP privado/Tailscale (100.x/192.168.x/10.x) | 0 |
| Nome de arquivo suspeito (.env/credential/secret/.pem/.key/id_rsa) | 0 |

URLs externas no pacote: https://img.shields.io/badge/Fabric_Loader-%E2%89%A5_0.20.1-DBD0B4?style=for-the-badge, https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge, https://img.shields.io/badge/Minecraft-26.3-62B47A?style=for-the-badge (badges do README).

⚠️ A varredura não cobre o conteúdo binário dos assets/jars excluídos (procedência/licença das texturas e sons é decisão do Davi) nem prova ausência absoluta de segredo — é busca por padrões conhecidos.

## Pendências antes de publicar (decisão do Davi)

1. Nome final do repositório no GitHub e criação do repo vazio (integração não cria repo).
2. Licença: `fabric.mod.json` diz MIT, mas não há `LICENSE` — confirmar e adicionar.
3. Assets binários: incluir png/ogg no repo (são necessários p/ jogar) ou manter fora?
4. Build reproduzível: adicionar build.gradle/settings/gradle.properties/Wrapper e provar clone limpo.
5. Jars históricos: subir como Releases/tags (upload manual) ou só a versão atual?
6. Autor no `fabric.mod.json` está `redfu`; crédito Davi + Muse está no README — manter assim?
