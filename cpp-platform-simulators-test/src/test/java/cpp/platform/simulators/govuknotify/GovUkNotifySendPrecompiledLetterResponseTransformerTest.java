package cpp.platform.simulators.govuknotify;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static cpp.platform.simulators.util.FileUtil.deleteFiles;
import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static jakarta.json.Json.createObjectBuilder;
import static jakarta.json.Json.createReader;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static uk.gov.justice.govuknotify.GovUkNotifyGetStatusResponseTransformer.GOV_UK_NOTIFY_GET_STATUS_RESPONSE_TRANSFORMER;
import static uk.gov.justice.govuknotify.GovUkNotifySendPrecompiledLetterResponseTransformer.GOV_UK_NOTIFY_SEND_PRECOMPILED_LETTER_RESPONSE_TRANSFORMER;

import cpp.platform.simulators.util.SimpleHttp;
import cpp.platform.simulators.util.SimpleHttp.Response;
import uk.gov.justice.govuknotify.GovUkNotifyGetStatusResponseTransformer;
import uk.gov.justice.govuknotify.GovUkNotifySendPrecompiledLetterResponseTransformer;
import uk.gov.justice.govuknotify.GovUkNotifyStore;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.Test;

public class GovUkNotifySendPrecompiledLetterResponseTransformerTest {

    private static final String LETTER_PATH = "/v2/notifications/letter";
    private static final String STATUS_PATH_REGEX = "/v2/notifications/[0-9a-fA-F-]{36}";
    private static final String NOTIFICATIONS_PATH = "/v2/notifications/";
    private static final String BEARER = "Bearer dummy.jwt.token";
    private static final String STATUS = "status";
    private static final String POSTAGE = "postage";
    private static final String ORDINARY_LETTER = "Dear recipient";
    private static final String REFERENCE = "reference";
    private static final String FIRST_CLASS = "first";
    private static final String SECOND_CLASS = "second";
    private static final String PENDING_VIRUS_CHECK = "pending-virus-check";
    private static final String ACCEPTED = "accepted";
    private static final String RECEIVED = "received";

    @RegisterExtension
    public WireMockExtension wireMockRule = WireMockExtension.newInstance().options(options().dynamicPort().extensions(
            GovUkNotifySendPrecompiledLetterResponseTransformer.class,
            GovUkNotifyGetStatusResponseTransformer.class)).build();

    @BeforeEach
    public void setUp() throws IOException {
        deleteFiles(GovUkNotifyStore.NOTIFY_DIR);
        wireMockRule.stubFor(post(urlPathEqualTo(LETTER_PATH))
                .willReturn(aResponse().withTransformer(GOV_UK_NOTIFY_SEND_PRECOMPILED_LETTER_RESPONSE_TRANSFORMER, null, null)));
        wireMockRule.stubFor(get(urlPathMatching(STATUS_PATH_REGEX))
                .willReturn(aResponse().withTransformer(GOV_UK_NOTIFY_GET_STATUS_RESPONSE_TRANSFORMER, null, null)));
    }

    @AfterEach
    public void tearDown() throws IOException {
        deleteFiles(GovUkNotifyStore.NOTIFY_DIR);
    }

    @Test
    public void shouldAcceptALetterAsSecondClassAndTakeItThroughToReceived() throws IOException {
        final String reference = UUID.randomUUID().toString();
        final Response send = SimpleHttp.post(wireMockRule.baseUrl() + LETTER_PATH, letterBody(reference, pdf(ORDINARY_LETTER), null), BEARER);

        assertThat(send.status(), is(201));
        final JsonObject created = json(send.body());
        assertThat(created.getString("id"), notNullValue());
        assertThat(created.getString(REFERENCE), is(reference));
        assertThat(created.getString(POSTAGE), is(SECOND_CLASS));

        final String notificationId = created.getString("id");
        final JsonObject firstPoll = poll(notificationId);
        assertThat(firstPoll.getString("type"), is("letter"));
        assertThat(firstPoll.getString(POSTAGE), is(SECOND_CLASS));
        assertThat(firstPoll.getString(STATUS), is(PENDING_VIRUS_CHECK));
        assertThat(poll(notificationId).getString(STATUS), is(ACCEPTED));
        assertThat(poll(notificationId).getString(STATUS), is(RECEIVED));
        assertThat(poll(notificationId).getString(STATUS), is(RECEIVED));
    }

