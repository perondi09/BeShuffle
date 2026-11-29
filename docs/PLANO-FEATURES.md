# Plano das próximas features

Ordem: **A Admin → B Perfil + notas meia → C Amizades → D Gosto musical → E Filmes**.
Cada fase = uma branch (`backend`/`frontend`), PR para `test`, depois `test` → `master`. Migrations Flyway novas (V5+), `ddl-auto=validate`.

## Base existente (do graphify + código)
- `users` (V2): email, password_hash, display_name, created_at. Sem papel e sem status.
- `reviews` (V3): `rating INT CHECK 1..5`, uma por (usuário, álbum do dia).
- `SecurityConfig:51`: login exigido em `/api/me`, `/api/draws/**`, `/api/reviews/**`; resto `permitAll`.
- `ReviewService` só avalia o Álbum do Dia; `SpotifyClient` é a única porta para o Spotify; `AlbumPicker`/`Estilo` decidem o sorteio.
- Frontend: `features/{auth,community,draw,session}`, `pages/ProfilePage`, rotas em `App`.

## Decisões a confirmar
| Tema | Recomendação |
|---|---|
| Nota meia | Guardar `rating_x2` (1..10) em vez de decimal; migra `rating*2`. Evita float. |
| Gosto musical | **Last.fm** (API grátis, só o usuário informar o username; top artistas/faixas). Spotify "top items" exige OAuth por usuário e o modo desenvolvimento limita a poucos usuários: fica como fase posterior. |
| Filmes | **TMDB** (grátis p/ uso não comercial, exige atribuição). API do Letterboxd é restrita; dá para importar o CSV exportado do Letterboxd depois. |
| Foto de perfil | Começar com avatares prontos (Radinho em cores). Upload real (S3 + limite de 512 KB + redimensionar) numa 2ª etapa. |
| Feed | Notas dos amigos ficam **borradas até você avaliar o álbum do dia** (sem spoiler). Ver protótipo mostrado na conversa. |

---

## Fase A: Perfil admin (começa aqui)
**Backend**
1. V5: `users.role` (`USER`/`ADMIN`, default `USER`), `banned_at`, `banned_reason`; tabela `admin_actions` (id, admin_id, action, target_user_id, detail, created_at) para auditoria.
2. Primeiro admin por `ADMIN_EMAILS` em `infra/.env` (nunca no código); promovido na inicialização. Sem tela para virar admin.
3. `SecurityConfig`: `/api/admin/**` com `hasRole("ADMIN")`; conta banida não loga (mensagem neutra) e tem as sessões Spring Session apagadas ao banir.
4. `AdminController` + `AdminService`:
   - `GET /api/admin/stats?periodo=hoje|7d|30d&area=tudo|musica|filmes`: contas novas, acessos (visitantes únicos + logados), ativos 7 d, sorteios e notas por área, banidas, conversão visitante→conta, retorno em 7 dias, celular × computador, série de 30 dias (acessos e contas novas).
   - Acessos: tabela `daily_visits` (visit_date, visitor_key = hash do cookie `bs_anon` ou id da conta, logado, area, dispositivo; PK visit_date+visitor_key+area), gravada com upsert numa chamada leve que a home já faz. Sem IP puro (reusar o hash de `IpDoVisitante`).
   - `GET /api/admin/integracoes`: status e latência de Spotify (e, nas fases D/E, Last.fm e TMDB).
   - Toda métrica e evento leva `area` (`musica` agora; `filmes` na Fase E), para o painel não depender de uma área só.
   - `GET /api/admin/users?q=&page=`: busca e lista paginada.
   - `POST /api/admin/users/{id}/ban` e `/unban` (motivo); não permite banir a si mesmo nem outro admin.
   - `GET /api/admin/reviews` + `DELETE /api/admin/reviews/{id}` (moderar comentário).
   - `POST /api/admin/daily-album/regenerate` (refaz o Álbum do Dia).
5. Testes de integração com cookie+header reais (como `AuthIntegrationTest`): 403 para USER, 401 anônimo, ban derruba sessão, auditoria gravada.

**Frontend**: rota `/admin` (lazy, guardada por `role`) com o tema **neutro de admin** (ver DESIGN-SYSTEM.md), filtros de período e de área (Tudo/Música/Filmes), cards de métricas, gráfico de acessos × contas novas, bloco "Por área", status das integrações, "De onde vêm", tabela de usuários com busca e botão banir/desbanir, lista de reviews para moderar. `UsuarioLogado` passa a trazer `role`.
**Validação**: `./mvnw clean verify` (JDK 21), `npm run lint && npm test && npm run build`.
**Extra**: reutilizar `LimitadorDeRequisicoes` nos endpoints admin.

## Fase B: Perfil editável + reviews estilo Letterboxd + meia nota
1. V6: `users.handle` (nick único, minúsculo, 3-20 chars), `avatar_key`; `reviews.rating_x2` (1..10) migrando dados; `ck` novo.
2. `PUT /api/me` (nick, display_name, avatar), validação e unicidade (409).
3. `GET /api/users/{handle}/reviews` paginado: todas as reviews, não só a do dia (capa, nota, texto, data). Perfil público com contador e média.
4. Frontend: `RatingDiscs` aceita meio disco (clique na metade esquerda), página de perfil editável, diário de reviews em grade.

## Fase C: Amizades + feed do dia
1. V7: `friendships` (requester_id, addressee_id, status `PENDING/ACCEPTED`, created_at, par único normalizado).
2. Endpoints: buscar por handle, pedir, aceitar/recusar, remover, listar.
3. `GET /api/feed?date=`: reviews dos amigos aceitos para o Álbum do Dia daquela data; contador "N de M avaliaram"; notas/texto só se o usuário já avaliou.
4. Frontend: aba "Amigos" com navegação por dia (protótipo), tela de pedidos.
5. Privacidade: só amigos veem; bloquear usuário (opcional).

## Fase D: Gosto musical e sorteio recomendado
1. `LastFmClient` (porta única, como `SpotifyClient`), chave em `infra/.env`/SSM.
2. V8: `music_profiles` (user_id, lastfm_user, top_artists JSON, atualizado_em); atualização manual + cache de 24 h.
3. `RecomendadoAlbumPicker` (implementa `AlbumPicker`): artistas top + similares → busca no Spotify. Novo estilo "Para você" no sorteio (logado).
4. Frontend: conectar Last.fm no perfil, opção no `StylePicker`.

## Fase E: Filmes
1. Seletor Música | Filmes no header; rotas `/filmes/...`.
2. `TmdbClient`; V9: `daily_movies`, `movie_reviews` (ou generalizar `reviews` com `media_type`; decidir ao começar), `watch_profiles`.
3. Filme do dia (scheduler como `DailyAlbumScheduler`), nota meia + review, sorteio com filtros (gênero, década, nota mínima) e "para você" a partir de importação CSV do Letterboxd.
4. Fichas do dia separadas por tipo (reaproveitar `DrawAllowanceService`).
5. Atribuição TMDB no rodapé.

## Riscos
| Risco | Mitigação |
|---|---|
| Migration de nota quebra dados | Migration testada com o Postgres do CI, snapshot do RDS antes do deploy |
| Admin escalar privilégio | Sem endpoint de promoção; checagem no servidor, não só no front; auditoria |
| Fotos: abuso/custo | Avatares prontos primeiro |
| Limites das APIs externas | Cache no banco, atualização manual, chaves só no SSM |
| Escopo grande | Uma fase por PR; só começa a próxima com CI verde |
