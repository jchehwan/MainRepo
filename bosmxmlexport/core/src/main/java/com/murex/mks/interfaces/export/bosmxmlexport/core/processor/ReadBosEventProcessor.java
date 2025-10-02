package com.murex.mks.interfaces.export.bosmxmlexport.core.processor;

import com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface;
import com.murex.mks.interfaces.export.bosmxmlexport.core.common.PropertiesLoader;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.BosKeys;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.BosObject;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.ObjectType;
import murex.connectivity.core.broker.MxBrokerMessage;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.apache.camel.language.xpath.XPathBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.util.Map;

import static com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface.*;

public class ReadBosEventProcessor implements Processor {

    protected Logger log = LoggerFactory.getLogger(BosmxmlexportManagedInterface.class.getName());

    @Inject
    private PropertiesLoader bosmxmlexportPropertiesLoader;


    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Methods
    //~ ----------------------------------------------------------------------------------------------------------------


    @Override
    public void process(Exchange exchange) {

        MxBrokerMessage brokerMessage = exchange.getIn().getBody(MxBrokerMessage.class);
        Map<String, Object> headers = brokerMessage.getHeaders();

        log.info("New BOS message received with headers : "+ headers.toString());

        String eventId = (String) headers.get(BosKeys.eventId.name());
        exchange.setProperty(PROPERTY_BOS_EVENT_ID,eventId);
        String eventName = ObjectType.valueOf((String)headers.get(BosKeys.eventName.name())).toString();
        exchange.setProperty(PROPERTY_EVENT_TYPE, eventName);
        String xmlBody = (String) brokerMessage.getBodies().get(BosKeys.PAYLOAD.name());
        String objectId = XPathBuilder.xpath(bosmxmlexportPropertiesLoader.getObjectIdPath()).evaluate(exchange.getContext(), xmlBody);
        String versionNumber = XPathBuilder.xpath(bosmxmlexportPropertiesLoader.getObjectVersionPath()).evaluate(exchange.getContext(), xmlBody);
        String familyGroupType = null;
        Object familyGroupTypeHeader = brokerMessage.getHeaders().get(BosKeys.FamilyGroupType.name());
        if(familyGroupTypeHeader != null){
            familyGroupType = (String) familyGroupTypeHeader;
        } else {
            familyGroupType = getFamilyGroupType(exchange, xmlBody);
        }
        BosObject bosObject = new BosObject(exchange.getExchangeId(), eventId, eventName, xmlBody,objectId,versionNumber,familyGroupType);

        exchange.setProperty(PROPERTY_BOSMXMLEXCHANGE_OBJECT, bosObject);

        String ObjectId = objectId + "-" + versionNumber;
        exchange.setProperty(PROPERTY_OBJECT_ID,ObjectId);

        log.info("Processing BOS " + eventName + " message with ID " + eventId + " for "+ bosmxmlexportPropertiesLoader.getObjectType() + " with ID " + ObjectId);

    }

    public static String getFamilyGroupType(Exchange exchange, String xmlBody) {
        String family = XPathBuilder.xpath("/MxML/trades/trade/tradeHeader/tradeCategory/tradeFamily").evaluate(exchange.getContext(), xmlBody);
        String group = XPathBuilder.xpath("/MxML/trades/trade/tradeHeader/tradeCategory/tradeGroup").evaluate(exchange.getContext(), xmlBody);
        String type = XPathBuilder.xpath("/MxML/trades/trade/tradeHeader/tradeCategory/tradeType").evaluate(exchange.getContext(), xmlBody);
        String familyGroupType = family + "|" + group;
        if(!type.isBlank()){
            familyGroupType = familyGroupType.concat("|" + type);
        }
        return familyGroupType;
    }
}

