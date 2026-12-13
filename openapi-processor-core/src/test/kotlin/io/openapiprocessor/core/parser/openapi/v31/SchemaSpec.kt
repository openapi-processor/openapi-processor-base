/*
 * Copyright 2026 https://github.com/openapi-processor/openapi-processor-base
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.core.parser.openapi.v31

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk
import io.openapiparser.Context
import io.openapiprocessor.jsonschema.schema.Bucket
import io.openapiprocessor.jsonschema.schema.ReferenceRegistry
import io.openapiprocessor.jsonschema.schema.Scope
import io.openapiparser.model.v31.Schema as Schema31

class SchemaSpec : StringSpec({
    val scope = Scope.empty()
    val registry = mockk<ReferenceRegistry>()

    "should return non null type" {
        val schema31 = Schema31(Context(scope, registry), Bucket(scope, mapOf(
            "type" to listOf("object", "null")
        )))

        val schema = Schema(schema31)

        schema.getType() shouldBe "object"
    }

    "should return null if type is only 'null'" {
        val schema31 = Schema31(Context(scope, registry), Bucket(scope, mapOf(
            "type" to listOf("null")
        )))

        val schema = Schema(schema31)

        schema.getType() shouldBe null
    }
})
