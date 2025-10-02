package com.murex.mks.interfaces.export.bosmxmlexport.core.transformation.contract;

import com.google.common.collect.Maps;
import com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface;
import com.murex.mks.interfaces.export.bosmxmlexport.core.common.PropertiesLoader;
import com.murex.mks.interfaces.export.bosmxmlexport.core.transformation.CounterpartyMapper;
import murex.connectivity.core.bo.exception.BusinessObjectNotFoundException;
import mx.contract.bo.MxContract;
import mx.contract.bo.MxTrade;
import mx.shared.bo.MxRoot;
import mx.statics.bo.MxTradeParty;
import mx.statics.organization.bo.MxParty;
import mx.system.identifier.bo.MxAlternateIdentifier;
import mx.system.identifier.bo.MxAlternateIdentifiers;
import org.apache.camel.CamelContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public class CounterpartiesAlternateIdsInjectorForContract{

    protected Logger log = LoggerFactory.getLogger(BosmxmlexportManagedInterface.class.getName());
    @Inject
    protected PropertiesLoader bosmxmlexportPropertiesLoader;
    @Inject
    private CounterpartyMapper counterpartyMapper;
    private JAXBContext jaxbContext;

    public CounterpartiesAlternateIdsInjectorForContract(PropertiesLoader propertiesLoader, CounterpartyMapper counterpartyMapper) throws JAXBException {
        this.bosmxmlexportPropertiesLoader = propertiesLoader;
        this.counterpartyMapper = counterpartyMapper;
        jaxbContext = JAXBContext.newInstance(MxRoot.class);
    }

    public CounterpartiesAlternateIdsInjectorForContract() throws JAXBException {
        this(new PropertiesLoader(),new CounterpartyMapper());
    }

    public String injectPartiesAlternateIds(String contractMxml, CamelContext context) throws JAXBException, BusinessObjectNotFoundException {

        MxRoot contractObject = (MxRoot) jaxbContext.createUnmarshaller().unmarshal(new StringReader(contractMxml));
        Map<String, List<String>> partiesWithAlternateIds = Maps.newHashMap();

        for(MxContract mxContract : contractObject.getContracts().getContractList()) {
            for (MxTradeParty mxContractTradeParty : mxContract.getContractHeader().getTradeParties().getTradePartyList()) {
                MxParty mxContractParty = mxContractTradeParty.getCounterparty();
                if(mxContractParty.getBusinessObjectId()==null){
                    log.warn("Multiparties list contains an empty party. Please check counterparty configuration");
                    continue;
                }
                String partyName = mxContractParty.getPartyName();
                if(partiesWithAlternateIds.containsKey(partyName)){
                    continue;
                }
                MxAlternateIdentifiers alternateIdentifiers = mxContractParty.getBusinessObjectId().getAlternateIdentifiers();
                if(alternateIdentifiers != null){
                    alternateIdentifiers.getAlternateIdentifierList().stream().filter(COUNTERPARTY_HAS_mks_ID()).findFirst()
                            .ifPresent(id -> {
                                partiesWithAlternateIds.put(partyName, Arrays.asList(id.getAlternateId(), id.getAlternateLabel()));
                            });
                }
            }
        }
        for(MxTrade mxTrade : contractObject.getTrades().getTradeList()) {
            for (MxParty mxmlTradeParty : mxTrade.getParties().getPartyList()) {
                String partyName = mxmlTradeParty.getPartyName();
                if (partyName.equalsIgnoreCase(bosmxmlexportPropertiesLoader.getOurparty())) {
                    continue;
                }

                if(!partiesWithAlternateIds.containsKey(partyName)){
                    MxAlternateIdentifier altId = counterpartyMapper.getCounterpartyAlternateId(context, partyName);
                    if(altId != null){
                        List<String> newAltId = Arrays.asList(altId.getAlternateId(), altId.getAlternateLabel());
                        partiesWithAlternateIds.put(partyName, newAltId);
                    }else{
                        log.warn("No matching Alternate ID was found for counterparty: " + partyName);
                        continue;
                    }
                }

                List<String> altId = partiesWithAlternateIds.get(partyName);
                if(altId != null){
                    mxmlTradeParty.setMefAlternateId(altId.get(0));
                    mxmlTradeParty.setMefAlternateLabel(altId.get(1));
                    mxmlTradeParty.setMefAlternateSystem(CounterpartyMapper.COUNTERPARTY_ALTERNATE_SYSTEM);
                    mxmlTradeParty.setMefAlternateType(CounterpartyMapper.COUNTERPARTY_ALTERNATE_TYPE);
                }else {
                    log.warn("No matching Alternate ID was found for counterparty: " + partyName);
                }
            }
        }
        StringWriter writer = new StringWriter();
        jaxbContext.createMarshaller().marshal(contractObject, writer);

        return writer.toString();
    }

    private static Predicate<MxAlternateIdentifier> COUNTERPARTY_HAS_mks_ID() {
        return c -> c.getAlternateSystem().equalsIgnoreCase(CounterpartyMapper.COUNTERPARTY_ALTERNATE_SYSTEM)
                && c.getAlternateType().equalsIgnoreCase(CounterpartyMapper.COUNTERPARTY_ALTERNATE_TYPE);
    }
}
