package com.murex.mks.interfaces.export.bosmxmlexport.core.mock;

import com.murex.connectivity.api.osp.OspMessageFilter;
import com.murex.connectivity.api.osp.OspService;
import murex.connectivity.core.mapping.Mapper;
import murex.connectivity.mx.mxml.exchange.OspServiceFactory;
import murex.connectivity.test.mock.MockAlternative;
import org.mockito.Mockito;

import javax.enterprise.inject.Default;
import javax.enterprise.inject.Produces;
import javax.inject.Singleton;

@Singleton
public class OspServiceMock implements OspService {
    @Produces
    @Default
    @Singleton
    @MockAlternative
    public OspService createOspServiceMock() {

        return (OspService) Mockito.mock(OspService.class);
    }
    @Override
    public void removeEntry(OspMessageFilter filter) {
        String a = "asadsads";
        a.length();

        return ;
    }
    @Override
    public void removeEntries(OspMessageFilter filter) {
    }

}
