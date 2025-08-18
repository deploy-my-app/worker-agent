package com.deploymyapp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CloudHypervisorService {

    public void createVM(VmConfiguration vm) {
        runCommand(
            "cloud-hypervisor",
            "create",
            "--name", vm.name(),
            "--cpus", String.valueOf(vm.cpu()),
            "--memory", String.valueOf(vm.memory()),
            "--kernel", vm.os()
        );
    }

    public void modifyVM(UUID vmId, VmConfiguration vm) {
        runCommand(
            "cloud-hypervisor",
            "modify",
            "--vm-id", vmId.toString(),
            "--cpus", String.valueOf(vm.cpu()),
            "--memory", String.valueOf(vm.memory())
        );
    }

    public void deleteVM(UUID vmId) {
        runCommand("cloud-hypervisor", "delete", vmId.toString());
    }

    public boolean getVm(UUID vmId) {
        String output = runCommand("cloud-hypervisor", "status", vmId.toString());
        return output.contains("Running");
    }

    public List<String> getVms() {
        String output = runCommand("cloud-hypervisor", "list");
        return Arrays.stream(output.split("\\R"))
                     .filter(line -> !line.isBlank())
                     .toList();
    }

    private String runCommand(String... command) {
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            byte[] data = process.getInputStream().readAllBytes();
            int exit = process.waitFor();
            String output = new String(data, StandardCharsets.UTF_8);
            if (exit != 0) {
                throw new RuntimeException("Command failed: " + String.join(" ", command) + "\n" + output);
            }
            return output;
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Failed to execute command", e);
        }
    }
}
