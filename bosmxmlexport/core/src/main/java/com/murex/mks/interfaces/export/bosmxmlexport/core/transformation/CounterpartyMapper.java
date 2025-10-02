package com.murex.mks.interfaces.export.bosmxmlexport.core.transformation;

import com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface;
import murex.connectivity.core.bo.exception.BusinessObjectNotFoundException;
import mx.system.identifier.bo.MxAlternateIdentifier;
import org.apache.camel.CamelContext;
import org.apache.camel.language.xpath.XPathBuilder;

import com.murex.connectivity.api.bo.statics.CounterpartyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;


public class CounterpartyMapper {
    @Inject
    private CounterpartyService counterpartyService;

    public static final String COUNTERPARTY_ALTERNATE_SYSTEM = "mks";
    public static final String COUNTERPARTY_ALTERNATE_TYPE = "UID";

    protected Logger log = LoggerFactory.getLogger(BosmxmlexportManagedInterface.class.getName());

    public MxAlternateIdentifier getCounterpartyAlternateId(CamelContext context, String partyName) throws BusinessObjectNotFoundException {
        log.info("Reading counterparty: " +partyName+" from counterparty service");
        String counterpartyMxml = counterpartyService.load(partyName);
        log.debug("Reading counterparty: " +partyName+" from counterparty service, with response: " + counterpartyMxml);
        String alternateId = XPathBuilder.xpath("/MxML/parties/party/businessObjectId/alternateIdentifiers/alternateIdentifier[alternateSystem='"+COUNTERPARTY_ALTERNATE_SYSTEM+"'][alternateType='"+ COUNTERPARTY_ALTERNATE_TYPE +"']/alternateId").evaluate(context, counterpartyMxml);
        String alternateLabel = XPathBuilder.xpath("/MxML/parties/party/businessObjectId/alternateIdentifiers/alternateIdentifier[alternateSystem='"+ COUNTERPARTY_ALTERNATE_SYSTEM +"'][alternateType='"+ COUNTERPARTY_ALTERNATE_TYPE +"']/alternateLabel").evaluate(context, counterpartyMxml);
        if(alternateId != null && !alternateId.isEmpty()){
            MxAlternateIdentifier mxAlternateIdentifier = new MxAlternateIdentifier();
            mxAlternateIdentifier.setAlternateId(alternateId);
            mxAlternateIdentifier.setAlternateLabel(alternateLabel);
            log.info("Counterparty: " + partyName+", returned with unique alternate id: "+mxAlternateIdentifier.getAlternateId()+", alternate system: "+ COUNTERPARTY_ALTERNATE_SYSTEM);
            return mxAlternateIdentifier;
        }
        return null;
    }
}
