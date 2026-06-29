# Starter 使用示例

本文给出 Quick Boot 常用 starter 的最小接入方式。示例用于说明依赖、配置和代码组织方式，具体业务类、表结构和接口路径需要按实际项目调整。

## 适用边界

- 示例面向已经引入 Quick Boot 父工程或 `quick-dependencies` BOM 的业务模块。
- 示例只演示 starter 的常见接入点，不包含完整业务表结构、权限菜单、前端页面或生产环境参数。
- 本地数据库、Redis、第三方密钥等敏感配置应继续放在 `application-local.yaml` 或环境变量中，不要提交真实值。

## Maven 依赖

如果业务模块在本仓库多模块工程内，可以直接声明需要的 starter，不需要重复写版本号：

```xml
<dependencies>
    <dependency>
        <groupId>com.liujl.quick</groupId>
        <artifactId>quick-spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>com.liujl.quick</groupId>
        <artifactId>quick-spring-boot-starter-mybatis</artifactId>
    </dependency>
    <dependency>
        <groupId>com.liujl.quick</groupId>
        <artifactId>quick-spring-boot-starter-redis</artifactId>
    </dependency>
    <dependency>
        <groupId>com.liujl.quick</groupId>
        <artifactId>quick-spring-boot-starter-job</artifactId>
    </dependency>
</dependencies>
```

如果在仓库外部复用 Quick Boot starter，先通过 BOM 管理版本，再声明 starter 依赖：

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.liujl.quick</groupId>
            <artifactId>quick-dependencies</artifactId>
            <version>2026.01-SNAPSHOT</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

## Web Starter

`quick-spring-boot-starter-web` 提供统一响应、全局异常、接口日志、Swagger、XSS 和脱敏等 Web 基础能力。业务接口可以继续使用 Spring MVC 写法，并通过 `CommonResult` 返回统一结构：

```java
package com.example.demo.controller;

import com.liujl.quick.framework.apilog.core.annotation.ApiAccessLog;
import com.liujl.quick.framework.common.pojo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "示例接口")
@RestController
@RequestMapping("/demo")
public class DemoController {

    @Operation(summary = "查询示例消息")
    @ApiAccessLog(operateModule = "示例接口", operateName = "查询示例消息")
    @GetMapping("/message")
    public CommonResult<String> getMessage() {
        return CommonResult.success("ok");
    }
}
```

常见配置入口：

```yaml
springdoc:
  api-docs:
    enabled: true
  swagger-ui:
    enabled: true
```

## Redis Starter

`quick-spring-boot-starter-redis` 会提供 JSON 序列化的 `RedisTemplate<String, Object>`，并基于 Spring Cache 接入 Redis 缓存。

```java
package com.example.demo.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class DemoCacheService {

    @Cacheable(cacheNames = "demo:user", key = "#id")
    public String getUserName(Long id) {
        return "user-" + id;
    }

    @CacheEvict(cacheNames = "demo:user", key = "#id")
    public void clearUserName(Long id) {
        // 清理指定用户缓存，实际项目中通常在更新用户资料后调用。
    }
}
```

常见配置入口：

```yaml
spring:
  data:
    redis:
      host: ${REDIS_HOST:127.0.0.1}
      port: ${REDIS_PORT:6379}
      database: ${REDIS_DATABASE:0}
      password: ${REDIS_PASSWORD:}
  cache:
    redis:
      key-prefix: quick-boot
      time-to-live: 30m
      cache-null-values: false

quick:
  cache:
    redis-scan-batch-size: 30
```

## MyBatis Starter

`quick-spring-boot-starter-mybatis` 封装了 MyBatis Plus、动态数据源、Druid、通用实体字段和扩展查询工具。常见实体可以继承 `BaseDO`，Mapper 可以继承 `BaseMapperX`：

```java
package com.example.demo.dal.dataobject;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.liujl.quick.framework.mybatis.core.dataobject.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@TableName("demo_user")
@Data
@EqualsAndHashCode(callSuper = true)
public class DemoUserDO extends BaseDO {

    @TableId
    private Long id;

    private String username;
}
```

```java
package com.example.demo.dal.mapper;

import com.example.demo.dal.dataobject.DemoUserDO;
import com.liujl.quick.framework.mybatis.core.mapper.BaseMapperX;
import com.liujl.quick.framework.mybatis.core.query.LambdaQueryWrapperX;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DemoUserMapper extends BaseMapperX<DemoUserDO> {

    default DemoUserDO selectByUsername(String username) {
        return selectOne(new LambdaQueryWrapperX<DemoUserDO>()
                .eqIfPresent(DemoUserDO::getUsername, username));
    }
}
```

常见配置入口：

```yaml
spring:
  datasource:
    dynamic:
      primary: master
      datasource:
        master:
          url: jdbc:mysql://${MYSQL_HOST:127.0.0.1}:${MYSQL_PORT:3306}/${MYSQL_DATABASE:quick_boot}?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&rewriteBatchedStatements=true&nullCatalogMeansCurrent=true
          username: ${MYSQL_USERNAME:root}
          password: ${MYSQL_PASSWORD:}
```

## Job Starter

`quick-spring-boot-starter-job` 基于 Quartz 封装定时任务调用入口。业务任务实现 `JobHandler`，并注册为 Spring Bean；调度侧通过任务处理器 Bean 名称调用。

```java
package com.example.demo.job;

import com.liujl.quick.framework.quartz.core.handler.JobHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("demoCleanupJob")
public class DemoCleanupJob implements JobHandler {

    @Override
    public String execute(String param) {
        log.info("======>>>>>>【开始执行示例清理任务，param={}】<<<<<<======", param);
        return "done";
    }
}
```

接入时建议先在开发环境验证：

- 任务处理器 Bean 名称是否与调度配置一致。
- 任务参数是否能被业务处理器解析。
- 重试次数和重试间隔是否符合业务幂等要求。
- 任务日志服务是否已经接入当前业务模块。

## 本地验证清单

新增或调整 starter 使用代码后，建议按范围执行验证：

```bash
mvn -q -pl quick-framework/quick-common -am test
mvn -q test
```

如果只修改文档，可以至少执行 Markdown 关键链接检查和 Git diff 检查：

```bash
rg "starter-usage-examples" README.md docs/starter-usage-examples.md
git diff --check
```
