package com.lottery.api.controller;

import com.lottery.application.service.ActivityApplicationService;
import com.lottery.common.util.Result;
import com.lottery.domain.activity.model.Activity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/activity")
public class ActivityAdminController {

    private final ActivityApplicationService activityService;

    public ActivityAdminController(ActivityApplicationService activityService) {
        this.activityService = activityService;
    }

    @PostMapping
    public Result<ActivityDTO> create(@RequestBody CreateActivityRequest request) {
        var activity = activityService.createActivity(request.name(), request.startTime(), request.endTime());
        return Result.success(new ActivityDTO(activity));
    }

    @PostMapping("/{activityId}/start")
    public Result<String> start(@PathVariable String activityId) {
        activityService.startActivity(activityId);
        return Result.success("Activity started: " + activityId);
    }

    @PostMapping("/{activityId}/rules")
    public Result<String> addRule(@PathVariable String activityId, @RequestBody RuleRequest request) {
        activityService.addRule(activityId, request.ruleType(), request.params());
        return Result.success("Rule added");
    }

    @PostMapping("/{activityId}/reload")
    public Result<String> reload(@PathVariable String activityId) {
        activityService.reloadPool(activityId);
        return Result.success("Pool reloaded: " + activityId);
    }

    @GetMapping("/active")
    public Result<List<ActivityDTO>> listActive() {
        var activities = activityService.listActive();
        return Result.success(activities.stream().map(ActivityDTO::new).toList());
    }

    @GetMapping("/{activityId}")
    public Result<ActivityDTO> get(@PathVariable String activityId) {
        var activity = activityService.getActivity(activityId);
        return Result.success(new ActivityDTO(activity));
    }

    // ---- DTO ----
    public record CreateActivityRequest(String name, String startTime, String endTime) {}
    public record RuleRequest(String ruleType, String params) {}

    public record ActivityDTO(String activityId, String name, String startTime, String endTime, Integer status) {
        ActivityDTO(Activity a) {
            this(a.getActivityId(), a.getName(),
                    a.getStartTime() != null ? a.getStartTime().toString() : null,
                    a.getEndTime() != null ? a.getEndTime().toString() : null,
                    a.getStatus());
        }
    }
}