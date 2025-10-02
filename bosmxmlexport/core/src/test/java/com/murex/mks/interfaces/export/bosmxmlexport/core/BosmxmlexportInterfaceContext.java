/**
 *  Copyright Murex S.A.S., 2003-2017. All Rights Reserved.
 *
 *  This software program is proprietary and confidential to Murex S.A.S and its affiliates ("Murex") and, without limiting the generality of the foregoing reservation of rights, shall not be accessed, used, reproduced or distributed without the
 *  express prior written consent of Murex and subject to the applicable Murex licensing terms. Any modification or removal of this copyright notice is expressly prohibited.
 */
package com.murex.mks.interfaces.export.bosmxmlexport.core;

import murex.connectivity.core.component.ManagedInterfaceContext;


public class BosmxmlexportInterfaceContext implements ManagedInterfaceContext {

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Methods
    //~ ----------------------------------------------------------------------------------------------------------------

    @Override
    public String getNickname() {
        return "nickname";
    }

    @Override
    public ClassLoader getClassLoader() {
        return this.getClass().getClassLoader();
    }

    @Override
    public String getAlias() {
        return "bosmxmlexport";
    }

    @Override
    public String getCatalogAlias() {
        return "bosmxmlexport";
    }

    @Override
    public boolean hasManagedFeature(String featureUuid) {
        return false;
    }

}
