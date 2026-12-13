/*
 * Copyright 2019 https://github.com/openapi-processor/openapi-processor-core
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.core.model

import io.openapiprocessor.core.model.datatypes.ResultDataType
import io.openapiprocessor.core.processor.mapping.ResultStyle
import io.openapiprocessor.core.writer.java.CodeSnippet

/**
 * The responses that can be returned by an endpoint method for one (successful) response.
 */
class EndpointResponse(
    /**
     * success response
     */
    @Deprecated("use successes", replaceWith = ReplaceWith("successes"))
    private val main: ResponseWithStatus,

    /**
     * additional (error) responses
     */
    private val errors: Set<ResponseWithStatus>,

    /**
     * todo replace main
     * success responses
     */
    private val successes: List<ResponseWithStatus> = listOf()
): EndpointResponseStatus {

    @Deprecated("use successes", replaceWith = ReplaceWith("successes"))
    private val success: Response
        get() = main.response

    // todo all have the same, maybe pass as parameter
    val contentType: String
        get() = contentTypes.first()

    override val statusCode: HttpStatus
        get() {
            if (successes.size == 1) {
                return successes.first().status
            }

            if (errors.size == 1) {
                return errors.first().status
            }

            throw IllegalStateException("multiple successful or error responses without status code")
        }

    /**
     * Provides the response type based on the requested style.
     *
     * [ResultStyle.SUCCESS]
     * - Response type is the single success response type regardless of the number of available
     * error responses.
     *
     * [ResultStyle.ALL]
     * - If the endpoint has multiple responses the response type is `Object`. If the response is
     * wrapped by a result data type (i.e., wrapper) the response type is `ResultDataType<?>`.
     * - If the endpoint has only a success response type it is used as the response type.
     *
     * @param style required style
     * @return the response data type in the requested style
     */
    fun getResponseType(style: ResultStyle): CodeSnippet {
        val responses = getDistinctResponses()

        if (style == ResultStyle.ALL && errors.isNotEmpty())
            return getMultiResponse(responses)

        if (responses.size > 1)
            return getMultiResponse(responses)

        return getSingleResponse(responses)
    }

    /**
     * Check if the response has a single response status not equal to 200 ok. It is used to check if it is possible
     * to generate code that automatically returns the status code (like annotation the endpoint method).
     *
     * [ResultStyle.SUCCESS]
     * - True if there is a single response status not equal to 200, i.e., any success status
     *
     * [ResultStyle.ALL]
     * - True if there is a single response status not equal to 200, i.e., any status
     */
    fun hasSingleResponse(style: ResultStyle): Boolean {
        if (style == ResultStyle.ALL) {
            if (successes.size == 1 && errors.isEmpty()) {
                return successes.first().status != "200"
            }
        } else if (style == ResultStyle.SUCCESS) {
            if (successes.size == 1) {
                return successes.first().status != "200"
            }
        }
        return false
    }

    /**
     * test only: provides the response type.
     */
    val responseType: String
        get() {
            return getResponseType(ResultStyle.SUCCESS).text
        }

    val description: String?
    get() = success.description

    /**
     * returns a list with all content types.
     *
     * called by openapi-processor-x
     */
    val contentTypes: Set<String>
        get() {
            val result = mutableSetOf<String>()
            successes.forEach {
                result.add(it.response.contentType)
            }

            errors.forEach {
                result.add(it.response.contentType)
            }
            return result
        }

    /**
     * Object or ResultDataType<?> if wrapped
     */
    private fun getMultiResponse(responses: List<ResponseWithStatus>): CodeSnippet {
        if (responses.size == 1) {
            val responseType = responses.first().response.responseType
            if (responseType is ResultDataType) {
                return CodeSnippet(responseType.getNameMulti(), responseType.getImportsMulti())
            }
        }

        return CodeSnippet("Object", setOf("java.lang.Object"))
    }

    private fun getSingleResponse(responses: List<ResponseWithStatus>): CodeSnippet {
        check(responses.size == 1) {
            "ambiguous response types: ${responses.joinToString(", ") { 
                it.response.responseType.getTypeName()
            }}"
        }

        val responseType = responses.first().response.responseType

        return CodeSnippet(responseType.getTypeName(), responseType.getImports())
    }

    private fun getDistinctResponses(): List<ResponseWithStatus> {
        return successes.distinctBy { statusResponse ->  statusResponse.response.responseType.getTypeName() }
    }
}
