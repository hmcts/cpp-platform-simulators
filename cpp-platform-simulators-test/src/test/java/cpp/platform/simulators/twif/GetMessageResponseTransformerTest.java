package cpp.platform.simulators.twif;

import uk.gov.justice.twiff.transformer.GetMessageResponseTransformer;

import java.io.IOException;
import java.net.http.HttpResponse;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static cpp.platform.simulators.util.FileUtil.deleteFiles;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static uk.gov.justice.twiff.transformer.GetMessageResponseTransformer.GET_FILE_RESPONSE_TRANSFORMER;
import static uk.gov.justice.twiff.transformer.util.GlobalConstants.TWIF_DIR;
import static uk.gov.justice.util.FileUtil.createFile;

class GetMessageResponseTransformerTest {

    private static final String TWIF_MESSAGE_FILE = "/twif/message-file";

    @RegisterExtension
    WireMockExtension wireMockRule = WireMockExtension.newInstance()
            .options(options().dynamicPort().extensions(GetMessageResponseTransformer.class))
            .build();

    @BeforeEach
    void setupTest() throws IOException {
        deleteFiles(TWIF_DIR);
        wireMockRule.stubFor(get(urlPathMatching(TWIF_MESSAGE_FILE + "/.*"))
                .willReturn(aResponse().withTransformer(GET_FILE_RESPONSE_TRANSFORMER, null, null)));
    }

    @AfterEach
    void tearDown() throws IOException {
        deleteFiles(TWIF_DIR);
    }

    @Test
    void shouldReturnTheMessageInsideTheStoredSoapEnvelope() {
        createFile(TWIF_DIR, "stored-message.xml",
                "<soapenv:Envelope><soapenv:Body><Message><![CDATA[<Case>123</Case>]]></Message></soapenv:Body></soapenv:Envelope>");

        final HttpResponse<String> response = TwifHttp.get(wireMockRule.baseUrl() + TWIF_MESSAGE_FILE + "/stored-message.xml");

        assertThat(response.statusCode(), is(200));
        assertThat(response.body(), is("<Case>123</Case>"));
    }

    @Test
    void shouldReturnBadRequestWhenTheFileDoesNotExist() {
        final HttpResponse<String> response = TwifHttp.get(wireMockRule.baseUrl() + TWIF_MESSAGE_FILE + "/missing.xml");

        assertThat(response.statusCode(), is(400));
        assertThat(response.body(), is("FileNotPresent"));
    }
}
