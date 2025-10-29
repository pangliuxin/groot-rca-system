package com.groot.service;

import com.groot.model.ServiceDependency;
import com.groot.repository.ServiceDependencyRepository;
import com.groot.repository.ServiceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * 服务依赖关系服务
 */
@org.springframework.stereotype.Service
@Transactional
public class ServiceDependencyService {

    private static final Logger logger = LoggerFactory.getLogger(ServiceDependencyService.class);

    @Autowired
    private ServiceDependencyRepository serviceDependencyRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    /**
     * 获取服务的上游依赖
     */
    public List<ServiceDependency> getUpstreamDependencies(String serviceName) {
        return serviceDependencyRepository.findUpstreamDependencies(serviceName);
    }

    /**
     * 获取服务的下游依赖
     */
    public List<ServiceDependency> getDownstreamDependencies(String serviceName) {
        return serviceDependencyRepository.findDownstreamDependencies(serviceName);
    }

    /**
     * 获取所有依赖关系
     */
    public List<ServiceDependency> getAllDependencies() {
        return serviceDependencyRepository.findAll();
    }

    /**
     * 创建依赖关系
     */
    public ServiceDependency createDependency(String sourceServiceName, String targetServiceName, 
                                            String dependencyType, BigDecimal weight) {
        Optional<com.groot.model.Service> sourceService = serviceRepository.findByServiceName(sourceServiceName);
        Optional<com.groot.model.Service> targetService = serviceRepository.findByServiceName(targetServiceName);

        if (!sourceService.isPresent()) {
            throw new IllegalArgumentException("源服务不存在: " + sourceServiceName);
        }

        if (!targetService.isPresent()) {
            throw new IllegalArgumentException("目标服务不存在: " + targetServiceName);
        }

        ServiceDependency dependency = new ServiceDependency(
            sourceService.get(), targetService.get(), dependencyType, weight);
        
        return serviceDependencyRepository.save(dependency);
    }

    /**
     * 删除依赖关系
     */
    public void deleteDependency(String sourceServiceName, String targetServiceName) {
        serviceDependencyRepository.deleteBySourceServiceNameAndTargetServiceName(
            sourceServiceName, targetServiceName);
    }

    /**
     * 检查依赖关系是否存在
     */
    public boolean dependencyExists(String sourceServiceName, String targetServiceName) {
        return serviceDependencyRepository.existsBySourceServiceNameAndTargetServiceName(
            sourceServiceName, targetServiceName);
    }

    /**
     * 更新依赖权重
     */
    public void updateDependencyWeight(String sourceServiceName, String targetServiceName, BigDecimal weight) {
        serviceDependencyRepository.updateWeight(sourceServiceName, targetServiceName, weight);
    }
}