    @Test
    public void shouldAcceptAFirstClassLetterAndReportItsPostage() throws IOException {
        final Response send = SimpleHttp.post(wireMockRule.baseUrl() + LETTER_PATH,
                letterBody(UUID.randomUUID().toString(), pdf(ORDINARY_LETTER), FIRST_CLASS), BEARER);

        assertThat(send.status(), is(201));
        assertThat(json(send.body()).getString(POSTAGE), is(FIRST_CLASS));
        assertThat(poll(json(send.body()).getString("id")).getString(POSTAGE), is(FIRST_CLASS));
    }

    @Test
    public void shouldEndTheLifecycleAtTheFailureNamedInTheLetter() throws IOException {
        final Response send = SimpleHttp.post(wireMockRule.baseUrl() + LETTER_PATH,
                letterBody(UUID.randomUUID().toString(), pdf("simulator.notify:validation-failed"), null), BEARER);
        final String notificationId = json(send.body()).getString("id");

        assertThat(poll(notificationId).getString(STATUS), is(PENDING_VIRUS_CHECK));
        assertThat(poll(notificationId).getString(STATUS), is("validation-failed"));
        assertThat(poll(notificationId).getString(STATUS), is("validation-failed"));
    }

    @Test
    public void shouldKeepALetterMarkedAcceptedAtAccepted() throws IOException {
        final Response send = SimpleHttp.post(wireMockRule.baseUrl() + LETTER_PATH,
                letterBody(UUID.randomUUID().toString(), pdf("simulator.notify:accepted"), null), BEARER);
        final String notificationId = json(send.body()).getString("id");

        assertThat(poll(notificationId).getString(STATUS), is(PENDING_VIRUS_CHECK));
        assertThat(poll(notificationId).getString(STATUS), is(ACCEPTED));
        assertThat(poll(notificationId).getString(STATUS), is(ACCEPTED));
    }

    @Test
    public void shouldEndTheLifecycleAtPermanentFailureNamedInTheLetter() throws IOException {
        assertThat(finalStatusOfALetterMarked("permanent-failure"), is("permanent-failure"));
    }

    @Test
    public void shouldEndTheLifecycleAtTechnicalFailureNamedInTheLetter() throws IOException {
        assertThat(finalStatusOfALetterMarked("technical-failure"), is("technical-failure"));
    }

    @Test
    public void shouldEndTheLifecycleAtVirusScanFailedNamedInTheLetter() throws IOException {
        assertThat(finalStatusOfALetterMarked("virus-scan-failed"), is("virus-scan-failed"));
    }

    @Test
    public void shouldAcceptEconomyPostage() throws IOException {
        final Response send = SimpleHttp.post(wireMockRule.baseUrl() + LETTER_PATH,
                letterBody(UUID.randomUUID().toString(), pdf(ORDINARY_LETTER), "economy"), BEARER);

        assertThat(send.status(), is(201));
        assertThat(json(send.body()).getString(POSTAGE), is("economy"));
    }

    @Test
    public void shouldReportSecondClassForALetterRecordedWithoutPostage() throws IOException {
        final String notificationId = UUID.randomUUID().toString();
        Files.createDirectories(Paths.get(GovUkNotifyStore.NOTIFY_DIR));
        Files.write(Paths.get(GovUkNotifyStore.NOTIFY_DIR, notificationId),
                "letter\nreceived".getBytes(StandardCharsets.UTF_8));

        final JsonObject polled = poll(notificationId);
        assertThat(polled.getString("type"), is("letter"));
        assertThat(polled.getString(STATUS), is(RECEIVED));
        assertThat(polled.getString(POSTAGE), is(SECOND_CLASS));
    }

