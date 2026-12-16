package cpp.platform.simulators.dart;

import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import uk.gov.justice.darts.transformer.DartsServiceResponseTransformer;
import uk.gov.justice.services.test.utils.core.rest.RestClient;
import java.io.IOException;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static uk.gov.justice.darts.transformer.DartsServiceResponseTransformer.DARTS_SERVICE_RESPONSE_TRANSFORMER;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.xml.ws.BindingProvider;
import jakarta.ws.rs.core.Response;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.service.mojdarts.synapps.com.DARTSService;
import com.service.mojdarts.synapps.com.DARTSServicePort;
import com.synapps.moj.dfs.response.DARTSResponse;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.Test;

public class DartsServiceResponseTransformerTest {

    @RegisterExtension
    public WireMockExtension wireMockRule = WireMockExtension.newInstance().options(options()
            .dynamicPort()
            .extensions(DartsServiceResponseTransformer.class)).build();

    @BeforeEach
    public void setupTest() throws IOException {

        wireMockRule.stubFor(post(urlPathEqualTo("/DARTS"))
                .willReturn(aResponse()
                        .withTransformer(DARTS_SERVICE_RESPONSE_TRANSFORMER, null, null)
                ));
        wireMockRule.stubFor(get(urlPathEqualTo("/DARTS_WSDL"))
                .willReturn(aResponse()
                        .withTransformer(DARTS_SERVICE_RESPONSE_TRANSFORMER, null, null)
                ));
    }

    @Test
    public void shouldAddDocument() throws com.service.mojdarts.synapps.com.ServiceException {
        DARTSServicePort dartsService = new DARTSService().getDARTSServicePort();
        // The WSDL's soap:address is a fixed localhost:8888; point the client at this test's WireMock server
        ((BindingProvider) dartsService).getRequestContext()
                .put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, wireMockRule.baseUrl() + "/DARTS");
        DARTSResponse dartsResponse = dartsService.addDocument("test", "test", "test", "test");
        assertNotNull(dartsResponse);
        assertEquals("200", dartsResponse.getCode());
        assertEquals("OK", dartsResponse.getMessage());
    }

    @Test
    public void shouldReturnWsdl() {
        final RestClient restClient = new RestClient();
        String endpointAddress = wireMockRule.baseUrl() + "/DARTS_WSDL";
        Response response = restClient.query(endpointAddress, "text/xml", new MultivaluedHashMap<>());
        assertNotNull(response);
        assertThat(response.readEntity(String.class), Matchers.containsString("http://com.synapps.mojdarts.service.com"));
    }
}
