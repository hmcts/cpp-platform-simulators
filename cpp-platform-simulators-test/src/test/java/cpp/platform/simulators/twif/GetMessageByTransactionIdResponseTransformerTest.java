package cpp.platform.simulators.twif;

import uk.gov.justice.twiff.transformer.GetMessageByTransactionIdResponseTransformer;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static cpp.platform.simulators.util.FileUtil.deleteFiles;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static uk.gov.justice.twiff.transformer.GetMessageByTransactionIdResponseTransformer.GET_MESSAGE_BY_TRANSACTION_ID_RESPONSE_TRANSFORMER;
import static uk.gov.justice.twiff.transformer.util.GlobalConstants.CJSE_DIR;
import static uk.gov.justice.twiff.transformer.util.GlobalConstants.TWIF_DATE_FORMAT;
import static uk.gov.justice.util.FileUtil.createFile;

class GetMessageByTransactionIdResponseTransformerTest {

    private static final String TWIF_MESSAGE_BY_TRANSACTION_ID = "/twif/message";

    @RegisterExtension
    WireMockExtension wireMockRule = WireMockExtension.newInstance()
            .options(options().dynamicPort().extensions(GetMessageByTransactionIdResponseTransformer.class))
            .build();

    @BeforeEach
    void setupTest() throws IOException {
        deleteFiles(CJSE_DIR);
        wireMockRule.stubFor(get(urlPathEqualTo(TWIF_MESSAGE_BY_TRANSACTION_ID))
                .willReturn(aResponse().withTransformer(GET_MESSAGE_BY_TRANSACTION_ID_RESPONSE_TRANSFORMER, null, null)));
    }

    @AfterEach
    void tearDown() throws IOException {
        deleteFiles(CJSE_DIR);
    }

    @Test
    void shouldReturnTodaysMessageWithTheRequestedTransactionId() {
        final String dateToday = new SimpleDateFormat(TWIF_DATE_FORMAT).format(new Date());
        final String wanted = "<Envelope><ns1:TransactionId>TX-1</ns1:TransactionId></Envelope>";
        createFile(CJSE_DIR, dateToday + "_wanted.xml", wanted);
        createFile(CJSE_DIR, dateToday + "_other.xml", "<Envelope><ns1:TransactionId>TX-2</ns1:TransactionId></Envelope>");

        final HttpResponse<String> response = TwifHttp.get(endpoint("TX-1"));

        assertThat(response.statusCode(), is(200));
        assertThat(response.body(), is(wanted));
    }

    @Test
    void shouldReturnServerErrorWhenNoMessageHasTheTransactionId() {
        final String dateToday = new SimpleDateFormat(TWIF_DATE_FORMAT).format(new Date());
        createFile(CJSE_DIR, dateToday + "_other.xml", "<Envelope><ns1:TransactionId>TX-2</ns1:TransactionId></Envelope>");

        final HttpResponse<String> response = TwifHttp.get(endpoint("TX-1"));

        assertThat(response.statusCode(), is(500));
    }

    private String endpoint(final String transactionId) {
        return wireMockRule.baseUrl() + TWIF_MESSAGE_BY_TRANSACTION_ID + "?transaction_id=" + transactionId;
    }
}
