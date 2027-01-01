package com.zgene.linktube

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/** Supabase-backed one-time meme view tracking. The database owns the 10-second rule. */
internal object LinkTubeMemeViewStore {
    suspend fun startOrRestart(client: SupabaseClient, memeKey: String): Boolean =
        callBooleanRpc(client, "start_meme_view", memeKey)

    suspend fun complete(client: SupabaseClient, memeKey: String): Boolean =
        callBooleanRpc(client, "complete_meme_view", memeKey)

    private suspend fun callBooleanRpc(
        client: SupabaseClient,
        function: String,
        memeKey: String
    ): Boolean {
        require(memeKey.isNotBlank()) { "Meme identifier is missing." }
        val rows = client.postgrest.rpc(
            function = function,
            parameters = buildJsonObject { put("p_meme_key", memeKey) }
        ).decodeList<JsonObject>()

        return rows.firstOrNull()
            ?.get("is_completed")
            ?.jsonPrimitive
            ?.booleanOrNull
            ?: error("Supabase did not return the meme view status.")
    }
}
