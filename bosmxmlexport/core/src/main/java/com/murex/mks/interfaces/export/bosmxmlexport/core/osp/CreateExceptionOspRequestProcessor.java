package com.murex.mks.interfaces.export.bosmxmlexport.core.osp;

import com.murex.connectivity.api.osp.InputOutput;
import com.murex.connectivity.api.osp.OspExceptionMessage;
import com.murex.connectivity.api.osp.OspExceptionMessageBuilder;
import com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.BosObject;
import com.murex.mks.interfaces.export.bosmxmlexport.core.utils.InterfaceUtils;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

import static com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface.*;
import static com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.OspMessageBuilder.PROPERTY_EXCHANGE_FIELD_ERROR_DESC_SIZE;


public class CreateExceptionOspRequestProcessor implements Processor {

    private static final int MAX_INTERNAL_ID_LENGHT = 20;
    private static final int MAX_EXTERNAL_ID_LENGHT = 40;
    protected Logger log = LoggerFactory.getLogger(BosmxmlexportManagedInterface.class.getName());

    @Override
    public void process(Exchange exchange) throws UnsupportedEncodingException {

        String exchangeId = exchange.getExchangeId();

        Exception exception = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
        String exceptionMessage = ExceptionUtils.getMessage(exception);
        String trimmedExceptionMessage = InterfaceUtils.substringLeading(exceptionMessage, PROPERTY_EXCHANGE_FIELD_ERROR_DESC_SIZE);
        String exceptionXmlBody = "<exception><message>" + exceptionMessage + "</message><stacktrace><![CDATA[" + ExceptionUtils.getStackTrace(exception) + "]]></stacktrace></exception>";

        OspExceptionMessageBuilder exceptionMessageBuilder = OspExceptionMessageBuilder.builder()
                .exceptionCode("500")
                .exceptionDescription(trimmedExceptionMessage)
                .exceptionTimestamp(System.currentTimeMillis())
                .payload(PayLoadType.EXCEPTION_STACKTRACE.getContentType(), PayLoadType.EXCEPTION_STACKTRACE.getGrammar(), InputOutput.INPUT, 1, true, exceptionXmlBody.getBytes(StandardCharsets.UTF_8));

        BosObject bosObject = exchange.getProperty(PROPERTY_BOSMXMLEXCHANGE_OBJECT, BosObject.class);

        if (bosObject != null) {

            String bosEventIdValue = bosObject.getEventId();
            String bosEventId = bosEventIdValue.substring(0, Math.min(bosEventIdValue.length(), MAX_EXTERNAL_ID_LENGHT));

            String murexIdValue = exchange.getProperty(PROPERTY_OBJECT_ID, String.class);
            String murexId = murexIdValue.substring(0, Math.min(murexIdValue.length(), MAX_INTERNAL_ID_LENGHT));

            exceptionMessageBuilder
                    .id(murexId, bosEventId,exchangeId)
                    .jobDescription(bosObject.getEventName())
                    .payload(PayLoadType.MXML.getContentType(), PayLoadType.MXML.getGrammar(), InputOutput.INPUT, 1, true, bosObject.getXmlBody().getBytes(StandardCharsets.UTF_8)).build();
        } else {

            String exchangeIdTruncated = exchangeId.substring(0, Math.min(exchangeId.length(), MAX_INTERNAL_ID_LENGHT));

            exceptionMessageBuilder
                    .id(exchangeIdTruncated, null, exchangeId)
                    .build();
        }
        OspExceptionMessage ospExceptionMessage = exceptionMessageBuilder.build();
        exchange.getIn().setBody(ospExceptionMessage);

    }
}

