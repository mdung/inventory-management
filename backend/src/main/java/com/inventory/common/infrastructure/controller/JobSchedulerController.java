package com.inventory.common.infrastructure.controller;

import com.inventory.common.application.service.JobSchedulerService;
import com.inventory.common.infrastructure.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.quartz.SchedulerException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
@Tag(name = "Job Scheduler", description = "APIs for managing background jobs")
public class JobSchedulerController {

    private final JobSchedulerService jobSchedulerService;

    @PostMapping("/inventory-reconciliation/schedule")
    @PreAuthorize("hasAuthority('admin:jobs:schedule')")
    @Operation(summary = "Schedule the inventory reconciliation job")
    public ResponseEntity<ApiResponse<Void>> scheduleInventoryReconciliation() throws SchedulerException {
        jobSchedulerService.scheduleInventoryReconciliation();
        return ResponseEntity.ok(ApiResponse.success(null, "Inventory reconciliation job scheduled"));
    }

    @PostMapping("/inventory-reconciliation/run-now")
    @PreAuthorize("hasAuthority('admin:jobs:run')")
    @Operation(summary = "Run the inventory reconciliation job immediately")
    public ResponseEntity<ApiResponse<Void>> runInventoryReconciliationNow() {
        jobSchedulerService.runInventoryReconciliationNow();
        return ResponseEntity.ok(ApiResponse.success(null, "Inventory reconciliation job started"));
    }

    @GetMapping("/inventory-reconciliation/next-run")
    @PreAuthorize("hasAuthority('admin:jobs:view')")
    @Operation(summary = "Get the next scheduled run time for inventory reconciliation")
    public ResponseEntity<ApiResponse<Date>> getNextInventoryReconciliationRun() throws SchedulerException {
        Date nextRun = jobSchedulerService.getNextFireTime("inventoryReconciliation", "inventory");
        return ResponseEntity.ok(ApiResponse.success(nextRun, "Next scheduled run time retrieved"));
    }

    @PostMapping("/{jobName}/pause")
    @PreAuthorize("hasAuthority('admin:jobs:manage')")
    @Operation(summary = "Pause a scheduled job")
    public ResponseEntity<ApiResponse<Void>> pauseJob(
            @PathVariable String jobName,
            @RequestParam(defaultValue = "DEFAULT") String group) throws SchedulerException {
        jobSchedulerService.pauseJob(jobName, group);
        return ResponseEntity.ok(ApiResponse.success(null, "Job paused successfully"));
    }

    @PostMapping("/{jobName}/resume")
    @PreAuthorize("hasAuthority('admin:jobs:manage')")
    @Operation(summary = "Resume a paused job")
    public ResponseEntity<ApiResponse<Void>> resumeJob(
            @PathVariable String jobName,
            @RequestParam(defaultValue = "DEFAULT") String group) throws SchedulerException {
        jobSchedulerService.resumeJob(jobName, group);
        return ResponseEntity.ok(ApiResponse.success(null, "Job resumed successfully"));
    }

    @DeleteMapping("/{jobName}")
    @PreAuthorize("hasAuthority('admin:jobs:manage')")
    @Operation(summary = "Delete a scheduled job")
    public ResponseEntity<ApiResponse<Void>> deleteJob(
            @PathVariable String jobName,
            @RequestParam(defaultValue = "DEFAULT") String group) throws SchedulerException {
        jobSchedulerService.deleteJob(jobName, group);
        return ResponseEntity.ok(ApiResponse.success(null, "Job deleted successfully"));
    }
}
