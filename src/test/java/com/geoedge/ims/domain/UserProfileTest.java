package com.geoedge.ims.domain;

import static com.geoedge.ims.domain.ClientTestSamples.*;
import static com.geoedge.ims.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.geoedge.ims.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class UserProfileTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(UserProfile.class);
        UserProfile userProfile1 = getUserProfileSample1();
        UserProfile userProfile2 = new UserProfile();
        assertThat(userProfile1).isNotEqualTo(userProfile2);

        userProfile2.setId(userProfile1.getId());
        assertThat(userProfile1).isEqualTo(userProfile2);

        userProfile2 = getUserProfileSample2();
        assertThat(userProfile1).isNotEqualTo(userProfile2);
    }

    @Test
    void clientTest() {
        UserProfile userProfile = getUserProfileRandomSampleGenerator();
        Client clientBack = getClientRandomSampleGenerator();

        userProfile.setClient(clientBack);
        assertThat(userProfile.getClient()).isEqualTo(clientBack);

        userProfile.client(null);
        assertThat(userProfile.getClient()).isNull();
    }
}
