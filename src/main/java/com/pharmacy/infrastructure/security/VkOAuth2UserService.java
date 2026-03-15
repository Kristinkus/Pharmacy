package com.pharmacy.infrastructure.security;

import com.pharmacy.domain.model.UserAccount;
import com.pharmacy.domain.model.UserRole;
import com.pharmacy.domain.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * OAuth2‑логика для VK: получаем профиль пользователя и
 * сопоставляем его с локальным UserAccount (создаём при необходимости).
 */
@Component
public class VkOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private static final Logger log = LoggerFactory.getLogger(VkOAuth2UserService.class);

    private final UserAccountRepository userAccountRepository;
    private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();
    private final RestTemplate restTemplate = new RestTemplate();

    public VkOAuth2UserService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        if (!"vk".equals(registrationId)) {
            return delegate.loadUser(userRequest);
        }

        String accessToken = userRequest.getAccessToken().getTokenValue();
        String userInfoEndpointUri = "https://api.vk.com/method/users.get?v=5.131&fields=photo_100&access_token=" + accessToken;

        Map<?, ?> response = restTemplate.getForObject(userInfoEndpointUri, Map.class);
        if (response == null || !response.containsKey("response")) {
            throw new OAuth2AuthenticationException("Failed to fetch VK user info");
        }

        Object items = response.get("response");
        if (!(items instanceof List<?> list) || list.isEmpty() || !(list.get(0) instanceof Map<?, ?> raw)) {
            throw new OAuth2AuthenticationException("Invalid VK user info format");
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> vkUser = (Map<String, Object>) raw;
        String id = String.valueOf(vkUser.get("id"));
        String firstName = (String) vkUser.getOrDefault("first_name", "");
        String lastName = (String) vkUser.getOrDefault("last_name", "");
        String fullName = (firstName + " " + lastName).trim();

        // В качестве email используем технический vk-id, чтобы не городить отдельную колонку
        String technicalEmail = "vk_" + id + "@vk.local";

        UserAccount account = userAccountRepository
                .findByEmailIgnoreCase(technicalEmail)
                .orElseGet(() -> {
                    UserRole roleUser = UserRole.builder()
                            .name("ROLE_USER")
                            .build();
                    UserAccount created = UserAccount.builder()
                            .email(technicalEmail)
                            .passwordHash("") // OAuth‑пользователь, пароль не храним
                            .fullName(fullName.isBlank() ? technicalEmail : fullName)
                            .enabled(true)
                            .build();
                    created.addRole(roleUser);
                    return userAccountRepository.save(created);
                });

        log.info("VK user {} mapped to local user id={}", id, account.getId());

        return new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                vkUser,
                "id"
        );
    }
}

