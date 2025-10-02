package com.murex.mks.interfaces.export.bosmxmlexport.core.transformation.deliverable;

import com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface;
import com.murex.mks.interfaces.export.bosmxmlexport.core.common.PropertiesLoader;
import com.murex.mks.interfaces.export.bosmxmlexport.core.transformation.CounterpartyMapper;
import murex.connectivity.test.extension.FileResources;

import murex.connectivity.test.extension.FileResourcesExtension;
import murex.connectivity.core.configuration.Config;
import mx.system.identifier.bo.MxAlternateIdentifier;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.enterprise.inject.Produces;
import java.util.Properties;

import static murex.connectivity.test.util.FileUtil.readProperties;

public class CounterpartiesAlternateIdsInjectorForDeliverableTest {

    @RegisterExtension
    public FileResourcesExtension files = new FileResourcesExtension(); //Inject a rule helper to read file from test resources

    @Config
    @Produces
    private static final Properties configuration = readProperties("bosmxmlexport.properties");

    protected Logger log = LoggerFactory.getLogger(BosmxmlexportManagedInterface.class.getName());

    @Test
    @FileResources(files = {"testFiles/Deliverable/dlv-input.xml", "testFiles/Deliverable/dlv-output.xml"})
    public void testDeliverableInjection() throws Exception {
        CounterpartyMapper mockCtpMapper = Mockito.mock(CounterpartyMapper.class);
        MxAlternateIdentifier alternateIdentifierMock = new MxAlternateIdentifier();
        alternateIdentifierMock.setAlternateId("testAltID");
        alternateIdentifierMock.setAlternateLabel("UUID");
        log.info("Mock any MUREX ctp with alt id: testAltID");
        Mockito.when(mockCtpMapper.getCounterpartyAlternateId(null,"MUREX")).thenReturn(alternateIdentifierMock);

        String xmlFile1 = files.read(0);
        PropertiesLoader propertiesLoader = new PropertiesLoader();
        propertiesLoader.setOurparty(configuration.getProperty("bosmxmlexport.ourparty"));
        CounterpartiesAlternateIdsInjectorForDeliverable counterpartiesAlternateIdsInjectorForDeliverable = new CounterpartiesAlternateIdsInjectorForDeliverable(propertiesLoader, mockCtpMapper);
        String dlvMxml = counterpartiesAlternateIdsInjectorForDeliverable.injectPartiesAlternateIds(xmlFile1,null);
        String expectedXML = files.read(1);
        Assertions.assertEquals(expectedXML,dlvMxml);

        Mockito.reset(mockCtpMapper);
    }
}
