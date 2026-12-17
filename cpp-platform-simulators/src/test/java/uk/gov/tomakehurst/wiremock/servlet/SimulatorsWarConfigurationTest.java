package uk.gov.tomakehurst.wiremock.servlet;

import uk.gov.justice.cjse.transformer.CjseGetMessageByCorrelationIdResponseTransformer;
import uk.gov.justice.cjse.transformer.CjseGetMessageByUrnAndFamilyNameResponseTransformer;
import uk.gov.justice.cjse.transformer.CjseGetMessageByUrnAndProsecutorReferenceResponseTransformer;
import uk.gov.justice.cjse.transformer.CjseMessageReceivedResponseTransformer;
import uk.gov.justice.cps.ApplicationNotificationSentToCpsResponseTransformer;
import uk.gov.justice.cps.ApplicationRequestNotificationSentToCpsResponseTransformer;
import uk.gov.justice.cps.ApplicationResultNotificationSentToCpsResponseTransformer;
import uk.gov.justice.cps.CpsGetFileResponseTransformer;
import uk.gov.justice.cps.CpsTodaysMessageListResponseTransformer;
import uk.gov.justice.cps.DefenseMaterialNotificationSentToCpsResponseTransformer;
import uk.gov.justice.darts.transformer.DartsServiceContextRegistryResponseTransformer;
import uk.gov.justice.darts.transformer.DartsServiceResponseTransformer;
import uk.gov.justice.dcs.tramsformer.DcsDefenceRepresentationResponseTransformer;
import uk.gov.justice.dcs.tramsformer.DcsDefendantUpdateResponseTransformer;
import uk.gov.justice.dcs.tramsformer.DcsLinkCaseAndDefendantResponseTransformer;
import uk.gov.justice.dcs.tramsformer.DcsMaterialUpdateResponseTransformer;
import uk.gov.justice.govuknotify.GovUkNotifyGetStatusResponseTransformer;
import uk.gov.justice.govuknotify.GovUkNotifySendEmailResponseTransformer;
import uk.gov.justice.govuknotify.GovUkNotifySendPrecompiledLetterResponseTransformer;
import uk.gov.justice.twiff.transformer.GetMessageByTransactionIdResponseTransformer;
import uk.gov.justice.twiff.transformer.GetMessageResponseTransformer;
import uk.gov.justice.twiff.transformer.MessageReceivedResponseTransformer;
import uk.gov.justice.twiff.transformer.TodaysMessageListResponseTransformer;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.github.tomakehurst.wiremock.extension.Extension;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulatorsWarConfigurationTest {

    private static final List<Class<? extends Extension>> EXPECTED_TRANSFORMERS = List.of(
            GetMessageResponseTransformer.class,
            MessageReceivedResponseTransformer.class,
            TodaysMessageListResponseTransformer.class,
            CjseMessageReceivedResponseTransformer.class,
            CjseGetMessageByUrnAndFamilyNameResponseTransformer.class,
            CjseGetMessageByCorrelationIdResponseTransformer.class,
            CjseGetMessageByUrnAndProsecutorReferenceResponseTransformer.class,
            DartsServiceResponseTransformer.class,
            DartsServiceContextRegistryResponseTransformer.class,
            GetMessageByTransactionIdResponseTransformer.class,
            DefenseMaterialNotificationSentToCpsResponseTransformer.class,
            ApplicationNotificationSentToCpsResponseTransformer.class,
            ApplicationResultNotificationSentToCpsResponseTransformer.class,
            ApplicationRequestNotificationSentToCpsResponseTransformer.class,
            CpsTodaysMessageListResponseTransformer.class,
            CpsGetFileResponseTransformer.class,
            DcsLinkCaseAndDefendantResponseTransformer.class,
            DcsDefendantUpdateResponseTransformer.class,
            DcsDefenceRepresentationResponseTransformer.class,
            DcsMaterialUpdateResponseTransformer.class,
            GovUkNotifySendEmailResponseTransformer.class,
            GovUkNotifyGetStatusResponseTransformer.class,
            GovUkNotifySendPrecompiledLetterResponseTransformer.class);

    @Test
    void shouldDeclareEveryTransformerUnderItsOwnName() {
        // The ServletContext is only used for file sources and other settings, not for extensions
        final SimulatorsWarConfiguration configuration = new SimulatorsWarConfiguration(null);

        final Map<String, Extension> instances = configuration.getDeclaredExtensions().getInstances();

        // Instances are keyed by name, so two transformers sharing a name would leave fewer entries
        assertEquals(EXPECTED_TRANSFORMERS.size(), instances.size());

        final Set<Class<?>> registeredTypes = instances.values().stream()
                .map(Object::getClass)
                .collect(Collectors.toSet());
        EXPECTED_TRANSFORMERS.forEach(type ->
                assertTrue(registeredTypes.contains(type), type.getSimpleName() + " is not registered"));
        instances.forEach((name, extension) -> assertEquals(extension.getName(), name));
    }
}
