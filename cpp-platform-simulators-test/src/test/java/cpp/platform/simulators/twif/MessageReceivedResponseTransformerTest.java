package cpp.platform.simulators.twif;

import uk.gov.justice.twiff.transformer.MessageReceivedResponseTransformer;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static cpp.platform.simulators.util.FileUtil.deleteFiles;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static uk.gov.justice.twiff.transformer.MessageReceivedResponseTransformer.MESSAGE_RECEIVED_RESPONSE_TRANSFORMER;
import static uk.gov.justice.twiff.transformer.util.GlobalConstants.TWIF_DIR;

class MessageReceivedResponseTransformerTest {

    private static final String TWIF_MESSAGE_RECEIVED = "/twif/message";

    @RegisterExtension
    WireMockExtension wireMockRule = WireMockExtension.newInstance()
            .options(options().dynamicPort().extensions(MessageReceivedResponseTransformer.class))
            .build();

    @BeforeEach
    void setupTest() throws IOException {
        deleteFiles(TWIF_DIR);
        wireMockRule.stubFor(post(urlPathEqualTo(TWIF_MESSAGE_RECEIVED))
                .willReturn(aResponse().withTransformer(MESSAGE_RECEIVED_RESPONSE_TRANSFORMER, null, null)));
    }

    @AfterEach
    void tearDown() throws IOException {
        deleteFiles(TWIF_DIR);
    }

    @Test
    void shouldStoreTheMessageAndAcknowledgeItsRequestId() throws IOException {
        final String body = "<SubmitRequest><RequestID>REQ-123</RequestID><Message>payload</Message></SubmitRequest>";

        final HttpResponse<String> response = TwifHttp.postXml(wireMockRule.baseUrl() + TWIF_MESSAGE_RECEIVED, body);

        assertThat(response.statusCode(), is(200));
        assertThat(response.body(), containsString("<typ:RequestID>REQ-123</typ:RequestID>"));
        assertThat(response.body(), containsString("<typ:ResponseText>SUCCESS_1</typ:ResponseText>"));

        final List<Path> stored = storedFiles();
        assertThat(stored, hasSize(1));
        assertThat(stored.get(0).getFileName().toString(), endsWith("_REQ-123.xml"));
        assertThat(Files.readString(stored.get(0)), is(body));
    }

    private static List<Path> storedFiles() throws IOException {
        try (Stream<Path> files = Files.list(Paths.get(TWIF_DIR))) {
            return files.filter(Files::isRegularFile).toList();
        }
    }
}
