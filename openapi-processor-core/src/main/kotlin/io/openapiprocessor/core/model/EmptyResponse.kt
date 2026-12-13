/*
 * Copyright 2019 https://github.com/openapi-processor/openapi-processor-core
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.core.model

import io.openapiprocessor.core.model.datatypes.DataType
import io.openapiprocessor.core.model.datatypes.NoneDataType

const val EMPTY_CONTENT_TYPE = "?"

/**
 * simpler setup of an empty response.
 */
class EmptyResponse(responseType: DataType = NoneDataType(), description: String? = null)
    : Response(EMPTY_CONTENT_TYPE, responseType, description) {

    override val empty
        get() = true
}
