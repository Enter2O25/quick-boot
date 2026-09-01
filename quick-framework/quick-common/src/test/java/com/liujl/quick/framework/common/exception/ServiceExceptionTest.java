package com.liujl.quick.framework.common.exception;

import com.liujl.quick.framework.common.exception.enums.GlobalErrorCodeConstants;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * ServiceException 业务异常契约测试，覆盖构造、字段保留与链式 setter 行为。
 *
 * 作者：liujl
 * 创建时间：2026-09-01 09:48:00
 */
class ServiceExceptionTest {

    /**
     * 校验传入 ErrorCode 时，异常复制错误码与提示，避免业务层重复维护两份文案。
     *
     * 作者：liujl
     * 创建时间：2026-09-01 09:48:00
     */
    @Test
    void errorCodeConstructorShouldCopyCodeAndMessage() {
        ServiceException exception = new ServiceException(GlobalErrorCodeConstants.BAD_REQUEST);

        assertEquals(GlobalErrorCodeConstants.BAD_REQUEST.getCode(), exception.getCode());
        assertEquals(GlobalErrorCodeConstants.BAD_REQUEST.getMsg(), exception.getMessage());
    }

    /**
     * 校验双参构造器原样保留错误码与提示，供自定义文案场景直接使用。
     *
     * 作者：liujl
     * 创建时间：2026-09-01 09:48:00
     */
    @Test
    void twoArgConstructorShouldKeepCodeAndMessage() {
        ServiceException exception = new ServiceException(1_000_000_002, "订单 {} 不存在");

        assertEquals(1_000_000_002, exception.getCode());
        assertEquals("订单 {} 不存在", exception.getMessage());
    }

    /**
     * 校验空构造器可用于反序列化场景，此时错误码与提示均为空。
     *
     * 作者：liujl
     * 创建时间：2026-09-01 09:48:00
     */
    @Test
    void noArgConstructorShouldSupportDeserialization() {
        ServiceException exception = new ServiceException();

        assertNull(exception.getCode());
        assertNull(exception.getMessage());
    }

    /**
     * 校验链式 setter 返回当前实例并更新字段，方便调用方一行内完成异常构建。
     *
     * 作者：liujl
     * 创建时间：2026-09-01 09:48:00
     */
    @Test
    void fluentSettersShouldReturnThisAndUpdateFields() {
        ServiceException exception = new ServiceException();

        ServiceException chained = exception.setCode(500).setMessage("系统异常");

        assertSame(exception, chained);
        assertEquals(500, exception.getCode());
        assertEquals("系统异常", exception.getMessage());
    }

    /**
     * 校验 ServiceException 属于 RuntimeException，保证全局异常处理器按运行时异常统一捕获。
     *
     * 作者：liujl
     * 创建时间：2026-09-01 09:48:00
     */
    @Test
    void shouldBeRuntimeException() {
        ServiceException exception = new ServiceException(GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR);

        assertInstanceOf(RuntimeException.class, exception);
    }

}
