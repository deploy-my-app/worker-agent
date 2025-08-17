package com.deploymyapp;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FirecrackerService {

    public List<String> getVms() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getVirtualMachines'");
    }

    public boolean getVm(UUID vmId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getVirtualMachine'");
    }

    public void deleteVM(UUID vmId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteVM'");
    }

    public void createVM(VmConfiguration vm) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createVM'");
    }

}
