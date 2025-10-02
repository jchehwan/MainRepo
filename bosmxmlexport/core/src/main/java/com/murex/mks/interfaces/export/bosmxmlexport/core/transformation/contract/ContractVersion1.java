package com.murex.mks.interfaces.export.bosmxmlexport.core.transformation.contract;

import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.BosObject;
import org.apache.camel.Exchange;
import org.apache.camel.Predicate;
import org.apache.camel.language.xpath.XPathBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface.PROPERTY_BOSMXMLEXCHANGE_OBJECT;

public class ContractVersion1 implements Predicate {

    private static Logger log = LoggerFactory.getLogger(ContractVersion1.class);

    @Override
    public boolean matches(Exchange exchange) {
        BosObject bosObject = exchange.getProperty(PROPERTY_BOSMXMLEXCHANGE_OBJECT, BosObject.class);
        try(XPathBuilder builder = XPathBuilder.xpath("/MxML/contracts/contract/businessObjectId/versionIdentifier/versionRevision/versionNumber")) {
            int contractVersion = Integer.parseInt(builder.evaluate(exchange.getContext(), bosObject.getXmlBody()));
            return contractVersion == 1;
        }catch (Exception e){
            log.error("Error extracting contract version", e);
        }
        return false;
    }
}
