package com.murex.mks.interfaces.export.bosmxmlexport.core.mock;

import murex.connectivity.container.common.lifecycle.Status;
import murex.connectivity.core.component.LifecycleManagement;

public class MockLifecycleManagement implements LifecycleManagement{

    @Override
    public void shutdown(){
        System.out.println("Shutdownhasbeencalled");
    }

    @Override
    public void suspend(){

    }

    @Override
    public void resume(){

    }

    @Override
    public Status getStatus(){
        return null;
    }
}