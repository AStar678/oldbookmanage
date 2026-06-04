package com.book.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.entity.Agent;
import com.book.secondhand.mapper.AgentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AgentService {

    private final AgentMapper agentMapper;

    public void add(Agent agent) {
        agentMapper.insert(agent);
    }

    public void update(Agent agent) {
        agentMapper.updateById(agent);
    }

    public void delete(Long id) {
        agentMapper.deleteById(id);
    }

    public Agent getById(Long id) {
        return agentMapper.selectById(id);
    }

    public Page<Agent> page(int current, int size, String keyword) {
        LambdaQueryWrapper<Agent> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(Agent::getName, keyword)
                    .or()
                    .like(Agent::getContact, keyword)
                    .or()
                    .like(Agent::getPhone, keyword));
        }
        wrapper.orderByDesc(Agent::getCreateTime);
        return agentMapper.selectPage(new Page<>(current, size), wrapper);
    }

    public List<Agent> listAll() {
        return agentMapper.selectList(new LambdaQueryWrapper<Agent>()
                .eq(Agent::getStatus, 1)
                .orderByDesc(Agent::getCreateTime));
    }
}
