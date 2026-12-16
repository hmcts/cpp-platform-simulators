package cpp.platform.simulators.twif;

import uk.gov.justice.twiff.transformer.TodaysMessageListResponseTransformer;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static com.google.common.base.Splitter.on;
import static cpp.platform.simulators.util.FileUtil.deleteFiles;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.is;
import static uk.gov.justice.twiff.transformer.TodaysMessageListResponseTransformer.TODAYS_MESSAGE_LIST_RESPONSE_TRANSFORMER;
import static uk.gov.justice.twiff.transformer.util.GlobalConstants.TWIF_DATE_FORMAT;
import static uk.gov.justice.twiff.transformer.util.GlobalConstants.TWIF_DIR;
import static uk.gov.justice.util.FileUtil.createFile;

class TodaysMessageListResponseTransformerTest {

    private static final String TWIF_MESSAGE_LIST = "/twif/message-list";

    @RegisterExtension
    WireMockExtension wireMockRule = WireMockExtension.newInstance()
            .options(options().dynamicPort().extensions(TodaysMessageListResponseTransformer.class))
            .build();

    @BeforeEach
    void setupTest() throws IOException {
        deleteFiles(TWIF_DIR);
        wireMockRule.stubFor(get(urlPathEqualTo(TWIF_MESSAGE_LIST))
                .willReturn(aResponse().withTransformer(TODAYS_MESSAGE_LIST_RESPONSE_TRANSFORMER, null, null)));
    }

    @AfterEach
    void tearDown() throws IOException {
        deleteFiles(TWIF_DIR);
    }

    @Test
    void shouldListOnlyFilesDateStampedForToday() {
        final String dateToday = new SimpleDateFormat(TWIF_DATE_FORMAT).format(new Date());
        final String dateYesterday = new SimpleDateFormat(TWIF_DATE_FORMAT)
                .format(new Date(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)));
        createFile(TWIF_DIR, dateToday + "_first.xml", "<a/>");
        createFile(TWIF_DIR, dateToday + "_second.xml", "<b/>");
        createFile(TWIF_DIR, dateYesterday + "_old.xml", "<c/>");

        final HttpResponse<String> response = TwifHttp.get(wireMockRule.baseUrl() + TWIF_MESSAGE_LIST);

        assertThat(response.statusCode(), is(200));
        final List<String> files = on(" ").trimResults().omitEmptyStrings().splitToList(response.body());
        assertThat(files, containsInAnyOrder(dateToday + "_first.xml", dateToday + "_second.xml"));
    }
}
