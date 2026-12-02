package perondi.BeShuffle.dtos.auth;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.Serializable;
import java.security.Principal;

/**
 * Quem está logado. Fica na sessão (por isso Serializable) e é a resposta de GET e PUT /api/me.
 * Nunca carrega a senha nem o hash. {@code admin} diz se a conta vê o painel /admin. Sessões gravadas antes de um
 * campo existir são lidas com o valor vazio (records toleram campo novo); por isso GET /api/me relê a conta no banco
 * em vez de devolver o que a sessão guardou.
 */
public record UsuarioLogado(Long id, String email, String displayName, boolean admin, String handle, String avatar)
        implements Serializable, Principal {

    /**
     * O nome do principal vai para SPRING_SESSION.PRINCIPAL_NAME, que tem 100 caracteres. Sem ser um {@link Principal}
     * o Spring usa o toString() do record, que cresce a cada campo novo e já passava de 100 com e-mail e nome comuns
     * (a sessão não era gravada e o login dava 500). O id é curto, estável e único.
     */
    @Override
    @JsonIgnore
    public String getName() {
        return String.valueOf(id);
    }
}
