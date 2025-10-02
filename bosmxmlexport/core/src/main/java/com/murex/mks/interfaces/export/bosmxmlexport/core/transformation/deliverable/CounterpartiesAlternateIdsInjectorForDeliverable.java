package com.murex.mks.interfaces.export.bosmxmlexport.core.transformation.deliverable;

import com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface;
import com.murex.mks.interfaces.export.bosmxmlexport.core.common.PropertiesLoader;
import com.murex.mks.interfaces.export.bosmxmlexport.core.transformation.CounterpartyMapper;
import murex.connectivity.core.bo.exception.BusinessObjectNotFoundException;
import mx.deliverable.bo.MxDeliverableFlow;
import mx.deliverable.bo.MxDeliverableFlowInputCondition;
import mx.deliverable.bo.MxFlowCash;
import mx.deliverable.bo.MxFlowSecurity;
import mx.shared.bo.MxRoot;
import mx.statics.organization.bo.MxParty;
import mx.system.identifier.bo.MxAlternateIdentifier;
import org.apache.camel.CamelContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import java.io.StringReader;
import java.io.StringWriter;

public class CounterpartiesAlternateIdsInjectorForDeliverable {

    protected Logger log = LoggerFactory.getLogger(BosmxmlexportManagedInterface.class.getName());
    @Inject
    protected PropertiesLoader bosmxmlexportPropertiesLoader;
    @Inject
    private CounterpartyMapper counterpartyMapper;
    private Unmarshaller unmarshaller;
    private Marshaller marshaller;

    public CounterpartiesAlternateIdsInjectorForDeliverable(PropertiesLoader propertiesLoader, CounterpartyMapper counterpartyMapper) throws JAXBException {
        this.bosmxmlexportPropertiesLoader = propertiesLoader;
        this.counterpartyMapper = counterpartyMapper;
        JAXBContext jaxbContext = JAXBContext.newInstance(MxRoot.class);
        unmarshaller = jaxbContext.createUnmarshaller();
        marshaller = jaxbContext.createMarshaller();
    }

    public CounterpartiesAlternateIdsInjectorForDeliverable() throws JAXBException {
        this(new PropertiesLoader(), new CounterpartyMapper());
    }

    public String injectPartiesAlternateIds(String contractMxml, CamelContext context) throws JAXBException, BusinessObjectNotFoundException {

        MxRoot deliverableObject = (MxRoot) unmarshaller.unmarshal(new StringReader(contractMxml));
        MxDeliverableFlow mxDeliverableFlow = deliverableObject.getDeliverableFlows().getDeliverableFlowList().get(0);

        MxDeliverableFlowInputCondition mxDeliverableFlowInputCondition = mxDeliverableFlow.getDeliverableFlowInputCondition();

        MxParty beneficiaryParty = mxDeliverableFlowInputCondition.getBeneficiaryParty();
        injectMxPartyAlternateId(context, beneficiaryParty);

        MxParty originatingParty = mxDeliverableFlowInputCondition.getOriginatingParty();
        injectMxPartyAlternateId(context, originatingParty);

        MxParty tradeParty = mxDeliverableFlowInputCondition.getTradeParty();//only used for trade deliverables
        if (tradeParty != null) {
            injectMxPartyAlternateId(context, tradeParty);
        }
        MxFlowCash flowCash = mxDeliverableFlow.getDeliverableFlowBody().getFlowCash();
        MxFlowSecurity flowSecurity = mxDeliverableFlow.getDeliverableFlowBody().getFlowSecurity();
        MxParty nettingParty = null;
        if (flowCash != null) {
            nettingParty = flowCash.getNettingParty();
        } else if (flowSecurity != null) {
            nettingParty = flowSecurity.getNettingParty();
        }
        if (nettingParty != null) {
            injectMxPartyAlternateId(context, nettingParty);
        }

        StringWriter writer = new StringWriter();
        marshaller.marshal(deliverableObject, writer);

        return writer.toString();
    }

    private void injectMxPartyAlternateId(CamelContext context, MxParty mxParty) throws BusinessObjectNotFoundException {
        MxAlternateIdentifier mxPartyAlternateIdentifier = counterpartyMapper.getCounterpartyAlternateId(context, mxParty.getPartyName());
        if (mxPartyAlternateIdentifier != null) {
            String alternateId = mxPartyAlternateIdentifier.getAlternateId();
            String alternateLabel = mxPartyAlternateIdentifier.getAlternateLabel();
            log.debug("Alternate ID lookup for: " + mxParty.getPartyName() + ", Counterparty service returned matching alternate id: " + alternateId);
            if (alternateId != null && !alternateId.isEmpty()) {
                mxParty.setMefAlternateId(alternateId);
                mxParty.setMefAlternateSystem(CounterpartyMapper.COUNTERPARTY_ALTERNATE_SYSTEM);
                mxParty.setMefAlternateType(CounterpartyMapper.COUNTERPARTY_ALTERNATE_TYPE);
                mxParty.setMefAlternateLabel(alternateLabel);
                log.debug("Alternate ID lookup for: " + mxParty.getPartyName() + ", Counterparty updated in trade parties, alternate id: " + alternateId);
            }
        }
    }
}
