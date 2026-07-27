package com.liujl.quick.framework.common.pojo;

import com.liujl.quick.framework.common.exception.ServiceException;
import com.liujl.quick.framework.common.exception.enums.GlobalErrorCodeConstants;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CommonResult 核心返回契约测试，覆盖成功响应、错误响应和异常桥接的基础行为。
 *
 * 作者：liujl
 * 创建时间：2026-07-27 09:45:00
 */
class CommonResultTest {

    /**
     * 校验成功响应固定使用全局成功码，并原样保留业务数据，避免接口统一返回结构被误改。
     *
     * 作者：liujl
     * 创建时间：2026-07-27 09:45:00
     */
    @Test
    void successShouldUseGlobalSuccessCodeAndKeepData() {
        CommonResult<String> result = CommonResult.success("ok");

        assertEquals(GlobalErrorCodeConstants.SUCCESS.getCode(), result.getCode());
        assertEquals("", result.getMsg());
        assertEquals("ok", result.getData());
        assertTrue(result.isSuccess());
        assertFalse(result.isError());
    }

    /**
     * 校验错误响应在读取受检数据时会抛出 ServiceException，保证上层调用方不会静默消费失败结果。
     *
     * 作者：liujl
     * 创建时间：2026-07-27 09:45:00
     */
    @Test
    void getCheckedDataShouldThrowServiceExceptionWhenResultIsError() {
        CommonResult<String> result = CommonResult.error(GlobalErrorCodeConstants.BAD_REQUEST);

        ServiceException exception = assertThrows(ServiceException.class, result::getCheckedData);

        assertEquals(GlobalErrorCodeConstants.BAD_REQUEST.getCode(), exception.getCode());
        assertEquals(GlobalErrorCodeConstants.BAD_REQUEST.getMsg(), exception.getMessage());
        assertTrue(result.isError());
    }

    /**
     * 校验错误结果转换只复制错误码和提示，不携带原始数据，避免跨泛型转换时泄露无效载荷。
     *
     * 作者：liujl
     * 创建时间：2026-07-27 09:45:00
     */
    @Test
    void errorShouldCopyCodeAndMessageFromAnotherResult() {
        CommonResult<String> source = CommonResult.error(GlobalErrorCodeConstants.FORBIDDEN);

        CommonResult<Integer> result = CommonResult.error(source);

        assertEquals(GlobalErrorCodeConstants.FORBIDDEN.getCode(), result.getCode());
        assertEquals(GlobalErrorCodeConstants.FORBIDDEN.getMsg(), result.getMsg());
        assertNull(result.getData());
        assertTrue(result.isError());
    }

}
