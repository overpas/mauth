package by.overpas.mauth.core.google.url

import kotlin.test.Test
import kotlin.test.assertEquals

internal class QueryParametersTest {

    @Test
    fun `query parameters are read from a callback url`() {
        val sut = "http://127.0.0.1:5000/?code=4%2Fabc&state=xyz#fragment"
        val expected = mapOf("code" to "4/abc", "state" to "xyz")

        val actual = sut.queryParameters()

        assertEquals(expected, actual)
    }

    @Test
    fun `a url without a query has no parameters`() {
        val sut = "http://127.0.0.1:5000/"
        val expected = emptyMap<String, String>()

        val actual = sut.queryParameters()

        assertEquals(expected, actual)
    }

    @Test
    fun `a plus in a query is a space`() {
        val sut = "http://127.0.0.1:5000/?error_description=not+allowed%2Bhere"
        val expected = mapOf("error_description" to "not allowed+here")

        val actual = sut.queryParameters()

        assertEquals(expected, actual)
    }
}
