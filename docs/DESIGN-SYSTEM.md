# Design system do BeShuffle

Toda tela nova segue este guia. Valores vivem em `frontend/src/styles/tokens.css` (nunca valor solto em componente).
Figma: https://www.figma.com/design/qv0Fx7OKIGmsCaU2NOvY4H (páginas: Design system, Telas atuais, Protótipos novos).
Proposta original: `docs/design/index.html`.

## Ideia
Jukebox de papel cartunizada: contorno grosso escuro em tudo, sombras chapadas (sem desfoque), cores de adesivo, leve rotação em adesivos, movimento com mola.

## Tema Música (atual)
| Token | Valor | Uso |
|---|---|---|
| `--cor-lilas` | #c9b8ff | fundo das páginas (com bolinhas `--cor-lilas-escuro` 1,6px a cada 22px) |
| `--cor-tinta` | #1c1530 | texto, bordas, sombras |
| `--cor-tomate` | #ff5a36 | ação principal (Sortear), foco (contorno 3px) |
| `--cor-gema` | #ffc93c | selecionado, fichas, adesivo de destaque |
| `--cor-menta` | #3ddc97 | Spotify / ouvir, "sorteado agora", status ativo |
| `--cor-rosa` | #ff8fc7 | Entrar / criar conta, avatar, alertas leves |
| `--cor-papel` / `--cor-papel-frio` | #fff / #fbfaff | cartões / campos |
| `--cor-lilas-claro` | #f3eeff | tags, balões, fundos de linha |
| `--cor-erro` | #c8321a | só mensagens de erro |

## Tipografia
- Títulos: **Bagel Fat One** (classe `.display`), line-height 1.02. Página 38–64, seção 26–34, cartão 28.
- Texto: **Fredoka** 400/500/600. Base 17, médio 15, pequeno 14, grande 20–24 SemiBold.
- Sentence case. Textos em português, tom de amigo ("Suas fichas de hoje acabaram. Elas voltam à meia-noite.").

## Forma
- Borda 3px tinta (2,5px em tag, ficha, avatar pequeno, balão).
- Raios: 10 (tag), 14 (botão, campo), 18 (botão G, capa), 24 (cartão), 32 (palco), 999 (pílula).
- Sombras: 3px (P: botão, chip, adesivo gema), 5px (M: cartão, botão G), 8px (G: palco). Sempre baixo-direita, sem blur.
- Clique: elemento desce o tamanho da sombra e ela some (`--toque` 0.08s).
- Movimento: `--mola` / `--mola-suave`; respeitar `prefers-reduced-motion`.

## Componentes (frontend/src/components/ui e Figma)
Botão (papel, tomate, menta, rosa, gema, desativado × P/G), Adesivo, Tag, Chip (normal/ativo), Avatar, Disco de nota (cheio/meio/vazio: 5 discos = nota; meio = meia nota), Ficha + Contador de fichas, Disco de vinil, Cartão, Palco, Capa, Abas, Campo de texto, Header (visitante/logado/com Música|Filmes), Menu do celular (Sortear, Hoje, Amigos, Perfil).
Regras: um palco por página; cartões em pares ("duo") abaixo; um botão tomate por área; conteúdo bloqueado usa véu lilás 82% + cadeado gema + botão rosa.

## Tema Cinema (Filmes, Fase E)
Mesmo traço cartunizado, sala escura. Mesmas formas, bordas, sombras e fontes; troca só a paleta (criar como modo "Cinema" das mesmas variáveis, ex. `[data-tema="cinema"]`).
| Papel | Valor |
|---|---|
| Fundo (sala, com bolinhas #241632) | #140d1c + luz de projetor radial roxa no topo |
| Tinta (bordas) | #0b0710; sombras em preto |
| Palco = tela com cortinas | veludo #5b1430, cortinas listradas #c8283c/#9e1a2c nas laterais, fileira de poltronas embaixo |
| Cartões | #211329 com texto creme #fff4dc |
| Ação principal | vermelho cortina #c8283c com texto creme |
| Destaque/selecionado | pipoca #ffd23f |
| Botões claros, chips, header | creme #fff4dc |

- Mascote: **Pipoquinha**, balde de pipoca primo do Radinho (`video/src/componentes/Mascote.tsx`) e com a mesma receita: objeto com lateral mais escura (profundidade) e reflexo branco no canto; olhos ovais brancos com pupila tinta e brilho, bochechas rosa, sorriso tomate; braços e pernas de "mangueira" tinta 8px, mãos redondas gema, tênis tomate; sombra elíptica no chão; um elemento "solto" animado (Radinho: nota ♪; Pipoquinha: pipoca pulando). O painel creme do rosto é a tela do rádio e só existe no Radinho: na Pipoquinha o rosto fica direto sobre as listras, com olhos maiores (rx 17 / ry 20, contorno 4px), sobrancelhas tinta 5px que mudam com a expressão e bochechas rosa contornadas. Balde listrado vermelho #e23d3d/creme com borda vermelha no topo, pipocas creme com miolo gema; sem faixa nem plaquinha na barriga.
- Mascotes nunca mudam de traço entre os temas: mesma espessura de contorno (4–5px), mesmas proporções (viewBox 200×240), mesmas poses (feliz, acena, pensando, surpreso, comemora).
- Nota: **pipocas** no lugar dos discos (meia pipoca = meia nota).
- Fichas viram **ingressos**. Pôster 2:3 no lugar da capa quadrada.
- Header: seletor Música | Filmes (ativo em vermelho cortina) em ambos os temas.

## Tema Admin (neutro)
O admin cobre o site todo, então não usa a roupa de nenhuma área. Mesmo traço (borda 3px tinta, sombras chapadas, Bagel Fat One + Fredoka), fundo neutro #f2f0ec com bolinhas #dedad2, cartões papel.
- Cor de área só nos dados: **Música = lilás #c9b8ff**, **Filmes = vermelho cortina #c8283c** (legendas, barras, etiquetas "Música"/"Filmes" nos eventos).
- Estados: menta = ok/ativa, gema = atenção/denúncia, rosa = banida, tinta = admin.
- Filtros em pílula no topo: período (Hoje / 7 dias / 30 dias) e área (Tudo / Música / Filmes).
- Sem mascote no admin.

## Checklist para tela nova
1. Usa só tokens (`var(--…)`), nenhum hex solto.
2. Fontes Bagel Fat One (títulos) e Fredoka (texto).
3. Borda 3px + sombra chapada + raio da tabela acima.
4. Funciona em 375px (menu do celular embaixo, ações fixas acima dele).
5. Foco visível (contorno tomate), contraste ok, `aria-*` nos controles.
6. Desenhar primeiro no Figma (página Protótipos novos) reaproveitando os componentes.
