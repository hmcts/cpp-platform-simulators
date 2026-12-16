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

import com.github.tomakehurst.wiremock.extension.ExtensionDeclarations;
import com.github.tomakehurst.wiremock.servlet.WarConfiguration;
import jakarta.servlet.ServletContext;

public class SimulatorsWarConfiguration extends WarConfiguration {

    public SimulatorsWarConfiguration(ServletContext servletContext) {
        super(servletContext);
    }

    @Override
    public ExtensionDeclarations getDeclaredExtensions() {
        final ExtensionDeclarations extensions = new ExtensionDeclarations();
        extensions.add(
                new GetMessageResponseTransformer(),
                new MessageReceivedResponseTransformer(),
                new TodaysMessageListResponseTransformer(),
                new CjseMessageReceivedResponseTransformer(),
                new CjseGetMessageByUrnAndFamilyNameResponseTransformer(),
                new CjseGetMessageByCorrelationIdResponseTransformer(),
                new CjseGetMessageByUrnAndProsecutorReferenceResponseTransformer(),
                new DartsServiceResponseTransformer(),
                new DartsServiceContextRegistryResponseTransformer(),
                new GetMessageByTransactionIdResponseTransformer(),
                new DefenseMaterialNotificationSentToCpsResponseTransformer(),
                new ApplicationNotificationSentToCpsResponseTransformer(),
                new ApplicationResultNotificationSentToCpsResponseTransformer(),
                new ApplicationRequestNotificationSentToCpsResponseTransformer(),
                new CpsTodaysMessageListResponseTransformer(),
                new CpsGetFileResponseTransformer(),
                new DcsLinkCaseAndDefendantResponseTransformer(),
                new DcsDefendantUpdateResponseTransformer(),
                new DcsDefenceRepresentationResponseTransformer(),
                new DcsMaterialUpdateResponseTransformer(),
                new GovUkNotifySendEmailResponseTransformer(),
                new GovUkNotifyGetStatusResponseTransformer(),
                new GovUkNotifySendPrecompiledLetterResponseTransformer());
        return extensions;
    }
}
