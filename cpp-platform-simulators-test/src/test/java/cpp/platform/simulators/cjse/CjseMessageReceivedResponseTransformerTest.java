package cpp.platform.simulators.cjse;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.junit.jupiter.api.Assertions.assertTrue;

import uk.gov.cjse.schemas.endpoint.types.ExecMode;
import uk.gov.cjse.schemas.endpoint.types.ObjectFactory;
import uk.gov.cjse.schemas.endpoint.types.SubmitRequest;
import uk.gov.cjse.schemas.endpoint.types.SubmitResponse;
import uk.gov.cjse.schemas.endpoint.wsdl.CJSEPort;
import uk.gov.justice.cjse.transformer.CjseMessageReceivedResponseTransformer;
import uk.gov.justice.services.test.utils.core.rest.RestClient;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.GregorianCalendar;

import jakarta.ws.rs.core.Response;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import javax.xml.namespace.QName;
import jakarta.xml.ws.Service;
import jakarta.xml.ws.soap.SOAPBinding;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import cpp.platform.simulators.cjse.util.CjseSimulatorTestUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.Test;

public class CjseMessageReceivedResponseTransformerTest {

    private static final QName SERVICE_NAME
            = new QName("http://schemas.cjse.gov.uk/endpoint/wsdl/", "CJSEService");
    private static final QName PORT_NAME
            = new QName("http://schemas.cjse.gov.uk/endpoint/wsdl/", "CJSEPort");

    private CjseSimulatorTestUtil cjseSimulatorTestUtil;

    @RegisterExtension
    public WireMockExtension wireMockRule = WireMockExtension.newInstance().options(options().dynamicPort().http2PlainDisabled(true).extensions(CjseMessageReceivedResponseTransformer.class)).build();

    @BeforeEach
    public void setupTest() throws IOException {

        cjseSimulatorTestUtil = new CjseSimulatorTestUtil(wireMockRule.baseUrl());
        cjseSimulatorTestUtil.deleteFiles();

        wireMockRule.stubFor(post(urlPathEqualTo("/CJSE/message"))
                .willReturn(aResponse()
                        .withTransformer(CjseMessageReceivedResponseTransformer.CJSE_MESSAGE_RECEIVED_RESPONSE_TRANSFORMER, null, null)
                ));
    }

    @AfterEach
    public void tearDown() throws IOException {
        cjseSimulatorTestUtil.deleteFiles();
    }

    @Test
    public void givenValidsoaprequesttocjsesimulatorSuccessMessagereceived() throws DatatypeConfigurationException, MalformedURLException {

        SubmitRequest submitRequest = cjseSimulatorTestUtil.createSoapRequest("REQUST_ID", TestData.XML_MESSAGE_ESCAPED);
        final SubmitResponse submitResponse = cjseSimulatorTestUtil.getWebServicePort().submit(submitRequest);
        Assertions.assertNotNull(submitResponse);
        Assertions.assertEquals(1, submitResponse.getResponseCode());
        Assertions.assertEquals("SUCCESS", submitResponse.getResponseText());
    }

    @Test
    public void givenSoapRequestWithCorrelationIdError200SimulatorShouldReturnFailureMessageWith200ResponseCode() throws DatatypeConfigurationException, MalformedURLException {

        final SubmitRequest submitRequest = createSubmitRequest("ERROR_200");
        final SubmitResponse submitResponse = cjseSimulatorTestUtil.getWebServicePort().submit(submitRequest);
        Assertions.assertNotNull(submitResponse);
        Assertions.assertEquals(200, submitResponse.getResponseCode());
        Assertions.assertEquals("ERROR", submitResponse.getResponseText());

    }

    @Test
    public void givenSoapRequestWithCorrelationIdError201SimulatorShouldReturnFailureMessageWith201ResponseCode() throws DatatypeConfigurationException, MalformedURLException {

        final SubmitRequest submitRequest = createSubmitRequest("ERROR_201");
        final SubmitResponse submitResponse = cjseSimulatorTestUtil.getWebServicePort().submit(submitRequest);
        Assertions.assertNotNull(submitResponse);
        Assertions.assertEquals(201, submitResponse.getResponseCode());
        Assertions.assertEquals("TEMPORARY PROBLEM", submitResponse.getResponseText());
    }

    @Test
    public void givenSoapRequestWithCorrelationIdError202SimulatorShouldReturnFailureMessageWith202ResponseCode() throws DatatypeConfigurationException, MalformedURLException {

        final SubmitRequest submitRequest = createSubmitRequest("ERROR_202");
        final SubmitResponse submitResponse = cjseSimulatorTestUtil.getWebServicePort().submit(submitRequest);
        Assertions.assertNotNull(submitResponse);
        Assertions.assertEquals(202, submitResponse.getResponseCode());
        Assertions.assertEquals("SERVER FAILURE", submitResponse.getResponseText());
    }

