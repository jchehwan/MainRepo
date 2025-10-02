package com.murex.mks.interfaces.export.bosmxmlexport.core.predicate;

import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.BosObject;
import org.apache.camel.Exchange;
import org.apache.camel.Predicate;
import org.apache.camel.language.xpath.XPathBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface.PROPERTY_BOSMXMLEXCHANGE_OBJECT;

public class DoSkipEventExport implements Predicate {
    private static final Logger log = LoggerFactory.getLogger(DoSkipEventExport.class);

    @Override
    public boolean matches(Exchange exchange) {
        BosObject bosObject = exchange.getProperty(PROPERTY_BOSMXMLEXCHANGE_OBJECT, BosObject.class);
        try (XPathBuilder builder = XPathBuilder.xpath("/MxML/contracts[1]/contract[1]/@mefClassInstanceLabel")) {
            String productRegistration = builder.evaluate(exchange.getContext(), bosObject.getXmlBody());
            return !"Bonds".equals(productRegistration);
        } catch (Exception e) {
            log.error("Error extracting product registration", e);
            throw new RuntimeException("Error extracting product registration",e);
        }
    }
}
