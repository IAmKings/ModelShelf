package com.modelshelf.sdk.internal

import com.modelshelf.core.ModelPolicy
import com.modelshelf.core.ModelRule
import org.json.JSONObject

/** `models.policy.json` 的读写；只做结构转换，不做业务解释。 */
internal object PolicyCodec {

    fun parse(json: JSONObject): ModelPolicy {
        val schemaVersion = json.optInt("schemaVersion", 1)
        val modelsJson = json.optJSONObject("models")
        val models = buildMap {
            modelsJson?.keys()?.forEach { modelId ->
                val rule = modelsJson.optJSONObject(modelId) ?: return@forEach
                val mirrors = rule.optJSONArray("mirrors")?.let { array ->
                    List(array.length()) { index -> array.optString(index) }
                } ?: emptyList()
                put(
                    modelId,
                    ModelRule(
                        enabled = rule.optBoolean("enabled", true),
                        defaultCompatVersion = if (rule.has("defaultCompatVersion")) {
                            rule.optInt("defaultCompatVersion")
                        } else {
                            null
                        },
                        mirrors = mirrors,
                        preferMirror = rule.optBoolean("preferMirror", false),
                    ),
                )
            }
        }
        return ModelPolicy(
            schemaVersion = schemaVersion,
            updatedAtMillis = json.optLong("updatedAtMillis", 0L),
            updatedBy = json.optString("updatedBy", ""),
            models = models,
        )
    }

    fun toJson(policy: ModelPolicy): JSONObject {
        val models = JSONObject()
        policy.models.forEach { (modelId, rule) ->
            models.put(
                modelId,
                JSONObject()
                    .put("enabled", rule.enabled)
                    .apply { rule.defaultCompatVersion?.let { put("defaultCompatVersion", it) } }
                    .put("mirrors", org.json.JSONArray(rule.mirrors))
                    .put("preferMirror", rule.preferMirror),
            )
        }
        return JSONObject()
            .put("schemaVersion", policy.schemaVersion)
            .put("updatedAtMillis", policy.updatedAtMillis)
            .put("updatedBy", policy.updatedBy)
            .put("models", models)
    }
}
