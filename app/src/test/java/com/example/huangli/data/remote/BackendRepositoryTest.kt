package com.example.huangli.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class BackendRepositoryTest {
    @Test
    fun sha256UsesExactUtf8Bytes() {
        assertEquals(
            "84522e15bf77bfa711d91714634daf532e78c2ffaf6c26e80b5e103c42cb4714",
            BackendRepository.sha256("黄历 backup"),
        )
    }
}