    @Test
    public void givenSoapRequestWithCorrelationIdError300SimulatorShouldReturnFailureMessageWith300ResponseCode() throws DatatypeConfigurationException, MalformedURLException {

        final SubmitRequest submitRequest = createSubmitRequest("ERROR_300");
        final SubmitResponse submitResponse = cjseSimulatorTestUtil.getWebServicePort().submit(submitRequest);
        Assertions.assertNotNull(submitResponse);
        Assertions.assertEquals(300, submitResponse.getResponseCode());
        Assertions.assertEquals("FATAL ERROR", submitResponse.getResponseText());
    }

    @Test
    public void givenSoapRequestWithCorrelationIdError304SimulatorShouldReturnFailureMessageWith304ResponseCode() throws DatatypeConfigurationException, MalformedURLException {

        final SubmitRequest submitRequest = createSubmitRequest("ERROR_304");
        final SubmitResponse submitResponse = cjseSimulatorTestUtil.getWebServicePort().submit(submitRequest);
        Assertions.assertNotNull(submitResponse);
        Assertions.assertEquals(304, submitResponse.getResponseCode());
        Assertions.assertEquals("WRONG SOURCE", submitResponse.getResponseText());
    }

    @Test
    public void givenSoapRequestWithCorrelationIdError305SimulatorShouldReturnFailureMessageWith305ResponseCode() throws DatatypeConfigurationException, MalformedURLException {

        final SubmitRequest submitRequest = createSubmitRequest("ERROR_305");
        final SubmitResponse submitResponse = cjseSimulatorTestUtil.getWebServicePort().submit(submitRequest);
        Assertions.assertNotNull(submitResponse);
        Assertions.assertEquals(305, submitResponse.getResponseCode());
        Assertions.assertEquals("WRONG DESTINATION", submitResponse.getResponseText());
    }

    @Test
    public void givenSoapRequestWithCorrelationIdError306SimulatorShouldReturnFailureMessageWith306ResponseCode() throws DatatypeConfigurationException, MalformedURLException {

        final SubmitRequest submitRequest = createSubmitRequest("ERROR_306");
        final SubmitResponse submitResponse = cjseSimulatorTestUtil.getWebServicePort().submit(submitRequest);
        Assertions.assertNotNull(submitResponse);
        Assertions.assertEquals(306, submitResponse.getResponseCode());
        Assertions.assertEquals("INVALID REQUEST ID", submitResponse.getResponseText());
    }

    @Test
    public void givenSoapRequestWithCorrelationIdError307SimulatorShouldReturnFailureMessageWith307ResponseCode() throws DatatypeConfigurationException, MalformedURLException {

        final SubmitRequest submitRequest = createSubmitRequest("ERROR_307");
        final SubmitResponse submitResponse = cjseSimulatorTestUtil.getWebServicePort().submit(submitRequest);
        Assertions.assertNotNull(submitResponse);
        Assertions.assertEquals(307, submitResponse.getResponseCode());
        Assertions.assertEquals("MODE ERROR", submitResponse.getResponseText());
    }

    private SubmitRequest createSubmitRequest(String correlationId) throws DatatypeConfigurationException {

        String newCorrleationIdTag = new StringBuilder("<CorrelationID>").append(correlationId).append("</CorrelationID>").toString();
        final String messageBody = TestData.XML_MESSAGE_UNESCAPED.replace("<CorrelationID>REQLUEST_AID</CorrelationID>", newCorrleationIdTag);
        SubmitRequest submitRequest = cjseSimulatorTestUtil.createSoapRequest("REQUEST_ID", messageBody);
        return submitRequest;
    }

    @Test
    public void testBasicWireMockSetup() {

        wireMockRule.stubFor(get(urlPathEqualTo("/some/message"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "text/plain")
                        .withBody("Hello world!")
                ));
        String endpointAddress = wireMockRule.baseUrl() + "/some/message";
        final RestClient restClient = new RestClient();
        Response response = restClient.query(endpointAddress, "text/xml");
        final String entity = response.readEntity(String.class);

        Assertions.assertNotNull(response);
        assertTrue(entity.equalsIgnoreCase("Hello world!"));
    }

    private XMLGregorianCalendar getTimestamp() throws DatatypeConfigurationException {
        final GregorianCalendar now = new GregorianCalendar();
        return DatatypeFactory.newInstance().newXMLGregorianCalendar(now);
    }

}
