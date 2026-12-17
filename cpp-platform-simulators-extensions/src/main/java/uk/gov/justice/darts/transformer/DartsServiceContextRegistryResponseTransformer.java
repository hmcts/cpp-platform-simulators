package uk.gov.justice.darts.transformer;

import uk.gov.justice.darts.transformer.util.ResponseMessage;

import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.extension.ResponseDefinitionTransformerV2;
import com.github.tomakehurst.wiremock.http.Request;
import com.github.tomakehurst.wiremock.http.RequestMethod;
import com.github.tomakehurst.wiremock.http.ResponseDefinition;
import com.github.tomakehurst.wiremock.stubbing.ServeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static uk.gov.justice.util.FileUtil.getPayloadFromClassPath;


public class DartsServiceContextRegistryResponseTransformer implements ResponseDefinitionTransformerV2 {

    final static Logger LOGGER = LoggerFactory.getLogger(DartsServiceContextRegistryResponseTransformer.class);
    public static final String DARTS_SERVICE_CONTEXT_REGISTRY_RESPONSE_TRANSFORMER = "darts-service-context-registry-response-transformer";

    @Override
    public ResponseDefinition transform(final ServeEvent serveEvent) {
        final Request request = serveEvent.getRequest();
        LOGGER.info("Request received to get message : {}", request.getUrl());
        ResponseDefinition response;
        try {
            if (request.getMethod().equals(RequestMethod.GET)) {
                response = buildResponse(200, getPayloadFromClassPath("wsdl/DARTSService/ContextRegistryService.wsdl"));
            } else {
                response = buildResponse(200, ResponseMessage.REGISTER_RESPONSE_200);
            }

        } catch (RuntimeException rte) {
            LOGGER.error("Server exception {}", rte.getStackTrace());
            response = buildResponse(500, rte.getMessage());
        }
        return response;
    }

    private ResponseDefinition buildResponse(int i, String response) {
        return new ResponseDefinitionBuilder()
                .withHeader("Content-Type", "text/xml")
                .withHeader("Set-Cookie", "JSESSIONID=dcba")
                .withStatus(i)
                .withBody(response)
                .build();
    }

    @Override
    public String getName() {
        return DARTS_SERVICE_CONTEXT_REGISTRY_RESPONSE_TRANSFORMER;
    }

    @Override
    public boolean applyGlobally() {
        return false;
    }
}
