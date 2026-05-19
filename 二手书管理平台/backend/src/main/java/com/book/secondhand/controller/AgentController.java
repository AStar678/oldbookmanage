package com.book.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.common.Result;
import com.book.secondhand.entity.Agent;
import com.book.secondhand.service.AgentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
public class AgentController {

    private final AgentService agentService;

    @PostMapping
    public Result<Void> add(@RequestBody Agent agent) {
        agentService.add(agent);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Agent agent) {
        agent.setId(id);
        agentService.update(agent);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        agentService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Agent> getById(@PathVariable Long id) {
        return Result.success(agentService.getById(id));
    }

    @GetMapping("/page")
    public Result<Page<Agent>> page(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(agentService.page(current, size, keyword));
    }

    @GetMapping("/list")
    public Result<List<Agent>> listAll() {
        return Result.success(agentService.listAll());
    }
}
