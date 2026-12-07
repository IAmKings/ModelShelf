package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Test

class DefaultLocationTest {

    @Test
    fun `相对目录用品牌名`() {
        assertEquals("ModelLibrary", DefaultLocation.BRAND_DIR)
        assertEquals("Documents/ModelLibrary", DefaultLocation.RELATIVE_DIR)
    }

    @Test
    fun `tree uri 编码冒号与斜杠`() {
        assertEquals(
            "content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary",
            DefaultLocation.treeUri(),
        )
        assertEquals(
            "content://com.android.externalstorage.documents/tree/1A2B-3C4D%3ADocuments%2FModelLibrary",
            DefaultLocation.treeUri("1A2B-3C4D"),
        )
    }

    @Test
    fun `文件路径按卷拼`() {
        assertEquals("/storage/emulated/0/Documents/ModelLibrary", DefaultLocation.filePath())
        assertEquals("/storage/1A2B-3C4D/Documents/ModelLibrary", DefaultLocation.filePath("1A2B-3C4D"))
    }

    @Test
    fun `描述不含绝对路径`() {
        assertEquals("primary:Documents/ModelLibrary", DefaultLocation.describe())
        assertEquals(false, DefaultLocation.describe().startsWith("/"))
    }
}
