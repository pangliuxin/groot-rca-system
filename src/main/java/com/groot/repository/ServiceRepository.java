package com.groot.repository;

import com.groot.model.Service;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 服务数据访问接口
 */
@Repository
public interface ServiceRepository extends JpaRepository<Service, Long> {

    /**
     * 根据服务名称查找服务
     */
    Optional<Service> findByServiceName(String serviceName);

    /**
     * 根据数据中心查找服务
     */
    List<Service> findByDataCenter(String dataCenter);

    /**
     * 根据服务类型查找服务
     */
    List<Service> findByServiceType(String serviceType);

    /**
     * 根据技术栈查找服务
     */
    List<Service> findByTechStack(String techStack);

    /**
     * 查找所有服务名称
     */
    @Query("SELECT s.serviceName FROM Service s ORDER BY s.serviceName")
    List<String> findAllServiceNames();

    /**
     * 根据服务名称列表查找服务
     */
    @Query("SELECT s FROM Service s WHERE s.serviceName IN :serviceNames")
    List<Service> findByServiceNameIn(@Param("serviceNames") List<String> serviceNames);

    /**
     * 检查服务名称是否存在
     */
    boolean existsByServiceName(String serviceName);
}