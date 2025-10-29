package com.groot.repository;

import com.groot.model.ServiceDependency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * 服务依赖关系数据访问接口
 */
@Repository
public interface ServiceDependencyRepository extends JpaRepository<ServiceDependency, Long> {

    /**
     * 查找指定服务的上游依赖
     */
    @Query("SELECT sd FROM ServiceDependency sd WHERE sd.targetService.serviceName = :serviceName")
    List<ServiceDependency> findUpstreamDependencies(@Param("serviceName") String serviceName);

    /**
     * 查找指定服务的下游依赖
     */
    @Query("SELECT sd FROM ServiceDependency sd WHERE sd.sourceService.serviceName = :serviceName")
    List<ServiceDependency> findDownstreamDependencies(@Param("serviceName") String serviceName);

    /**
     * 查找两个服务之间的依赖关系
     */
    @Query("SELECT sd FROM ServiceDependency sd WHERE sd.sourceService.serviceName = :sourceServiceName AND sd.targetService.serviceName = :targetServiceName")
    ServiceDependency findBySourceServiceNameAndTargetServiceName(@Param("sourceServiceName") String sourceServiceName, 
                                                                  @Param("targetServiceName") String targetServiceName);

    /**
     * 检查两个服务之间是否存在依赖关系
     */
    @Query("SELECT COUNT(sd) > 0 FROM ServiceDependency sd WHERE sd.sourceService.serviceName = :sourceServiceName AND sd.targetService.serviceName = :targetServiceName")
    boolean existsBySourceServiceNameAndTargetServiceName(@Param("sourceServiceName") String sourceServiceName, 
                                                          @Param("targetServiceName") String targetServiceName);

    /**
     * 删除两个服务之间的依赖关系
     */
    @Modifying
    @Query("DELETE FROM ServiceDependency sd WHERE sd.sourceService.serviceName = :sourceServiceName AND sd.targetService.serviceName = :targetServiceName")
    void deleteBySourceServiceNameAndTargetServiceName(@Param("sourceServiceName") String sourceServiceName, 
                                                       @Param("targetServiceName") String targetServiceName);

    /**
     * 更新依赖关系的权重
     */
    @Modifying
    @Query("UPDATE ServiceDependency sd SET sd.weight = :weight WHERE sd.sourceService.serviceName = :sourceServiceName AND sd.targetService.serviceName = :targetServiceName")
    void updateWeight(@Param("sourceServiceName") String sourceServiceName, 
                     @Param("targetServiceName") String targetServiceName, 
                     @Param("weight") BigDecimal weight);

    /**
     * 根据依赖类型查找依赖关系
     */
    List<ServiceDependency> findByDependencyType(String dependencyType);

    /**
     * 查找权重大于指定值的依赖关系
     */
    @Query("SELECT sd FROM ServiceDependency sd WHERE sd.weight > :minWeight ORDER BY sd.weight DESC")
    List<ServiceDependency> findByWeightGreaterThan(@Param("minWeight") BigDecimal minWeight);
}