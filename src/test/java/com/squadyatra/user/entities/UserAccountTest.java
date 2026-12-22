package com.squadyatra.user.entities;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import com.squadyatra.user.enums.AccountStatus;
import com.squadyatra.user.enums.UserType;
import org.junit.jupiter.api.Test;

class UserAccountTest {
    @Test
    void createsActiveConsumerWithStableIdentity() {
        UUID id = UUID.randomUUID();
        UserAccount account = new UserAccount(id, "traveler@example.com", "Traveler");

        assertThat(account.getId()).isEqualTo(id);
        assertThat(account.getEmail()).isEqualTo("traveler@example.com");
        assertThat(account.getStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(account.getUserType()).isEqualTo(UserType.CONSUMER);
    }
}
