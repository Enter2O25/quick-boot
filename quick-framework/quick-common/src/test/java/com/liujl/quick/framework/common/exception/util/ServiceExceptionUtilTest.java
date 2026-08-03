package com.liujl.quick.framework.common.exception.util;

import com.liujl.quick.framework.common.exception.ErrorCode;
import com.liujl.quick.framework.common.exception.ServiceException;
import com.liujl.quick.framework.common.exception.enums.GlobalErrorCodeConstants;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * ServiceExceptionUtil 异常构造与消息格式化测试，保护核心错误码契约。
 *
 * 作者：liujl
 * 创建时间：2026-08-03 09:32:32
 */
class ServiceExceptionUtilTest {

    /**
     * 校验错误码对象可以转换为 ServiceException，并保留格式化后的业务提示。
     *
     * 作者：liujl
     * 创建时间：2026-08-03 09:32:32
     */
    @Test
    void exceptionShouldFormatMessageWithErrorCode() {
        ErrorCode errorCode = new ErrorCode(1_000_000_001, "用户 {} 不存在");

        ServiceException exception = ServiceExceptionUtil.exception(errorCode, "liujl");

        assertEquals(errorCode.getCode(), exception.getCode());
        assertEquals("用户 liujl 不存在", exception.getMessage());
    }

    /**
     * 校验非法参数异常固定使用全局 BAD_REQUEST 错误码，避免调用方重复拼装通用参数错误。
     *
     * 作者：liujl
     * 创建时间：2026-08-03 09:32:32
     */
    @Test
    void invalidParamExceptionShouldUseBadRequestCode() {
        ServiceException exception = ServiceExceptionUtil.invalidParamException("参数 {} 不合法", "pageNo");

        assertEquals(GlobalErrorCodeConstants.BAD_REQUEST.getCode(), exception.getCode());
        assertEquals("参数 pageNo 不合法", exception.getMessage());
    }

    /**
     * 校验占位符数量与参数数量一致时，按顺序替换所有参数。
     *
     * 作者：liujl
     * 创建时间：2026-08-03 09:32:32
     */
    @Test
    void doFormatShouldReplaceAllPlaceholdersInOrder() {
        String message = ServiceExceptionUtil.doFormat(400, "租户 {} 的用户 {} 已禁用", "quick", "admin");

        assertEquals("租户 quick 的用户 admin 已禁用", message);
    }

    /**
     * 校验参数过多时不丢失已经完成的格式化结果，避免错误提示被截断为半句。
     *
     * 作者：liujl
     * 创建时间：2026-08-03 09:32:32
     */
    @Test
    void doFormatShouldKeepFormattedPrefixWhenParamsAreTooMany() {
        String message = ServiceExceptionUtil.doFormat(400, "用户 {} 已存在", "admin", "extra");

        assertEquals("用户 admin 已存在", message);
    }

    /**
     * 校验参数过少时保留未替换占位符，方便日志暴露模板和调用参数不匹配的问题。
     *
     * 作者：liujl
     * 创建时间：2026-08-03 09:32:32
     */
    @Test
    void doFormatShouldKeepPlaceholderWhenParamsAreNotEnough() {
        String message = ServiceExceptionUtil.doFormat(400, "用户 {} 的角色 {} 不存在", "admin");

        assertEquals("用户 admin 的角色 {} 不存在", message);
    }

}
