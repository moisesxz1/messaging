package com.messaging.app.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.messaging.app.entity.AppUser;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional(readOnly = true)
class AppUserRepositoryTest {

    @Autowired
    private AppUserRepository appUserRepository;

    @Test
    void findSubscribersWithChannels_returnsUsersSubscribedToCategoryWithPreferredChannels() {
        List<AppUser> subscribers = appUserRepository.findSubscribersWithChannels("sports");

        assertThat(subscribers)
                .extracting(AppUser::getName)
                .containsExactlyInAnyOrder("Alice Johnson", "Carol Davis");

        Map<String, Set<String>> channelCodesByUser = subscribers.stream()
                .collect(Collectors.toMap(
                        AppUser::getName,
                        user -> user.getPreferredChannels().stream()
                                .map(channel -> channel.getCode())
                                .collect(Collectors.toSet())
                ));

        assertThat(channelCodesByUser.get("Alice Johnson")).containsExactlyInAnyOrder("SMS", "EMAIL");
        assertThat(channelCodesByUser.get("Carol Davis")).containsExactlyInAnyOrder("SMS", "EMAIL", "PUSH");
    }

    @Test
    void findSubscribersWithChannels_unknownCategory_returnsEmptyList() {
        assertThat(appUserRepository.findSubscribersWithChannels("Weather")).isEmpty();
    }
}
