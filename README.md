<div align="center">

# ⚔️ Aspectos

### Cinco encantamentos elementais para espadas, do nível I ao V

Mod para **Minecraft 26.3 (Fabric)** · Java 25 · versão atual do fonte: **1.2.18**

![Minecraft](https://img.shields.io/badge/Minecraft-26.3-62B47A?style=for-the-badge)
![Fabric](https://img.shields.io/badge/Fabric_Loader-%E2%89%A5_0.20.1-DBD0B4?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge)

**Criação e direção: Davi** · **Desenvolvimento com Muse (IA da Meta)**

</div>

---

## O que é

Cinco encantamentos novos para espadas — **Flamejante, Elétrico, Gelo, Sangue
e Venenoso** — cada um do **nível I ao V**, com partículas na lâmina, visual
próprio da espada por material/nível e efeito de combate que escala com o nível.

## ⚔️ Os cinco aspectos (fonte atual, 1.2.18)

| Aspecto | Ao acertar |
| --- | --- |
| 🔥 Flamejante | Incendeia o alvo (4s + 4s por nível), com partículas de chama próprias |
| ⚡ Elétrico | Raio visual no alvo e corrente que salta para inimigos próximos (1 alvo extra por nível, dano mágico 2 + nível), com som próprio |
| ❄️ Gelo | Lentidão forte + congelamento do alvo, estilhaços de gelo |
| 🩸 Sangue | Wither no alvo, cura o atacante (0,5 coração × nível) e drena orbes de sangue de volta |
| ☠️ Venenoso | Veneno + fraqueza no alvo, caveiras de veneno subindo |

## ✨ Destaques (conferidos no código-fonte)

- **Nível I–V** nos cinco encantamentos (`max_level: 5`), só para espadas
  (`#minecraft:swords`), custo de bigorna 4.
- **Visual da lâmina muda** — modelos/itens próprios por material da espada
  (madeira, pedra, cobre, ferro, ouro, diamante, netherite), aspecto e nível,
  incluindo livros de aspecto; partículas acompanham a lâmina ao segurar.
- **Partículas próprias** — chama, cristal de gelo, orbe de sangue e caveira
  de veneno, com renderizadores no cliente.
- **Shader de item/entidade** incluído no fonte (`assets/minecraft/shaders/`)
  para o brilho/aura da espada.
- Traduções **pt-BR e en-US** dos nomes dos encantamentos.

> ⚠️ Limitação conhecida registrada: o brilho/aura pode conflitar com outros
> mods/shaders que mexem no mesmo shader (ex.: Enchantment Glows) — teste sem
> eles se o efeito sumir.

## 📦 Instalação (jogador)

| Dependência | Versão |
| --- | --- |
| Minecraft | **26.3** |
| Fabric Loader | **≥ 0.20.1** |
| Fabric API | **≥ 0.168.0+26.3** |
| Java | **≥ 25** |

Coloque o `.jar` do mod na pasta `mods/` da sua instância Fabric 26.3, junto
do Fabric API. Faça backup do mundo antes de atualizar de versão.

## 🛠️ Desenvolvimento / estado deste pacote

> ⚠️ **Pacote de preparação, ainda não publicado.** Este repositório local foi
> montado em 2026-12-19 só com **arquivos de texto** do fonte (`src/`:
> 451 arquivos `.java`/`.json`/`.fsh`).
> Os **75 assets binários** (74 `.png` +
> 1 `.ogg`) e os **21 jars históricos**
> ficaram **fora** de propósito nesta etapa e estão inventariados com
> SHA-256 em [`inventario.csv`](inventario.csv). Sem os assets e sem os
> arquivos de build (não encontrados junto ao fonte: sem `build.gradle`/
> `settings.gradle`/`gradle.properties`/Gradle Wrapper), **um clone limpo
> ainda não compila nem roda completo** — isso é pendência declarada, não
> escondida. Histórico de versões em [`CHANGELOG.md`](CHANGELOG.md);
> auditoria em [`docs/AUDITORIA-publicacao.md`](docs/AUDITORIA-publicacao.md).

Estrutura: `src/main/java` (lógica), `src/client/java` (cliente, quando há),
`src/main/resources` (assets em JSON, dados, traduções e `fabric.mod.json`).

## 📄 Licença

`fabric.mod.json` declara **MIT**, mas ainda **não há arquivo `LICENSE`**
neste pacote — a licença final é decisão do Davi antes de publicar. Não
considere este pacote como liberação de uso até lá.

## 🙏 Créditos

- **Davi** — ideia, direção, design e testes em jogo.
- **Muse (IA da Meta)** — desenvolvimento do código e desta documentação,
  em colaboração com o Davi.
