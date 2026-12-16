package cpp.platform.simulators.dart;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.hamcrest.core.StringContains.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static uk.gov.justice.darts.transformer.DartsServiceContextRegistryResponseTransformer.DARTS_SERVICE_CONTEXT_REGISTRY_RESPONSE_TRANSFORMER;
import uk.gov.justice.darts.transformer.DartsServiceContextRegistryResponseTransformer;
import uk.gov.justice.services.test.utils.core.rest.RestClient;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.Response;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.Test;

public class DartsServiceContextRegistryResponseTransformerTest {

    @RegisterExtension
    public WireMockExtension wireMockRule = WireMockExtension.newInstance().options(options()
            .dynamicPort()
            .extensions(DartsServiceContextRegistryResponseTransformer.class)).build();

    @BeforeEach
    public void setupTest() {

        wireMockRule.stubFor(post(urlPathEqualTo("/ContextRegistry"))
                .willReturn(aResponse()
                        .withTransformer(DARTS_SERVICE_CONTEXT_REGISTRY_RESPONSE_TRANSFORMER, null, null)
                ));
        wireMockRule.stubFor(get(urlPathEqualTo("/ContextRegistry_WSDL"))
                .willReturn(aResponse()
                        .withTransformer(DARTS_SERVICE_CONTEXT_REGISTRY_RESPONSE_TRANSFORMER, null, null)
                ));
    }

    @Test
    public void shouldRegister() {
        final RestClient restClient = new RestClient();
        String endpointAddress = wireMockRule.baseUrl() + "/ContextRegistry";
        Response response = restClient.postCommand(endpointAddress, "text/xml",
                "", new MultivaluedHashMap<>());
        assertNotNull(response);
        assertThat(response.readEntity(String.class),containsString("<typ:registerResponse>"));
    }

    @Test
    public void shouldReturnWsdl() {
        final RestClient restClient = new RestClient();
        String endpointAddress = wireMockRule.baseUrl() + "/ContextRegistry_WSDL";
        Response response = restClient.query(endpointAddress, "text/xml", new MultivaluedHashMap<>());
        assertNotNull(response);
        assertThat(response.readEntity(String.class), Matchers.containsString("http://services.rt.fs.documentum.emc.com"));
    }
}
