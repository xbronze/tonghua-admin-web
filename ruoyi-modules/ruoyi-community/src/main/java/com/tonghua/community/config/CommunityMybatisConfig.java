package com.tonghua.community.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * 桐花业务模块 Mapper 扫描配置。
 *
 * <p>框架 {@code MybatisPlusConfig} 仅扫描 {@code org.dromara.**.mapper}，
 * 因此业务模块需要单独声明扫描路径，不改动框架内核配置。</p>
 *
 * @author tonghua
 */
@Configuration
@MapperScan("com.tonghua.community.**.mapper")
public class CommunityMybatisConfig {
}
