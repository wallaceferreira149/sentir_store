package dev.arcanus.api_store.legacy.comum;

import dev.arcanus.api_store.modules.auth.value_objects.Role;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.UUID;

/**
 * Injeta {@link CurrentUser} em controllers a partir do JWT autenticado.
 */
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return CurrentUser.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("Nenhum usuário autenticado no contexto.");
        }
        if (authentication.getPrincipal() instanceof Jwt jwt) {
            String loja = jwt.getClaimAsString("loja");
            return new CurrentUser(
                    UUID.fromString(jwt.getSubject()),
                    Role.valueOf(jwt.getClaimAsString("papel")),
                    loja == null || loja.isBlank() ? null : UUID.fromString(loja));
        }
        // Fallback para testes com @WithMockUser.
        Role papel = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> Role.valueOf(a.substring("ROLE_".length())))
                .findFirst()
                .orElse(Role.LOJISTA);
        return new CurrentUser(UUID.randomUUID(), papel, null);
    }
}
