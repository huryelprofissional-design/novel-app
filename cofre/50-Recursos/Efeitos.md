---
tags: [recurso, efeitos]
atualizado: 2026-11-18
---
# Efeitos de escrita (versão 2026-11-18)

Os efeitos antigos foram removidos em 2026-11-18 (ver [[Decisões]]). No mesmo dia o autor escolheu **165 efeitos novos** na página https://claude.ai/artifact/7HFqkVKJzQWRZLRz3urQaq (350 opções em 26 temas).

**Onde funcionam:** só no celular (o PC está pausado). Leitor e prévia do editor.

## Como se escreve
- `{nome: texto}` — dentro da frase vira estilo (cor, itálico, brilho); sozinho na linha (ou `— {nome: texto}`) vira efeito animado.
- `[nome | campo | campo]` — linha sozinha: janelas, fichas, barras, conversas, carimbos.
- `::nome resto` — linha sozinha: som, vibração, partículas, pausa.
- O nome aceita acento ou não. A tabela completa com todos os nomes está no [[Maestro - prompt de escrita]].

- Desde 2026-11-20 o leitor também acha `[nome | …]` no meio da linha (texto antes/depois vira parágrafo; num contador, texto curto depois vira rótulo) e separa o chat por " / ".

## Janelas de RPG e modelos (2026-11-29)
- 22 janelas novas de RPG/sistema (`FxTipo.PAINEL`, `CHEFE`, `LOG`, `SLOTS`). Cada campo vira uma linha que o app entende sozinho: "HP 80/100" = barra, "[x] tarefa" = caixa, "Rótulo: valor" = par, "FOR +2" = atributo verde, "1. Nome" = pódio, "Raridade: Lendário"/"Rank: S" = cor da raridade.
- `[sistema]`, `[alerta]`, `[status]` etc. com várias linhas assim também viram painel.
- **Editor:** botão ✦ na barra de ferramentas abre os modelos (`data/FxModelos.kt`, mais de 180, por grupo, com busca). Toque num modelo → **formulário por campos** (P4, escolhido pelo autor): cada campo é uma caixa (rótulo + valor, caixa de tarefa, ou texto com dica pelo tipo do efeito), + linha/+ barra/+ rótulo/+ tarefa, "Editar como texto"; prévia ao vivo em cima → "Inserir no texto". Código: `lerForma`/`montarForma`/`paraCampo`/`dicaCampo` em `ui/FxModelosTela.kt`. Ao criar efeito novo, pôr um modelo lá (o teste `todosOsModelosSaoEntendidos` confere).
- **Leitor tolerante** (porque a IA escreve de vários jeitos): 【Sistema】 e ［］ viram [ ]; `**[x]**` perde o negrito; `[Sistema: texto]` vale como `[Sistema | texto]`; `[Sistema] texto` põe o texto na janela; janela em várias linhas (`[Sistema]` e as linhas de baixo sem linha em branco, ou `[status | …` fechando `]` linhas depois) vira uma só (`Fx.juntarBlocos`). Apelidos: notificação, mensagem, janela, aviso, quest.
- Fotos das telas no CI: `TelasTest.efeitosModelos`, `efeitosNoLeitor`, `painelDeModelos` (branch `telas`).

## Código
- `data/Fx.kt`: catálogo (`Fx.CATALOGO`: nome → tipo + modo + rótulo), leitura da linha (`Fx.lerLinha`), texto para o Ouvir e buscas (`Fx.plano`), texto sem efeitos para resumos (`Fx.textoSimples`).
- `ui/FxTela.kt`: `FxBloco` desenha cada tipo (37 tipos: letras, frase, janela, ficha, contador, barra, chat, carimbo, partículas…). Toque no efeito repete. Com "reduzir animações" aparece já pronto.
- `ui/TelaLeitor.kt`: `Bloco.Efeito`; `estilizar` faz o `{nome: texto}` no meio da frase; no modo livro cada efeito ocupa 176 dp.
- `data/Limpeza.kt` não apaga nomes que estão no catálogo (as limpezas dos símbolos antigos continuam).
- Teste: `FxTest`.

## Para criar um efeito novo
1. Escolher um tipo existente (ou criar um em `FxTipo` + uma função em `FxTela.kt`).
2. Pôr o nome em `Fx.CATALOGO`.
3. Pôr na tabela do Maestro (`Maestro-prompt.txt` e a nota).

## Limites conhecidos
- Som: só os 5 sons do Ambiente (chuva, lareira, vento, noite, café). `::sino` é só visual e vibração.
- "Voz por personagem" (T6) já existia no Ouvir; não é um efeito novo.
