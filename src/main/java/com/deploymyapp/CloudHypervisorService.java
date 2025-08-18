package com.deploymyapp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CloudHypervisorService {

    private final Set<UUID> vms = ConcurrentHashMap.newKeySet();

    public UUID createVM(VmConfiguration vm) {
        UUID vmId = UUID.randomUUID();
        startProcess(
            "cloud-hypervisor",
            "--api-socket", socketPath(vmId),
            "--cpus", "boot=" + vm.cpu(),
            "--memory", "size=" + vm.memory() + "M",
            "--kernel", vm.os()
        );
        vms.add(vmId);
        return vmId;
    }

    public void modifyVM(UUID vmId, VmConfiguration vm) {
        runCommand(
            "ch-remote",
            "--api-socket", socketPath(vmId),
            "resize",
            "--cpus", "boot=" + vm.cpu(),
            "--memory", "size=" + vm.memory() + "M"
        );
    }

    public void deleteVM(UUID vmId) {
        String socket = socketPath(vmId);
        runCommand("ch-remote", "--api-socket", socket, "shutdown");
        runCommand("ch-remote", "--api-socket", socket, "delete");
        vms.remove(vmId);
    }

    public boolean getVm(UUID vmId) {
        String output = runCommand("ch-remote", "--api-socket", socketPath(vmId), "info");
        return output.contains("\"state\": \"Running\"");
    }

    public List<UUID> getVms() {
        return List.copyOf(vms);
    }

    private String socketPath(UUID vmId) {
        return "/tmp/ch-" + vmId + ".sock";
    }

    private void startProcess(String... command) {
        try {
            new ProcessBuilder(command).start();
        } catch (IOException e) {
            throw new RuntimeException("Failed to start command", e);
        }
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
