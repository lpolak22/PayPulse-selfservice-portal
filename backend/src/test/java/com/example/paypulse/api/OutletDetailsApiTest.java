package com.example.paypulse.api;

import com.example.paypulse.model.UserRole;
import com.example.paypulse.model.UserStatus;
import com.example.paypulse.support.ApiIntegrationTest;
import com.example.paypulse.support.MerchantFixtures;
import com.example.paypulse.support.TerminalFixtures;
import com.example.paypulse.support.UserFixtures.TestUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OutletDetailsApiTest extends ApiIntegrationTest {

    private MerchantFixtures merchants;
    private TerminalFixtures terminals;
    private long organisationId;
    private long merchantId;
    private TestUser user;

    @BeforeEach
    void setUp() {
        merchants = new MerchantFixtures(jdbc);
        terminals = new TerminalFixtures(jdbc);
        organisationId = fixtures.organisation();
        merchantId = merchants.merchant(organisationId, "Konzum");
        user = fixtures.user(organisationId, UserRole.USER, UserStatus.ACTIVE);
    }

    @Test
    void ownOutletIsReturnedWithItsMerchantAndContactDetails() throws Exception {
        String sourceId = MerchantFixtures.sourceId();
        long outletId = merchants.outlet(merchantId, "Konzum Ilica", sourceId, "Zagreb", "HOLD");
        jdbc.update("update outlet set country = 'HRV', phone = '+38511234567', email = 'ilica@konzum.hr'"
                + " where id_outlet = ?", outletId);

        performAs(user, get(url(outletId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(outletId))
                .andExpect(jsonPath("$.outletId").value(sourceId))
                .andExpect(jsonPath("$.name").value("Konzum Ilica"))
                .andExpect(jsonPath("$.address").value("Ulica 1"))
                .andExpect(jsonPath("$.city").value("Zagreb"))
                .andExpect(jsonPath("$.postalCode").value("10000"))
                .andExpect(jsonPath("$.country").value("HRV"))
                .andExpect(jsonPath("$.phone").value("+38511234567"))
                .andExpect(jsonPath("$.email").value("ilica@konzum.hr"))
                .andExpect(jsonPath("$.status").value("HOLD"))
                .andExpect(jsonPath("$.merchant.id").value(merchantId))
                .andExpect(jsonPath("$.merchant.name").value("Konzum"));
    }

    @Test
    void terminalsOfTheOutletAreListedSortedByTid() throws Exception {
        long outletId = outlet("Konzum Ilica");
        String laterTid = tid("B");
        String earlierTid = tid("A");
        long laterTerminal = terminals.terminal(outletId, laterTid, "POS", "INACTIVE");
        long earlierTerminal = terminals.terminal(outletId, earlierTid, "SoftPOS V1", "ACTIVE");

        performAs(user, get(url(outletId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.terminals", hasSize(2)))
                .andExpect(jsonPath("$.terminals[0].id").value(earlierTerminal))
                .andExpect(jsonPath("$.terminals[0].terminalId").value(earlierTid))
                .andExpect(jsonPath("$.terminals[0].type").value("SoftPOS V1"))
                .andExpect(jsonPath("$.terminals[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$.terminals[1].id").value(laterTerminal))
                .andExpect(jsonPath("$.terminals[1].terminalId").value(laterTid))
                .andExpect(jsonPath("$.terminals[1].type").value("POS"))
                .andExpect(jsonPath("$.terminals[1].status").value("INACTIVE"));
    }

    @Test
    void terminalsOfOtherOutletsAreNotListed() throws Exception {
        long outletId = outlet("Konzum Ilica");
        String tid = tid("A");
        terminals.terminal(outletId, tid, "POS", "ACTIVE");
        terminals.terminal(outlet("Konzum Savska"), tid("B"), "POS", "ACTIVE");

        performAs(user, get(url(outletId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.terminals", hasSize(1)))
                .andExpect(jsonPath("$.terminals[0].terminalId").value(tid));
    }

    @Test
    void outletWithoutTerminalsHasAnEmptyTerminalList() throws Exception {
        long outletId = outlet("Konzum Ilica");

        performAs(user, get(url(outletId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Konzum Ilica"))
                .andExpect(jsonPath("$.terminals", hasSize(0)));
    }

    @Test
    void outletOfAnotherOrganisationReturnsNotFound() throws Exception {
        long otherMerchant = merchants.merchant(fixtures.organisation(), "Strani");
        long otherOutlet = merchants.outlet(otherMerchant, "Strano mjesto", MerchantFixtures.sourceId(), "Zadar",
                "ACTIVE");

        performAs(user, get(url(otherOutlet)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.name").doesNotExist());
    }

    @Test
    void missingOutletReturnsNotFound() throws Exception {
        performAs(user, get(url(Long.MAX_VALUE)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void requestWithoutTokenIsUnauthorized() throws Exception {
        mockMvc.perform(get(url(outlet("Konzum Ilica"))))
                .andExpect(status().isUnauthorized());
    }

    private long outlet(String name) {
        return merchants.outlet(merchantId, name, MerchantFixtures.sourceId(), "Zagreb", "ACTIVE");
    }

    private static String tid(String prefix) {
        return "T" + prefix + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private static String url(long outletId) {
        return "/api/outlets/" + outletId;
    }
}