    @Test
    public void shouldRejectALetterWithoutContentWith400() throws IOException {
        final String body = createObjectBuilder().add(REFERENCE, UUID.randomUUID().toString()).build().toString();
        final Response send = SimpleHttp.post(wireMockRule.baseUrl() + LETTER_PATH, body, BEARER);

        assertThat(send.status(), is(400));
        assertThat(validationMessage(send), is("content is a required property"));
    }

    @Test
    public void shouldRejectALetterWithoutAReferenceWith400() throws IOException {
        final Response send = SimpleHttp.post(wireMockRule.baseUrl() + LETTER_PATH, letterBody(null, pdf(ORDINARY_LETTER), null), BEARER);

        assertThat(send.status(), is(400));
        assertThat(validationMessage(send), is("reference is a required property"));
    }

    @Test
    public void shouldRejectContentThatIsNotAPdfWith400() throws IOException {
        final String notAPdf = Base64.getEncoder().encodeToString("plain text".getBytes(ISO_8859_1));
        final Response send = SimpleHttp.post(wireMockRule.baseUrl() + LETTER_PATH, letterBody(UUID.randomUUID().toString(), notAPdf, null), BEARER);

        assertThat(send.status(), is(400));
        assertThat(validationMessage(send), is("Letter content is not a valid PDF"));
    }

    @Test
    public void shouldRejectAnUnknownPostageWith400() throws IOException {
        final Response send = SimpleHttp.post(wireMockRule.baseUrl() + LETTER_PATH,
                letterBody(UUID.randomUUID().toString(), pdf(ORDINARY_LETTER), "third"), BEARER);

        assertThat(send.status(), is(400));
        assertThat(validationMessage(send), is("postage invalid. It must be either first, second or economy."));
    }

    @Test
    public void shouldRejectALetterWithNoAuthorizationHeaderWith403() throws IOException {
        final Response send = SimpleHttp.post(wireMockRule.baseUrl() + LETTER_PATH,
                letterBody(UUID.randomUUID().toString(), pdf(ORDINARY_LETTER), null), null);

        assertThat(send.status(), is(403));
        assertThat(json(send.body()).getJsonArray("errors").getJsonObject(0).getString("error"), is("AuthError"));
    }

    private String finalStatusOfALetterMarked(final String outcome) throws IOException {
        final Response send = SimpleHttp.post(wireMockRule.baseUrl() + LETTER_PATH,
                letterBody(UUID.randomUUID().toString(), pdf("simulator.notify:" + outcome), null), BEARER);
        final String notificationId = json(send.body()).getString("id");
        assertThat(poll(notificationId).getString(STATUS), is(PENDING_VIRUS_CHECK));
        return poll(notificationId).getString(STATUS);
    }

    private static String pdf(final String text) {
        final String document = "%PDF-1.4\n1 0 obj\n<< /Type /Catalog >>\nendobj\nBT (" + text + ") Tj ET\n%%EOF\n";
        return Base64.getEncoder().encodeToString(document.getBytes(ISO_8859_1));
    }

    private static String letterBody(final String reference, final String content, final String postage) {
        final JsonObjectBuilder body = createObjectBuilder().add("content", content);
        if (reference != null) {
            body.add(REFERENCE, reference);
        }
        if (postage != null) {
            body.add(POSTAGE, postage);
        }
        return body.build().toString();
    }

    private JsonObject poll(final String notificationId) throws IOException {
        final Response poll = SimpleHttp.get(wireMockRule.baseUrl() + NOTIFICATIONS_PATH + notificationId, BEARER);
        assertThat(poll.status(), is(200));
        return json(poll.body());
    }

    private static String validationMessage(final Response response) {
        final JsonObject error = json(response.body()).getJsonArray("errors").getJsonObject(0);
        assertThat(error.getString("error"), is("ValidationError"));
        return error.getString("message");
    }

    private static JsonObject json(final String body) {
        return createReader(new StringReader(body)).readObject();
    }
}
