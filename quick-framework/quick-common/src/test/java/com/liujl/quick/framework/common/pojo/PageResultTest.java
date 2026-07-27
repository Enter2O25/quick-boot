package com.liujl.quick.framework.common.pojo;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * PageResult 分页返回契约测试，覆盖空分页和列表分页的基础行为。
 *
 * 作者：liujl
 * 创建时间：2026-07-27 09:45:00
 */
class PageResultTest {

    /**
     * 校验默认空分页总数为 0 且列表可用，避免调用方在空数据场景处理 null 列表。
     *
     * 作者：liujl
     * 创建时间：2026-07-27 09:45:00
     */
    @Test
    void emptyShouldCreateMutableEmptyListWithZeroTotal() {
        PageResult<String> result = PageResult.empty();

        assertEquals(0L, result.getTotal());
        assertTrue(result.getList().isEmpty());
        result.getList().add("new");
        assertEquals(List.of("new"), result.getList());
    }

    /**
     * 校验指定总数的空分页保留 total，用于分页查询页码超出但总数仍需返回的场景。
     *
     * 作者：liujl
     * 创建时间：2026-07-27 09:45:00
     */
    @Test
    void emptyShouldKeepAssignedTotal() {
        PageResult<String> result = PageResult.empty(10L);

        assertEquals(10L, result.getTotal());
        assertTrue(result.getList().isEmpty());
    }

    /**
     * 校验列表分页构造器原样保留列表与总数，避免分页数据在包装时被意外复制或丢失。
     *
     * 作者：liujl
     * 创建时间：2026-07-27 09:45:00
     */
    @Test
    void constructorShouldKeepListAndTotal() {
        List<String> rows = List.of("admin", "operator");

        PageResult<String> result = new PageResult<>(rows, 2L);

        assertEquals(2L, result.getTotal());
        assertEquals(rows, result.getList());
    }

}
