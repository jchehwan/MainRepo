package com.murex.mks.interfaces.export.bosmxmlexport.core.osp;

import com.murex.connectivity.api.osp.OspExceptionMessage;
import com.murex.connectivity.api.osp.OspExceptionResponse;
import com.murex.connectivity.api.osp.OspMessagePayload;
import com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface;
import com.murex.mks.interfaces.export.bosmxmlexport.core.common.PropertiesLoader;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.BosObject;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.NextAction;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.OspAction;
import com.murex.mks.interfaces.export.bosmxmlexport.core.processor.ReadBosEventProcessor;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.apache.camel.language.xpath.XPathBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;

import java.util.List;

import static com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface.*;


public class ReadOspResponseProcessor implements Processor {
    protected Logger log = LoggerFactory.getLogger(BosmxmlexportManagedInterface.class.getName());
    @Inject
    private PropertiesLoader bosmxmlexportPropertiesLoader;

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Methods
    //~ ----------------------------------------------------------------------------------------------------------------
    @Override
    public void process(Exchange exchange) {
        OspExceptionResponse response = exchange.getIn().getBody(OspExceptionResponse.class);
        OspExceptionMessage exceptionMessage = response.getExceptionMessage();
        String id = exceptionMessage.getId().getInternalId();
        exchange.setProperty(PROPERTY_OBJECT_ID, id);
        String eventId = exceptionMessage.getId().getExternalId();
        exchange.setProperty(PROPERTY_BOS_EVENT_ID, eventId);
        String exchangeId = exceptionMessage.getId().getUniqueId();
        exchange.setExchangeId(exchangeId);
        String action = response.getAction();
        if (OspAction.valueOf(action).equals(OspAction.ToPurge) || OspAction.valueOf(action).equals(OspAction.DISCARD)) {
            exchange.setProperty(NEXT_ACTION, NextAction.DISCARD);
            return;
        }

        List<OspMessagePayload> payloads = exceptionMessage.getPayloads();
        OspMessagePayload mxmlPayload = payloads.stream().filter(payload -> PayLoadType.MXML.getGrammar().equals(payload.getGrammar())).findAny().orElse(null);


        if (mxmlPayload != null) {
            String xmlBody = new String (mxmlPayload.getContent());
            // In case of retry (resend) we rebuild the BOS object
            String eventName = exceptionMessage.getJobDescription();
            exchange.setProperty(PROPERTY_EVENT_TYPE, eventName);
            String objectId = XPathBuilder.xpath(bosmxmlexportPropertiesLoader.getObjectIdPath()).evaluate(exchange.getContext(), xmlBody);
            String versionNumber = XPathBuilder.xpath(bosmxmlexportPropertiesLoader.getObjectVersionPath()).evaluate(exchange.getContext(), xmlBody);
            String familyGroupType = ReadBosEventProcessor.getFamilyGroupType(exchange,xmlBody);
            BosObject bosObject = new BosObject(exchangeId, eventId, eventName, xmlBody, objectId, versionNumber,familyGroupType);
            exchange.setProperty(PROPERTY_BOSMXMLEXCHANGE_OBJECT, bosObject);

            exchange.setProperty(NEXT_ACTION, NextAction.RETRY_BOS);
        } else {
            exchange.setProperty(NEXT_ACTION, NextAction.RETRY_ERROR);
            exchange.setProperty("nextAction", "retryError");
        }

    }
}
