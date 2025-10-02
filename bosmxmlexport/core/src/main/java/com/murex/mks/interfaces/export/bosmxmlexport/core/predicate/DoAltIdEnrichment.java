package com.murex.mks.interfaces.export.bosmxmlexport.core.predicate;

import com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface;
import com.murex.mks.interfaces.export.bosmxmlexport.core.common.PropertiesLoader;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.BosObject;
import org.apache.camel.Exchange;
import org.apache.camel.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;

public class DoAltIdEnrichment implements Predicate {
    private static final Logger log = LoggerFactory.getLogger(DoAltIdEnrichment.class);
    @Inject
    private PropertiesLoader bosmxmlexportPropertiesLoader;
    @Override
    public boolean matches(Exchange exchange) {
        BosObject bosObject = exchange.getProperty(BosmxmlexportManagedInterface.PROPERTY_BOSMXMLEXCHANGE_OBJECT, BosObject.class);
        String familyGroupType = bosObject.getFamilyGroupType();

        String productsExcludedFromEnrichment = bosmxmlexportPropertiesLoader.getProductsExcludedFromEnrichment();
        Boolean productExcluded = isProductExcluded(familyGroupType,productsExcludedFromEnrichment);

        return bosmxmlexportPropertiesLoader.isEnableEnrichment() && !productExcluded;
    }

    private Boolean isProductExcluded(String productFamilyGroupType, String excludedFamilyGroupTypes) {
        if(excludedFamilyGroupTypes == null || excludedFamilyGroupTypes.isBlank() || productFamilyGroupType == null || productFamilyGroupType.isBlank())
            return false;
        return excludedFamilyGroupTypes.contains(productFamilyGroupType);
    }
}
