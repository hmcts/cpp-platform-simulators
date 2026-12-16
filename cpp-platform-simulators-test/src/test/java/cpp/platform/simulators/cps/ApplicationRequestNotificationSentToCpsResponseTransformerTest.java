package cpp.platform.simulators.cps;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static cpp.platform.simulators.util.FileUtil.deleteFiles;
import static jakarta.json.Json.createObjectBuilder;
import static jakarta.json.Json.createReader;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static uk.gov.justice.cps.ApplicationRequestNotificationSentToCpsResponseTransformer.APPLICATION_REQUEST_NOTIFICATION_SENT_TO_CPS_RESPONSE_TRANSFORMER;
import static uk.gov.justice.twiff.transformer.util.GlobalConstants.CPS_DIR;

import uk.gov.justice.cps.ApplicationRequestNotificationSentToCpsResponseTransformer;
import uk.gov.justice.services.test.utils.core.rest.ResteasyClientBuilderFactory;

import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.util.UUID;

import jakarta.json.JsonObject;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericEntity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.apache.commons.io.FileUtils;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataOutput;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.Test;

public class ApplicationRequestNotificationSentToCpsResponseTransformerTest {

    private static final String CPS_NOTIFICATION_PATH = "/CP/v1/notification/appliication-request-notification";

    @RegisterExtension
    public WireMockExtension wireMockRule = WireMockExtension.newInstance().options(options().dynamicPort().extensions(ApplicationRequestNotificationSentToCpsResponseTransformer.class)).build();

    @BeforeEach
    public void setupTest() throws IOException {

        deleteFiles(CPS_DIR);
        wireMockRule.stubFor(post(urlPathEqualTo(CPS_NOTIFICATION_PATH))
                .willReturn(aResponse()
                        .withTransformer(APPLICATION_REQUEST_NOTIFICATION_SENT_TO_CPS_RESPONSE_TRANSFORMER, null, null)
                ));
    }

    @AfterEach
    public void tearDown() throws IOException {
        deleteFiles(CPS_DIR);
    }

    @Test
    public void shouldReturnValidResponseForMultipartRequest() throws IOException {
        String endpointAddress = wireMockRule.baseUrl() + CPS_NOTIFICATION_PATH;

        MultipartFormDataOutput mdo = new MultipartFormDataOutput();
        mdo.addFormData("Notification", FileUtils.openInputStream(new File("src/test/resources/sample/application-request-notification.json")),
                MediaType.APPLICATION_JSON_TYPE, "application-request-notification.json");
        final String applicationId = UUID.randomUUID().toString();
        mdo.addFormData("ApplicationId", getPayload(applicationId).toString(), MediaType.APPLICATION_JSON_TYPE);
        GenericEntity<MultipartFormDataOutput> entity = new GenericEntity<MultipartFormDataOutput>(mdo) {
        };

        final Response response = ResteasyClientBuilderFactory.clientBuilder().build().target(endpointAddress).request().post(Entity.entity(entity, MediaType.MULTIPART_FORM_DATA_TYPE));

        assertThat(response.getStatus(), is(200));
        final JsonObject responseObject = createReader(new StringReader(response.readEntity(String.class))).readObject();
        assertThat(responseObject.getString("notificationId"), notNullValue());
    }

    private JsonObject getPayload(final String applicationId) {
        final JsonObject applicationNotification = createObjectBuilder().add("appliationId", applicationId).add("fileName", "test.txt").build();
        return createObjectBuilder().add("applicationRequestNotification", applicationNotification).build();
    }

}