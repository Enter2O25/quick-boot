package com.liujl.quick.framework.common.exception;

import com.liujl.quick.framework.common.exception.enums.GlobalErrorCodeConstants;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * ServerException 服务器异常契约测试，覆盖构造、字段保留与链式 setter 行为。
 *
 * 作者：liujl
 * 创建时间：2026-12-17 09:00:00
 */
class ServerExceptionTest {

    /**
     * 校验传入 ErrorCode 时异常复制错误码与提示，避免服务端异常丢失统一错误信息。
     *
     * 作者：liujl
     * 创建时间：2026-12-17 09:00:00
     */
    @Test
    void errorCodeConstructorShouldCopyCodeAndMessage() {
        ServerException exception = new ServerException(GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR);

        assertEquals(GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR.getCode(), exception.getCode());
        assertEquals(GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR.getMsg(), exception.getMessage());
    }

    /**
     * 校验双参构造器原样保留错误码与提示，供服务端错误场景直接构建异常。
     *
     * 作者：liujl
     * 创建时间：2026-12-17 09:00:00
     */
    @Test
    void twoArgConstructorShouldKeepCodeAndMessage() {
        ServerException exception = new ServerException(500, "数据库连接失败");

        assertEquals(500, exception.getCode());
        assertEquals("数据库连接失败", exception.getMessage());
    }

    /**
     * 校验空构造器可用于反序列化场景，此时错误码与提示均为空。
     *
     * 作者：liujl
     * 创建时间：2026-12-17 09:00:00
     */
    @Test
    void noArgConstructorShouldSupportDeserialization() {
        ServerException exception = new ServerException();

        assertNull(exception.getCode());
        assertNull(exception.getMessage());
    }

    /**
     * 校验链式 setter 返回当前实例并更新字段，便于服务端异常在一行内完成构建。
     *
     * 作者：liujl
     * 创建时间：2026-12-17 09:00:00
     */
    @Test
    void fluentSettersShouldReturnThisAndUpdateFields() {
        ServerException exception = new ServerException();

        ServerException chained = exception.setCode(503).setMessage("服务暂不可用");

        assertSame(exception, chained);
        assertEquals(503, exception.getCode());
        assertEquals("服务暂不可用", exception.getMessage());
    }

    /**
     * 校验 ServerException 属于 RuntimeException，保证全局异常处理器可以统一捕获。
     *
     * 作者：liujl
     * 创建时间：2026-12-17 09:00:00
     */
    @Test
    void shouldBeRuntimeException() {
        ServerException exception = new ServerException(GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR);

        assertInstanceOf(RuntimeException.class, exception);
    }

}
